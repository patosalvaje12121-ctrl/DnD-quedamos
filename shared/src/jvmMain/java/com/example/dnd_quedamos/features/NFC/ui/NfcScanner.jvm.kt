package com.example.dnd_quedamos.features.NFC.ui

import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue

/** En escritorio no hay NFC: implementación vacía. */
@androidx.compose.runtime.Composable
actual fun rememberNfcScannerState(): com.example.dnd_quedamos.features.NFC.ui.NfcScannerState {
    val context = null
    val activity = null

    var escuchando by remember { mutableStateOf(false) }
    var emitiendo by remember { mutableStateOf(false) }
    var payloadAEscribir by remember { mutableStateOf<String?>(null) }
    var ultimoTagLeido by remember { mutableStateOf<String?>(null) }
    var tagEscritoConExito by remember { mutableStateOf(false) }
    var errorHardware by remember { mutableStateOf<String?>(null) }
    var ignorarHasta by remember { mutableStateOf(0L) }

    return remember(escuchando, emitiendo, ultimoTagLeido, tagEscritoConExito, errorHardware) {
        object : NfcScannerState {
            override val escuchando: Boolean get() = escuchando
            override val emitiendo: Boolean get() = emitiendo
            override val ultimoTagLeido: String? get() = ultimoTagLeido
            override val tagEscritoConExito: Boolean get() = tagEscritoConExito
            override val errorHardware: String? get() = errorHardware

            override fun iniciarLectura() {
                // No hace nada
            }

            override fun iniciarEscritura(payload: String) {
                // No hace nada
            }

            override fun iniciarEmision(payload: String) {
                // No hace nada
            }

            override fun detener() {
                // No hace nada
            }

            override fun limpiarEstado() {
                // No hace nada
            }
        }
    }
}