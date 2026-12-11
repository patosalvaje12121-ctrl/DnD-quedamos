package com.example.dnd_quedamos.features.usuario.presentation

/** Acciones que la pantalla envía al ViewModel (LoginUserViewModel.onAction). */
sealed interface LoginUserAction {
    data class CambiarNombre(val valor: String): LoginUserAction
    data class CambiarPassword(val valor: String): LoginUserAction
    data object IniciarSesion: LoginUserAction
}
