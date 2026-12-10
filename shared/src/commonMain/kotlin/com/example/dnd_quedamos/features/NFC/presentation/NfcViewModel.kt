package com.example.dnd_quedamos.features.NFC.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.dnd_quedamos.features.NFC.domain.usecase.ManagerNfcUseCase
import com.example.dnd_quedamos.features.evento.domain.model.DataEvento
import com.example.dnd_quedamos.features.mapa.domain.usecase.ManagerMapaUseCase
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
    val tokenGenerado: String? = null,
    val asistenciaValidada: Boolean = false,
    val cargando: Boolean = false,
    val error: String? = null
)

class NfcViewModel(
    private val managerNfcUseCase: ManagerNfcUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(NfcUiState())
    val uiState: StateFlow<NfcUiState> = _uiState.asStateFlow()

    init {
        cargarDatos()
    }

    fun cargarDatos() {
        viewModelScope.launch {
            val userId = managerNfcUseCase.usuarioActualId()
            _uiState.update { it.copy(usuarioActualId = userId) }
            cargarEvento(7)
        }
    }

    fun cargarEvento(id_evento: Int? = null) {
        if (id_evento == null) {
            _uiState.update {
                it.copy(
                    cargando = false,
                    error = "No se ha introducido un evento válido"
                )
            }
        } else {
            viewModelScope.launch {
                _uiState.update { it.copy(cargando = true, error = null) }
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
                        _uiState.update { it.copy(error = excepcion.message, cargando = false) }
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

    fun generarToken(id_evento: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(cargando = true, error = null, tokenGenerado = null) }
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
                _uiState.update {
                    it.copy(
                        error = e.message ?: "Error al generar el token NFC",
                        cargando = false
                    )
                }
            }
        }
    }

    fun validarToken(eventoId: Int, token: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(cargando = true, error = null, asistenciaValidada = false) }
            try {
                val valido = managerNfcUseCase.validarAsistenciaNfc(eventoId, token)
                _uiState.update {
                    it.copy(
                        asistenciaValidada = valido,
                        cargando = false
                    )
                }
                if (valido) {
                    mostrarMensajeTemporal("¡Asistencia validada correctamente!")
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        asistenciaValidada = false,
                        error = e.message ?: "Tag NFC inválido o no autorizado",
                        cargando = false
                    )
                }
            }
        }
    }

    fun limpiarTokenGenerado() {
        _uiState.update { it.copy(tokenGenerado = null) }
    }

    // Mensaje de confirmacion por 2 segundos
    private fun mostrarMensajeTemporal(mensaje: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(mensajeFeedback = mensaje) }
            delay(2000)
            _uiState.update { it.copy(mensajeFeedback = null) }
        }
    }
}