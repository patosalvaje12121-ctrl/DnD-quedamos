package com.example.dnd_quedamos.features.NFC.ui

import kotlinx.coroutines.flow.MutableStateFlow

/** Puente entre MainActivity, que recibe el tag al abrirse la app, y la pantalla NFC. */
object NfcIntentHolder {
    // Contenido "eventoId:token" pendiente de validar
    val tagPendiente = MutableStateFlow<String?>(null)
    // Instante (ms) hasta el que se ignoran tags, para no procesar dos veces el recién leído o grabado
    var ignorarIntentsHasta: Long = 0L
}