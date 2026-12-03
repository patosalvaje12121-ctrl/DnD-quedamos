package com.example.dnd_quedamos.features.insignia.domain.usecase

import com.example.dnd_quedamos.features.evento.domain.model.DataEvento
import com.example.dnd_quedamos.features.evento.domain.repository.IRepositoryEvento
import com.example.dnd_quedamos.features.insignia.domain.model.EstadisticasUsuario
import com.example.dnd_quedamos.features.insignia.domain.model.Insignia
import kotlinx.coroutines.CancellationException

/**
 * Las insignias no se guardan: se calculan a partir de los eventos cada vez que se piden.
 * TODO: igual que MisEventos/EventosApuntado, descarga todos los eventos y filtra en la app.
 */
class InsigniasUseCase(
    private val repositoryEvento: IRepositoryEvento,
) {

    /** Insignias que ha conseguido el usuario. */
    suspend fun obtener(usuarioId: Int): Result<List<Insignia>> = runSafe {
        val stats = estadisticas(usuarioId, repositoryEvento.bbddEvento())
        Insignia.entries.filter { it.conseguida(stats) }
    }

    private fun estadisticas(usuarioId: Int, eventos: List<DataEvento>): EstadisticasUsuario {
        val asistidos = eventos.filter { it.esPasado() && usuarioId in it.participantes }
        return EstadisticasUsuario(
            organizados = eventos.count { it.organizadorId == usuarioId },
            asistidos = asistidos.size,
            tiposDistintos = asistidos.map { it.tipoActividad }.distinct().size,
        )
    }

    private inline fun <T> runSafe(block: () -> T): Result<T> = try {
        Result.success(block())
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }
}
