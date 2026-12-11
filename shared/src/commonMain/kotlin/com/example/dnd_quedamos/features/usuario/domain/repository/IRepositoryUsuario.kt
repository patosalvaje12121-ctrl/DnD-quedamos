package com.example.dnd_quedamos.features.usuario.domain.repository

import com.example.dnd_quedamos.features.usuario.domain.model.DataUsuario

/** Contrato de acceso a usuarios: el dominio no sabe si los datos vienen de la API o de memoria. */
interface IRepositoryUsuario {
    suspend fun bbddUsuario(ID: Int) : DataUsuario?

    suspend fun obtenerUsuario(id: Int): DataUsuario? =
        bbddUsuario(id)

    suspend fun crearUsuario(usuario: DataUsuario): DataUsuario

    suspend fun editarUsuario(usuario: DataUsuario): DataUsuario

    suspend fun eliminarUsuario(id: Int): Boolean
}