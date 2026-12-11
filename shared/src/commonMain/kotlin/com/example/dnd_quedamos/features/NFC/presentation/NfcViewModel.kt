package com.example.dnd_quedamos.features.NFC.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.dnd_quedamos.features.NFC.domain.usecase.ManagerNfcUseCase
import com.example.dnd_quedamos.features.evento.domain.model.DataEvento
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class NfcUiState(
    val eventoSeleccionado: DataEvento? = null,
    val usuarioActualId: Int? = null,
    val mensajeFeedback: String? = null,
    val esErrorFeedback: Boolean = false,
    val tokenGenerado: String? = null,
    val asistenciaValidada: Boolean = false,
    val cargando: Boolean = false
)

/** Asistencia por NFC: el organizador genera el token del evento y los jugadores lo validan. */
class NfcViewModel(
    private val eventoId: Int,
    private val managerNfcUseCase: ManagerNfcUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(NfcUiState())
    private var feedbackJob: Job? = null
    val uiState: StateFlow<NfcUiState> = _uiState.asStateFlow()

    init {
        cargarDatos()
    }

    fun cargarDatos() {
        viewModelScope.launch {
            val userId = managerNfcUseCase.usuarioActualId()
            _uiState.update { it.copy(usuarioActualId = userId) }
            cargarEvento(eventoId)
        }
    }

    fun cargarEvento(id_evento: Int? = null) {
        if (id_evento == null) {
            mostrarMensajeTemporal("No se ha introducido un evento válido", esError = true)
        } else {
            viewModelScope.launch {
                _uiState.update { it.copy(cargando = true) }
                managerNfcUseCase.obtenerEvento(id_evento)
                    .onSuccess { evento ->
                        _uiState.update { current ->
                            current.copy(
                                eventoSeleccionado = evento ?: current.eventoSeleccionado,
                                cargando = false
                            )
                        }
                    }
                    .onFailure { excepcion ->
                        _uiState.update { it.copy(cargando = false) }
                        mostrarMensajeTemporal(limpiarErrorApi(excepcion.message), esError = true)
                    }
            }
        }
    }

    fun esManager(): Boolean {
        val state = _uiState.value
        val userId = state.usuarioActualId ?: return false
        val organizadorId = state.eventoSeleccionado?.organizadorId ?: return false
        return userId == organizadorId
    }

    fun mostrarMensajeTemporal(mensaje: String, esError: Boolean = false) {
        // Se cancela el temporizador anterior para que no borre este mensaje antes de tiempo
        feedbackJob?.cancel()
        feedbackJob = viewModelScope.launch {
            _uiState.update { it.copy(mensajeFeedback = mensaje, esErrorFeedback = esError) }
            delay(5000)
            _uiState.update { it.copy(mensajeFeedback = null, esErrorFeedback = false) }
        }
    }

    fun generarToken(id_evento: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(cargando = true, tokenGenerado = null) }
            try {
                val token = managerNfcUseCase.generarTokenNfcEvento(id_evento)
                _uiState.update {
                    it.copy(
                        tokenGenerado = token,
                        cargando = false
                    )
                }
                mostrarMensajeTemporal("Token generado. Acerca el tag NFC para grabar.")
            } catch (e: Exception) {
                _uiState.update { it.copy(cargando = false) }
                mostrarMensajeTemporal(limpiarErrorApi(e.message), esError = true)
            }
        }
    }

    fun validarToken(eventoId: Int, token: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(cargando = true, asistenciaValidada = false) }
            try {
                val valido = managerNfcUseCase.validarAsistenciaNfc(eventoId, token)
                _uiState.update {
                    it.copy(
                        asistenciaValidada = valido,
                        cargando = false
                    )
                }
                if (valido) {
                    mostrarMensajeTemporal("¡Asistencia al evento ${nombreEvento()} validada correctamente!")
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(asistenciaValidada = false, cargando = false) }
                mostrarMensajeTemporal(limpiarErrorApi(e.message), esError = true)
            }
        }
    }

    /** Se queda con el texto del servidor, que Ktor incluye tras "Text:" en el mensaje de la excepción. */
    private fun limpiarErrorApi(raw: String?): String {
        if (raw.isNullOrBlank()) return "Error desconocido"
        val limpio = if ("Text:" in raw) {
            raw.substringAfter("Text:").trim().removeSurrounding("\"")
        } else {
            raw
        }
        return if (limpio == "Unauthorized") {
            "El tag escaneado no es válido"
        } else {
            limpio
        }
    }

    fun limpiarTokenGenerado() {
        _uiState.update { it.copy(tokenGenerado = null) }
    }

    fun nombreEvento(): String = _uiState.value.eventoSeleccionado?.nombre ?: ""

    fun participa(): Boolean {
        val participanteActual = _uiState.value.usuarioActualId ?: -1
        return _uiState.value.eventoSeleccionado?.participantes?.contains(participanteActual) == true
    }
}