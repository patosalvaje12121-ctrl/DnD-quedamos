package com.example.dnd_quedamos.features.usuario.presentation

/** Acciones que la pantalla envía al ViewModel (EditUserViewModel.onAction). */
sealed interface EditUserAction {
    data class CambiarNombre(val valor: String): EditUserAction
    data class CambiarDescripcion(val valor: String): EditUserAction
    data class CambiarImagen(val imagenId: Int): EditUserAction
    data object Guardar: EditUserAction
}
