package com.example.dnd_quedamos.core.network

import com.example.dnd_quedamos.features.usuario.data.remote.dto.UsuarioDto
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
import kotlinx.serialization.Serializable

/**
 * Usuarios de ejemplo con los que arranca el servidor falso.
 *  - Usuario 1 (Marco): es el usuario de FakeCurrentUserProvider y además administrador.
 *  - Usuario 4 (Sara): sin biografía, para probar el perfil vacío.
 */
internal val usuariosFalsos: List<UsuarioDto> = listOf(
    UsuarioDto(1, "Marco",  imagenId = 7, biografia = "Máster de la campaña de los jueves.", eventosAsistidos = listOf(4, 8, 10, 11, 12, 13, 14, 15, 16, 17)),
    UsuarioDto(2, "Ana",  imagenId = 4, biografia = "Me encantan los one-shots de terror.", eventosAsistidos = listOf(8, 10, 12)),
    UsuarioDto(3, "Luis",  imagenId = 3, biografia = "Jugador de Curse of Strahd.", eventosAsistidos = listOf(4, 8, 11, 12, 13, 14, 15, 16, 17)),
    UsuarioDto(4, "Sara", imagenId = 6),
)

/**
 * Parte de usuarios del "servidor falso" (ver FakeApiEngine.kt). Guarda los usuarios en memoria
 * mientras la app esté abierta.
 *
 * Rutas:
 *   GET    /api/usuarios/me/permisos -> permisos del usuario autenticado (401 sin sesión)
 *   GET    /api/usuarios/{id}        -> un usuario (404 si no existe)
 *   POST   /api/usuarios             -> crear / registrarse (el servidor pone el id; 400 sin nombre)
 *   PUT    /api/usuarios/{id}        -> editar (solo uno mismo: 401 sin sesión, 403 si es otro)
 *   DELETE /api/usuarios/{id}        -> borrar (solo uno mismo: 401 sin sesión, 403 si es otro)
 *
 * GET /api/usuarios (la lista) la contesta FakeChatServer, que va antes en FakeApiEngine.
 */
internal object FakeUsuarioServer {

    private val administradores = setOf(1)

    private val mutex = Mutex()
    private val usuarios = usuariosFalsos.toMutableList()
    private var nextId = (usuarios.maxOfOrNull { it.id } ?: 0) + 1

    /** Los nombres son únicos ignorando mayúsculas y espacios en los extremos. */
    private fun nombreOcupado(nombre: String, exceptoId: Int? = null): Boolean =
        usuarios.any { it.id != exceptoId && it.nombre.trim().equals(nombre.trim(), ignoreCase = true) }

    /** id -> nombre actual de cada usuario, para el chat. */
    suspend fun nombres(): Map<Int, String> = mutex.withLock { usuarios.associate { it.id to it.nombre } }

    fun esAdmin(usuarioAutenticadoId: Int?): Boolean =
        usuarioAutenticadoId != null &&
                usuarioAutenticadoId in administradores

    /** Devuelve la respuesta si la petición es de usuarios, o null para que la maneje otra parte. */
    suspend fun manejar(
        scope: MockRequestHandleScope,
        request: HttpRequestData,
        usuarioAutenticadoId: Int?,
    ): HttpResponseData? {

        val seg = request.url.encodedPath
            .removePrefix("$API/")
            .trimEnd('/')
            .split("/")

        if (seg[0] != "usuarios") return null

        val method = request.method
        val cuerpo = if (method == HttpMethod.Post || method == HttpMethod.Put) {
            request.body.toByteArray().decodeToString()
        } else ""

        return mutex.withLock {
            with(scope) {
                val id = seg.getOrNull(1)?.toIntOrNull()
                when {
                    // GET usuarios/me/permisos
                    seg == listOf("usuarios", "me", "permisos") -> when {
                        method != HttpMethod.Get -> respondError(HttpStatusCode.MethodNotAllowed)
                        usuarioAutenticadoId == null -> respondError(HttpStatusCode.Unauthorized)
                        else -> respondJson(
                            AppJson.encodeToString(PermisosUsuarioDto(esAdmin(usuarioAutenticadoId)))
                        )
                    }

                    // POST usuarios
                    method == HttpMethod.Post && seg.size == 1 -> {
                        val recibido = AppJson.decodeFromString<UsuarioDto>(cuerpo)
                        val nombre = recibido.nombre.trim()
                        if (nombre.isBlank() || nombre.length > 50) {
                            respondError(HttpStatusCode.BadRequest)
                        } else if (nombreOcupado(nombre)) {
                            // El nombre ya lo usa otra cuenta.
                            respondError(HttpStatusCode.Conflict)
                        } else {
                            val nuevo = recibido.copy(id = nextId++, nombre = nombre)
                            usuarios += nuevo
                            respondJson(AppJson.encodeToString(nuevo), HttpStatusCode.Created)
                        }
                    }

                    // Todo lo demás es usuarios/{id} con un usuario que exista
                    seg.size != 2 || id == null -> null
                    usuarios.none { it.id == id } -> respondError(HttpStatusCode.NotFound)

                    // GET usuarios/{id}
                    method == HttpMethod.Get ->
                        respondJson(AppJson.encodeToString(usuario(id)))

                    // PUT y DELETE: solo sobre uno mismo
                    usuarioAutenticadoId == null -> respondError(HttpStatusCode.Unauthorized)
                    usuarioAutenticadoId != id -> respondError(HttpStatusCode.Forbidden)

                    // PUT usuarios/{id}
                    method == HttpMethod.Put -> {
                        val editado = AppJson.decodeFromString<UsuarioDto>(cuerpo).copy(id = id)
                        val nombre = editado.nombre.trim()
                        if (nombre.isBlank() || nombre.length > 50) {
                            respondError(HttpStatusCode.BadRequest)
                        } else if (nombreOcupado(nombre, exceptoId = id)) {
                            respondError(HttpStatusCode.Conflict)
                        } else {
                            val actualizado = editado.copy(nombre = nombre)
                            usuarios[usuarios.indexOf(usuario(id))] = actualizado
                            respondJson(AppJson.encodeToString(actualizado))
                        }
                    }

                    // DELETE usuarios/{id}
                    method == HttpMethod.Delete -> {
                        usuarios.removeAll { it.id == id }
                        respond("", HttpStatusCode.NoContent)
                    }

                    else -> respondError(HttpStatusCode.MethodNotAllowed)
                }
            }
        }
    }


    /**
     * Crea un perfil desde el endpoint de registro de FakeLoginServer.
     * Reutiliza la misma lista de usuarios y el mismo contador de IDs del CRUD.
     * Así no mantenemos dos colecciones de perfiles distintas.
     */
    suspend fun crearDesdeRegistro(nombre: String, biografia: String): UsuarioDto? = mutex.withLock {
        // El mismo mutex protege la comprobación y el alta: dos registros simultáneos
        // no pueden tener el mismo nombre.
        val nombreLimpio = nombre.trim()
        if (nombreOcupado(nombreLimpio)) return@withLock null
        val nuevo = UsuarioDto(id = nextId++, nombre = nombreLimpio, biografia = biografia)
        usuarios += nuevo
        nuevo
    }

    /**
     * Busca los datos públicos del usuario para devolverlos tras validar credenciales.
     * El hash de la contraseña NUNCA se añade al UsuarioDto.
     */
    suspend fun buscarDesdeAuth(nombre: String): UsuarioDto? = mutex.withLock {
        // Se busca en la lista de perfiles para incluir las ediciones del nombre.
        usuarios.firstOrNull { it.nombre.trim().equals(nombre.trim(), ignoreCase = true) }
    }

    // ---------- helpers (llamar siempre con el mutex cogido) ----------

    private fun usuario(id: Int): UsuarioDto = usuarios.first { it.id == id }
}

@Serializable
internal data class PermisosUsuarioDto(
    val esAdmin: Boolean
)
