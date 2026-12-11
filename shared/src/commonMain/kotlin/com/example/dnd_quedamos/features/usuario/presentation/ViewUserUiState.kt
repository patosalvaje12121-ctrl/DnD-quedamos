package com.example.dnd_quedamos.features.usuario.presentation

import com.example.dnd_quedamos.features.insignia.domain.model.Insignia
import com.example.dnd_quedamos.features.usuario.domain.model.DataUsuario

/** Subpantallas del perfil. ViewUserRoot decide cuál se muestra. */
enum class UserPage { PERFIL, EDITAR, REGISTRO, LOGIN }

data class ViewUserUiState(
    val dataUsuario: DataUsuario? = null,
    val loading: Boolean = false,
    val error: String? = null,
    val sinSesion: Boolean = false,
    val esPerfilPropio: Boolean = false,
    val esAdmin: Boolean? = null,
    val esAdminPerfil: Boolean? = null, // Consulta pública pendiente
    val insignias: List<Insignia> = emptyList(),
    val pagina: UserPage = UserPage.PERFIL
)
