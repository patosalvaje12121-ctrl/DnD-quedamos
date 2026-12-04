package com.example.dnd_quedamos.core.network

import io.ktor.client.HttpClient
import io.ktor.client.HttpClientConfig
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.api.createClientPlugin
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.plugins.logging.EMPTY
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logger
import io.ktor.client.plugins.logging.Logging
import io.ktor.client.plugins.logging.SIMPLE
import io.ktor.http.HttpHeaders
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json
import com.example.dnd_quedamos.core.session.CurrentUserProvider

/**
 * URL base de la API. Debe terminar en "/" para que las rutas relativas
 * ("eventos", "usuarios/3"...) se añadan detrás en lugar de reemplazar el último segmento.
 *
 * Ahora apunta al servidor local (cd server && npm run dev): vale para escritorio y web.
 * TODO: cambiar por la URL de workers.dev al desplegar (el emulador de Android no ve "localhost").
 */
const val BASE_URL = "http://localhost:8787/api/"

/**
 * Configuración de JSON compartida por toda la app.
 * Es pública por si en algún momento hace falta (de)serializar fuera de Ktor.
 */
val AppJson: Json = Json {
    ignoreUnknownKeys = true   // si la API añade campos nuevos, no rompemos
    isLenient = true           // tolera JSON algo "sucio" (comillas, etc.)
    explicitNulls = false      // los null no se envían; los campos ausentes usan su valor por defecto
}

/**
 * Crea el único HttpClient de la app.
 *
 * @param engine motor HTTP a usar. Si es null, Ktor usa el que haya en el classpath
 *               de cada plataforma (OkHttp en Android/escritorio, fetch en web).
 *               Poder pasarle un egnine sirve principalmente para pasar un MockEngine y asi probar sin backend.
 * @param currentUserProvider si se pasa, cada petición lleva la cabecera X-User-Id con el usuario actual
 *               (así sabe el servidor quién la hace).
 */
fun createHttpClient(
    engine: HttpClientEngine? = null,
    currentUserProvider: CurrentUserProvider? = null,
): HttpClient {

    val config: HttpClientConfig<*>.() -> Unit = {

        // Lanza ClientRequestException (4xx) / ServerResponseException (5xx)
        // en vez de devolver la respuesta de error como si fuera válida.
        expectSuccess = true

        // JSON <-> clases @Serializable automáticamente en .body() y setBody()
        install(ContentNegotiation) {
            json(AppJson)
        }

        // Muestra peticiones/respuestas por consola mientras desarrollamos
        install(Logging) {
            logger = Logger.EMPTY
            level = LogLevel.NONE
            sanitizeHeader { header -> header == HttpHeaders.Authorization }
        }

        // Si el servidor no responde, fallamos en vez de esperar para siempre
        install(HttpTimeout) {
            connectTimeoutMillis = 10_000
            requestTimeoutMillis = 15_000
            socketTimeoutMillis = 15_000
        }

        // Valores por defecto de TODAS las peticiones
        defaultRequest {
            url(BASE_URL)
        }

        // TEMPORAL: el servidor se cree el id que le mandemos. Cualquiera con curl podría enviar
        // "X-User-Id: 1" y hacerse pasar por Marco. Una app real usaría un token secreto devuelto
        // por el login. Para el prototipo de clase vale, pero hay que mencionarlo en la memoria.
        if (currentUserProvider != null) {
            install(createClientPlugin("UsuarioActual") {
                onRequest { request, _ ->
                    currentUserProvider.currentUser()?.let {
                        request.headers.append("X-User-Id", it.id.toString())
                    }
                }
            })
        }
    }

    return if (engine != null) HttpClient(engine, config) else HttpClient(config)
}
