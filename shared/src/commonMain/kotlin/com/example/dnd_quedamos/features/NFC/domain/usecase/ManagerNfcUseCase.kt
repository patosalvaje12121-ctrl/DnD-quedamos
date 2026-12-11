package com.example.dnd_quedamos.features.NFC.domain.usecase

import com.example.dnd_quedamos.core.session.CurrentUserProvider
import com.example.dnd_quedamos.features.evento.domain.model.DataEvento
import com.example.dnd_quedamos.features.evento.domain.usecase.ManagerEventoUseCase

class ManagerNfcUseCase(
    private val managerEventoUseCase: ManagerEventoUseCase,
    private val currentUserProvider: CurrentUserProvider
) {
    /**
     * Obtiene los eventos disponibles para pintarlos en el mapa.
     * TODO: filtrar por distancia (ej. a menos de 20km del usuario)
     * o por tipo de juego (rol, cartas), se hace aquí.
     */
    suspend fun obtenerEvento(id_evento: Int): Result<DataEvento> =
        managerEventoUseCase.ObtenerEvento(id_evento)

    suspend fun usuarioActualId(): Int? =
        currentUserProvider.currentUser()?.id

    suspend fun usuarioActualManager(id_evento: Int): Boolean =
        currentUserProvider.currentUser()?.id == managerEventoUseCase.ObtenerEvento(id_evento).getOrNull()?.organizadorId

    suspend fun generarTokenNfcEvento(eventoId: Int): String =
        managerEventoUseCase.generarTokenNfcEvento(eventoId)

    suspend fun validarAsistenciaNfc(eventoId: Int, token: String): Boolean =
        managerEventoUseCase.validarAsistenciaNfc(eventoId, token)

    suspend fun nombreEvento(idEvento: Int): String {

        managerEventoUseCase.ObtenerEvento(idEvento).onSuccess { event ->
            return event.nombre
        }.onFailure {
            return ""
        }
        return ""
    }
}