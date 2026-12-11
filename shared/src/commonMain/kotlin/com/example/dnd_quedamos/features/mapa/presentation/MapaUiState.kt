package com.example.dnd_quedamos.features.mapa.presentation

import com.example.dnd_quedamos.features.evento.domain.model.DataEvento

data class MapaUiState(
    val eventos: List<DataEvento> = emptyList<DataEvento>(),
    val eventoSeleccionado: DataEvento? = null,
    val usuarioActualId: Int? = null,
    val mensajeFeedback: String? = null,
    val cargando: Boolean = false,
    val error: String? = null
)
