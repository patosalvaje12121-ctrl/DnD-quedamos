package com.example.dnd_quedamos.features.chat.presentation

import com.example.dnd_quedamos.features.chat.domain.model.DataChat
import com.example.dnd_quedamos.features.chat.domain.model.DataMensaje

/** Estado de envío de un mensaje tal y como se ve en pantalla. */
enum class EstadoEnvio { ENVIADO, ENVIANDO, ERROR }

/** Mensaje + su estado de envío. Los pendientes usan ids negativos temporales. */
data class MensajeUi(
    val mensaje: DataMensaje,
    val estado: EstadoEnvio = EstadoEnvio.ENVIADO,
)

data class ChatUiState(
    val chat: DataChat? = null,
    val mensajes: List<MensajeUi> = emptyList(), // del más antiguo al más reciente
    val input: String = "",
    val currentUserId: Int? = null,
    val cargando: Boolean = true,
    val error: String? = null,                    // para el snackbar (se borra con errorMostrado())
    val otroUsuarioId: Int? = null,
) {
}
