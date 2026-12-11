package com.example.dnd_quedamos.features.NFC.ui

import kotlinx.coroutines.flow.MutableStateFlow

object NfcIntentHolder {
    val tagPendiente = MutableStateFlow<String?>(null)
    var ignorarIntentsHasta: Long = 0L
}