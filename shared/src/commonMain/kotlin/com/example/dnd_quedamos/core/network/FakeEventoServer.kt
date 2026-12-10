package com.example.dnd_quedamos.core.network

import com.example.dnd_quedamos.core.network.FakeEventoServer.participantes
import com.example.dnd_quedamos.features.evento.data.remote.dto.EventoDto
import com.example.dnd_quedamos.features.evento.data.remote.dto.NfcTokenResponseDto
import com.example.dnd_quedamos.features.evento.data.remote.dto.ParticipanteDto
import com.example.dnd_quedamos.features.evento.data.remote.dto.UbicacionDto
import com.example.dnd_quedamos.features.evento.data.remote.dto.ValidarNfcRequestDto
import com.example.dnd_quedamos.features.evento.data.remote.dto.ValidarNfcResponseDto
import io.ktor.client.engine.mock.MockRequestHandleScope
import io.ktor.client.engine.mock.respond
import io.ktor.client.engine.mock.respondError
import io.ktor.client.engine.mock.toByteArray
import io.ktor.client.request.HttpRequestData
import io.ktor.client.request.HttpResponseData
import io.ktor.http.HttpMethod
import io.ktor.http.HttpStatusCode
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/**
 * Datos de ejemplo con los que arranca el servidor falso.
 *
 * Están pensados para probar casos concretos:
 *  - Fechas fijas (ISO-8601 en UTC, igual que la API real): no cambian al reiniciar la app, así
 *    los avisos programados (RecordatorioEventos) no se mueven cada vez que se abre.
 *    El evento 4 está en el pasado. OJO: con el tiempo los demás también quedarán en el pasado
 *    (y CrearEvento/EditarEvento no aceptan fechas pasadas): habrá que actualizarlas.
 *  - Coordenadas por Madrid, para que el mapa muestre chinchetas cerca.
 *  - Evento 2 completo (3/3) para probar "no quedan plazas".
 *  - Evento 5 sin descripción ni dirección (null -> "" en el mapper) y organizado por el usuario
 *    actual (1, Marco) para probar editar/cancelar.
 *  - Evento 6 con un tipo que la app no conoce ("TORNEO") -> el mapper lo convierte en OTRO.
 *
 * Los ids de usuario son los de FakeChatServer: 1 Marco, 2 Ana, 3 Luis, 4 Sara.
 * FakeChatServer usa esta lista para crear los chats de ejemplo de los eventos 1 y 4.
 */
internal val eventosFalsos: List<EventoDto> = listOf(
    EventoDto(
        1, "Partida en la biblioteca", "Sesión 0 de la nueva campaña. Traed fichas de personaje.",
        "2026-11-21T17:00:00Z", 1, UbicacionDto("Biblioteca María Zambrano, Ciudad Universitaria", 40.4508, -3.7277),
        "ROL", organizadorId = 3, maxParticipantes = 6,
    ),
    EventoDto(
        2, "One-shot de terror", "Aventura corta nivel 3. Plazas limitadas a 3 jugadores.",
        "2026-11-19T18:00:00Z", 2, UbicacionDto("Parque del Oeste, Madrid", 40.4296, -3.7244),
        "ROL", organizadorId = 2, maxParticipantes = 3,
    ),
    EventoDto(
        3, "Taller de pintura de minis", "Trae tus miniaturas, ponemos pinturas y pinceles.",
        "2026-11-25T16:00:00Z", 3, UbicacionDto("Calle de Embajadores 35, Lavapiés", 40.4087, -3.7012),
        "WARGAME", organizadorId = 4, maxParticipantes = 10,
    ),
    EventoDto(
        4, "Campaña Curse of Strahd", "Sesión 12. Seguimos en el castillo.",
        "2026-11-15T17:00:00Z", 4, UbicacionDto("Parque del Retiro, Madrid", 40.4153, -3.6844),
        "ROL", organizadorId = 3, maxParticipantes = 5,
    ),
    EventoDto(
        5, "Noche de juegos de mesa", null,
        "2026-12-02T19:00:00Z", 5, UbicacionDto(null, 40.4260, -3.7040),
        "JUEGOS_DE_MESA", organizadorId = 1, maxParticipantes = 8,
    ),
    EventoDto(
        6, "Torneo de Magic", "Formato draft. Inscripción en la tienda.",
        "2026-12-18T10:00:00Z", 6, UbicacionDto("Calle de Fuencarral 80, Malasaña", 40.4255, -3.7018),
        "TORNEO", organizadorId = 2, maxParticipantes = 32,
    ),
    EventoDto(
        7, "Convención de rol de Madrid", "Mesas abiertas, charlas y tiendas durante todo el día.",
        "2027-01-02T09:00:00Z", 7, UbicacionDto("IFEMA, Madrid", 40.4637, -3.6164),
        "CONVENCION", organizadorId = 4, maxParticipantes = 500,
    ),
)

/**
 * Parte de eventos del "servidor falso" (ver FakeApiEngine.kt). Guarda eventos y participantes
 * en memoria mientras la app esté abierta: crear, editar, cancelar, apuntarse y desapuntarse
 * se ven al volver a pedir los datos.
 *
 * Rutas:
 *   GET    /api/eventos                              -> todos los eventos
 *   GET    /api/eventos/{id}                         -> un evento
 *   POST   /api/eventos                              -> crear (el servidor pone el id y apunta al organizador)
 *   PUT    /api/eventos/{id}                         -> editar (id y organizador no se pueden cambiar)
 *   DELETE /api/eventos/{id}                         -> cancelar
 *   GET    /api/eventos/{id}/participantes           -> ids de los apuntados
 *   POST   /api/eventos/{id}/participantes           -> apuntarse (409 si ya estaba o está completo)
 *   DELETE /api/eventos/{id}/participantes/{usuario} -> desapuntarse (404 si no estaba)
 *
 * Los eventos se guardan SIN participantes; el campo "participantes" se rellena al responder,
 * así solo hay una fuente de verdad (el mapa [participantes]).
 */
internal object FakeEventoServer {

    private val mutex = Mutex()
    private val eventos = eventosFalsos.toMutableList()
    private val participantes: MutableMap<Int, MutableList<Int>> = mutableMapOf(
        1 to mutableListOf(1, 2, 3, 4),
        2 to mutableListOf(2, 3, 4),      // completo (max 3)
        3 to mutableListOf(4),
        4 to mutableListOf(1, 3),
        5 to mutableListOf(1),
        6 to mutableListOf(2, 4),
        7 to mutableListOf(),
    )
    private var nextId = (eventos.maxOfOrNull { it.id } ?: 0) + 1

    /** Para otras partes del servidor falso (p. ej. el chat de un evento). */
    suspend fun buscarEvento(id: Int): EventoDto? = mutex.withLock { eventos.find { it.id == id } }

    /** Devuelve la respuesta si la petición es de eventos, o null para que la maneje otra parte. */
    suspend fun manejar(scope: MockRequestHandleScope, request: HttpRequestData, usuarioAutenticadoId: Int?): HttpResponseData? {
        val seg = request.url.encodedPath.removePrefix("$API/").trimEnd('/').split("/")
        if (seg[0] != "eventos") return null
        val method = request.method
        val cuerpo = if (method == HttpMethod.Post || method == HttpMethod.Put) {
            request.body.toByteArray().decodeToString()
        } else ""

        return mutex.withLock {
            with(scope) {
                val id = seg.getOrNull(1)?.toIntOrNull()
                when {
                    // GET eventos
                    method == HttpMethod.Get && seg.size == 1 ->
                        respondJson(AppJson.encodeToString(eventos.map { it.conParticipantes() }))

                    // POST eventos
                    method == HttpMethod.Post && seg.size == 1 -> {
                        val nuevo = AppJson.decodeFromString<EventoDto>(cuerpo).copy(id = nextId++)
                        eventos += nuevo
                        participantes[nuevo.id] = mutableListOf(nuevo.organizadorId)
                        respondJson(AppJson.encodeToString(nuevo.conParticipantes()), HttpStatusCode.Created)
                    }

                    // Todo lo demás necesita un evento que exista
                    id == null -> respondError(HttpStatusCode.NotFound)
                    eventos.none { it.id == id } -> respondError(HttpStatusCode.NotFound)

                    // Editar y cancelar: solo el organizador o un administrador
                    (method == HttpMethod.Put || method == HttpMethod.Delete) && seg.size == 2 &&
                        usuarioAutenticadoId == null -> respondError(HttpStatusCode.Unauthorized)

                    (method == HttpMethod.Put || method == HttpMethod.Delete) && seg.size == 2 &&
                        evento(id).organizadorId != usuarioAutenticadoId &&
                        !FakeUsuarioServer.esAdmin(usuarioAutenticadoId) ->
                        respondError(HttpStatusCode.Forbidden)

                    // GET eventos/{id}
                    method == HttpMethod.Get && seg.size == 2 ->
                        respondJson(AppJson.encodeToString(evento(id).conParticipantes()))

                    // PUT eventos/{id}
                    method == HttpMethod.Put && seg.size == 2 -> {
                        val actual = evento(id)
                        val editado = AppJson.decodeFromString<EventoDto>(cuerpo)
                            .copy(id = id, organizadorId = actual.organizadorId)
                        eventos[eventos.indexOf(actual)] = editado
                        respondJson(AppJson.encodeToString(editado.conParticipantes()))
                    }

                    // DELETE eventos/{id}
                    method == HttpMethod.Delete && seg.size == 2 -> {
                        eventos.removeAll { it.id == id }
                        participantes.remove(id)
                        respond("", HttpStatusCode.NoContent)
                    }

                    // GET eventos/{id}/participantes
                    method == HttpMethod.Get && seg.size == 3 && seg[2] == "participantes" ->
                        respondJson(AppJson.encodeToString(apuntados(id).toList()))

                    // POST eventos/{id}/participantes
                    method == HttpMethod.Post && seg.size == 3 && seg[2] == "participantes" -> {
                        val usuarioId = AppJson.decodeFromString<ParticipanteDto>(cuerpo).usuarioId
                        val lista = apuntados(id)
                        if (usuarioId in lista || lista.size >= evento(id).maxParticipantes) {
                            respondError(HttpStatusCode.Conflict)
                        } else {
                            lista += usuarioId
                            respond("", HttpStatusCode.Created)
                        }
                    }

                    // DELETE eventos/{id}/participantes/{usuarioId}
                    method == HttpMethod.Delete && seg.size == 4 && seg[2] == "participantes" -> {
                        val usuarioId = seg[3].toIntOrNull()
                        if (usuarioId != null && apuntados(id).remove(usuarioId)) {
                            respond("", HttpStatusCode.NoContent)
                        } else {
                            respondError(HttpStatusCode.NotFound)
                        }
                    }

                    // GET eventos/{id}/nfc-token -> el máster pide el token para grabarlo en el NFC
                    method == HttpMethod.Get && seg.size == 3 && seg[2] == "nfc-token" -> {
                        val ev = evento(id)
                        if (usuarioAutenticadoId == null) {
                            respondError(HttpStatusCode.Unauthorized)
                        } else if (ev.organizadorId != usuarioAutenticadoId) {
                            respondError(HttpStatusCode.Forbidden)
                        } else {
                            val token = NfcTokenDemo.generar(ev.id, ev.organizadorId)
                            respondJson(AppJson.encodeToString(NfcTokenResponseDto(ev.id, token)))
                        }
                    }

                    // POST eventos/{id}/validar-nfc -> el jugador escanea el tag NFC y envía el token
                    method == HttpMethod.Post && seg.size == 3 && seg[2] == "validar-nfc" -> {
                        if (usuarioAutenticadoId == null) {
                            respondError(HttpStatusCode.Unauthorized)
                        } else {
                            val ev = evento(id)
                            val req = AppJson.decodeFromString<ValidarNfcRequestDto>(cuerpo)
                            val esValido = NfcTokenDemo.validar(req.token, ev.id, ev.organizadorId)
                            if (!esValido) {
                                respondError(HttpStatusCode.Unauthorized)
                            } else {
                                // Opcional: si no estaba apuntado o para marcar asistencia en memoria
                                respondJson(AppJson.encodeToString(ValidarNfcResponseDto(validado = true)))
                            }
                        }
                    }

                    // Otras rutas bajo /eventos (p. ej. eventos/{id}/chat la contesta FakeChatServer antes)
                    else -> null
                }
            }
        }
    }

    // ---------- helpers (llamar siempre con el mutex cogido) ----------

    private fun evento(id: Int): EventoDto = eventos.first { it.id == id }

    private fun apuntados(id: Int): MutableList<Int> = participantes.getOrPut(id) { mutableListOf() }

    private fun EventoDto.conParticipantes(): EventoDto = copy(participantes = apuntados(id).toList())
}
