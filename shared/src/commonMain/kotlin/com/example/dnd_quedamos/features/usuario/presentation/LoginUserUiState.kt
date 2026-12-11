package com.example.dnd_quedamos.features.usuario.presentation

data class LoginUserUiState(
    val nombre: String = "", val password: String = "", val loading: Boolean = false,
    val completado: Boolean = false, val error: String? = null
)
