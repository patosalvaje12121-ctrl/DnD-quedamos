package com.example.dnd_quedamos.features.usuario.presentation

data class EditUserUiState(
    val nombre: String = "",
    val descripcion: String = "",
    val imagenId: Int = 0,
    val guardando: Boolean = false,
    val guardado: Boolean = false,
    val error: String? = null
)
