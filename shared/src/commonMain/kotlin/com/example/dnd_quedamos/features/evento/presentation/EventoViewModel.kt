@file:OptIn(ExperimentalTime::class)

package com.example.dnd_quedamos.features.evento.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.dnd_quedamos.features.evento.domain.model.DataEvento
import com.example.dnd_quedamos.features.evento.domain.usecase.ManagerEventoUseCase
import com.example.dnd_quedamos.features.evento.domain.model.TipoActividad
import com.example.dnd_quedamos.features.evento.ui.textoFecha
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.asin
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.time.ExperimentalTime
import com.example.dnd_quedamos.core.session.CurrentUserProvider

data class EventoUiState(
    val dataEventos: List<DataEvento>,
    val nombreFiltro: String = "",
    val tipoFiltro: TipoActividad? = null,
    val minimoPlazas: Int = 0,
    val fechaMasCercana: Boolean = false,
    val soloApuntados: Boolean = false
)

class EventoViewModel(
    private val managerEventoUseCase: ManagerEventoUseCase,
    private val currentUserProvider: CurrentUserProvider
): ViewModel() {

    // Expose screen UI state
    private val _uiState = MutableStateFlow(EventoUiState(listOf<DataEvento> ()))
    val uiState: StateFlow<EventoUiState> = _uiState.asStateFlow()

    fun inicializar(historial: Boolean = false){/*
        managerEventoUseCase.MostrarEvento()
            .onSuccess { currentState -> _uiState.copy
            _uiState.update { currentState ->
                currentState.copy(
                    dataEventos = ,
                )
            }
        }*/
        modoHistorial = historial
        viewModelScope.launch {
            managerEventoUseCase.MostrarEvento()
                .onSuccess {
                        ret ->
                    todos = ret
                    miId = currentUserProvider.currentUser()?.id
                    _uiState.update {
                        it.copy(
                            dataEventos = aplicarFiltro(
                                it.nombreFiltro,
                                it.tipoFiltro,
                                it.minimoPlazas,
                                it.fechaMasCercana,
                                it.soloApuntados
                            )
                        )
                    }
                }
                .onFailure { exception -> /*throw exception*/ }
        }

    }

    // lista sin filtrar, para poder quitar el filtro sin volver a pedirla
    private var todos = listOf<DataEvento>()
    private var miId: Int? = null
    private var modoHistorial = false

    fun quitarFiltro() {
        filtrar("", null, 0, false)
    }



    private fun aplicarFiltro(
        nombre: String,
        tipo: TipoActividad?,
        minimoPlazas: Int,
        fechaMasCercana: Boolean,
        soloApuntados: Boolean
    ): List<DataEvento> {

        if (modoHistorial) {
            return todos
                .filter { e ->
                    e.esPasado() &&
                            e.participantes.any { it == miId }
                }
                .sortedByDescending { it.fecha }
        }

        var filtrados = todos.filter { e ->  !e.esPasado() &&
            (nombre.isBlank() || e.nombre.contains(nombre.trim(), ignoreCase = true)) &&
                    (tipo == null || e.tipoActividad == tipo) && e.plazasLibres >= minimoPlazas &&
                    (!soloApuntados || e.participantes.any { it == miId })
        }

        if (fechaMasCercana) {
            filtrados = filtrados
                .sortedBy { it.fecha }
        }

        return filtrados
    }

    // Filtra con los campos del formulario de crear evento. Los vacios no cuentan.
    // TODO: la direccion/km de momento se ignora

    fun filtrar(
        nombre: String,
        tipo: TipoActividad?,
        minimoPlazas: Int,
        fechaMasCercana: Boolean
    ) {
        _uiState.update {
            it.copy(
                nombreFiltro = nombre,
                tipoFiltro = tipo,
                minimoPlazas = minimoPlazas,
                fechaMasCercana = fechaMasCercana,
                dataEventos = aplicarFiltro(
                    nombre,
                    tipo,
                    minimoPlazas,
                    fechaMasCercana,
                    it.soloApuntados
                )
            )
        }
    }

    fun cambiarSoloApuntados(soloApuntados: Boolean) {
        _uiState.update {
            it.copy(
                soloApuntados = soloApuntados,
                dataEventos = aplicarFiltro(
                    it.nombreFiltro,
                    it.tipoFiltro,
                    it.minimoPlazas,
                    it.fechaMasCercana,
                    soloApuntados
                )
            )
        }
    }

    //    // formula de haversine
//    private fun distanciaKm(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
//        val r = 6371.0
//        val dLat = (lat2 - lat1) * PI / 180
//        val dLon = (lon2 - lon1) * PI / 180
//        val a = sin(dLat / 2).pow(2) + cos(lat1 * PI / 180) * cos(lat2 * PI / 180) * sin(dLon / 2).pow(2)
//        return 2 * r * asin(sqrt(a))
//    }

    // Handle business logic
//    fun cambiar(numID: Int, _nombre : String, _descripcion : String) {
//        _uiState.update { currentState ->
//            currentState.copy(
//                id = numID,
//                nombre = _nombre,
//                descripcion = _descripcion,
//            )
//        }
//    }
}