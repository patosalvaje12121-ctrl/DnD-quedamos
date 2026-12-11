package com.example.dnd_quedamos.features.evento.presentation

import com.example.dnd_quedamos.features.evento.domain.model.DataEvento
import com.example.dnd_quedamos.features.evento.domain.model.TipoActividad

data class EventoUiState(
    val dataEventos: List<DataEvento>,
    val nombreFiltro: String = "",
    val tipoFiltro: TipoActividad? = null,
    val minimoPlazas: Int = 0,
    val fechaMasCercana: Boolean = false,
    val soloApuntados: Boolean = false
)
