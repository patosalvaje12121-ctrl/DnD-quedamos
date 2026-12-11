package com.example.dnd_quedamos.features.chat.presentation

import com.example.dnd_quedamos.features.chat.domain.model.DataContacto

data class NuevoChatUiState(
    val contactos: List<DataContacto> = emptyList(), // todos (sin mí)
    val busqueda: String = "",
    val cargando: Boolean = true,
    val error: String? = null,
) {
    /** Lo que se ve en la lista: los contactos cuyo nombre contiene el texto buscado. */
    val filtrados: List<DataContacto>
        get() = contactos.filter { it.nombre.contains(busqueda.trim(), ignoreCase = true) }
}
