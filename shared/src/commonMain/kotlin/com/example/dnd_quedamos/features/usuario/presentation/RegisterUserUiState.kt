package com.example.dnd_quedamos.features.usuario.presentation

data class RegisterUserUiState(
    val nombre: String = "", val descripcion: String = "", val password: String = "", val repetirPassword: String = "",
    val guardando: Boolean = false, val completado: Boolean = false, val error: String? = null
)
