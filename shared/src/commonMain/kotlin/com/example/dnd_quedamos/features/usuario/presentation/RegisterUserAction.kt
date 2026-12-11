package com.example.dnd_quedamos.features.usuario.presentation

/** Acciones que la pantalla envía al ViewModel (RegisterUserViewModel.onAction). */
sealed interface RegisterUserAction {
    data class CambiarNombre(val valor: String): RegisterUserAction
    data class CambiarDescripcion(val valor: String): RegisterUserAction
    data class CambiarPassword(val valor: String): RegisterUserAction
    data class CambiarRepetirPassword(val valor: String): RegisterUserAction
    data object Registrar: RegisterUserAction
}
