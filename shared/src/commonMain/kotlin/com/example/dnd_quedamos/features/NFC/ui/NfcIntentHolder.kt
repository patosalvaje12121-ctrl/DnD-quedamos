package com.example.dnd_quedamos.features.NFC.ui

import kotlinx.coroutines.flow.MutableStateFlow

object NfcIntentHolder {
    // Guarda "eventoId:token" (ej. "5:fece3d7c...") cuando se abre la app desde un tag NFC
    val tagPendiente = MutableStateFlow<String?>(null)
}