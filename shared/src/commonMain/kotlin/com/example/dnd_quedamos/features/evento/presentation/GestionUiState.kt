package com.example.dnd_quedamos.features.evento.presentation

import com.example.dnd_quedamos.features.evento.domain.model.DataEvento

data class GestionUiState(
    val eventos: List<DataEvento> = emptyList(),
    val error: String? = null,
)
