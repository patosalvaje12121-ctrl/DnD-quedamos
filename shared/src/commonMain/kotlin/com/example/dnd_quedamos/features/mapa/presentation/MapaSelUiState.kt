package com.example.dnd_quedamos.features.mapa.presentation

import org.maplibre.spatialk.geojson.Position

data class MapaSelUiState(
    val ubicacionSeleccionada: Position? = null,
    val usuarioActualId: Int? = null,
    val mensajeFeedback: String? = null,
    val cargando: Boolean = false,
    val error: String? = null,
    val posicion: Position? = null
)
