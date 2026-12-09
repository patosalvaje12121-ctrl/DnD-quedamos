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
            cargarEvento(5)
        }
    }

    fun cargarEvento(id_evento: Int? = null) {
        if (id_evento == null){
            _uiState.update { it.copy(cargando = false, error = "No se ha introducido un evento válido") }
        }
        else{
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
    /*
    // Apuntarse a evento
    fun unirseAEvento(eventoId: Int) {
        viewModelScope.launch {
            managerMapaUseCase.unirseEvento(eventoId)
                .onSuccess {
                    cargarEventos()
                    mostrarMensajeTemporal("¡Te has apuntado al evento!")
                }
                .onFailure { e ->
                    _uiState.update { it.copy(error = e.message) }
                }
        }
    }

    // Desapuntarse a evento
    fun abandonarEvento(eventoId: Int) {
        viewModelScope.launch {
            managerMapaUseCase.abandonarEvento(eventoId)
                .onSuccess {
                    cargarEventos()
                    mostrarMensajeTemporal("Te has desapuntado del evento")
                }
                .onFailure { e ->
                    mostrarMensajeTemporal(e.message?:"")
                    //_uiState.update { it.copy(error = e.message) }
                }
        }
    }*/

    // Mensaje de confirmacion por 2 segundos
    private fun mostrarMensajeTemporal(mensaje: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(mensajeFeedback = mensaje) }
            delay(2000)
            _uiState.update { it.copy(mensajeFeedback = null) }
        }
    }
}