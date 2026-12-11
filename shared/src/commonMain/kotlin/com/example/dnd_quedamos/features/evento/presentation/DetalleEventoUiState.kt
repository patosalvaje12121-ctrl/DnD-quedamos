package com.example.dnd_quedamos.features.evento.presentation

import com.example.dnd_quedamos.features.evento.domain.model.DataEvento

data class DetalleEventoUiState(
    val evento: DataEvento? = null,              // null mientras carga
    val miId: Int? = null,                       // usuario con la sesión iniciada
    val nombres: Map<Int, String> = emptyMap(),  // id de usuario -> nombre
    val puedeGestionar: Boolean = false,         // organizador o administrador
    val error: String? = null,
)
