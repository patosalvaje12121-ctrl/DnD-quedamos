package com.example.dnd_quedamos.features.evento.presentation

import com.example.dnd_quedamos.features.evento.domain.model.DataEvento
import com.example.dnd_quedamos.features.evento.domain.model.TipoActividad

data class FormularioEventoUiState(
    val listo: Boolean = false,        // false mientras se carga el evento a editar
    val original: DataEvento? = null,  // evento que se edita (null = crear uno nuevo)
    val error: String? = null,
)

/** Textos tal cual los escribe el usuario en el formulario. */
data class CamposEvento(
    val nombre: String,
    val descripcion: String,
    val tipo: TipoActividad,
    val fecha: String,       // "dd/MM/yyyy"
    val hora: String,        // "HH:mm"
    val direccion: String,
    val latitud: String,
    val longitud: String,
    val plazas: String,
    val imagenLink: String,
)
