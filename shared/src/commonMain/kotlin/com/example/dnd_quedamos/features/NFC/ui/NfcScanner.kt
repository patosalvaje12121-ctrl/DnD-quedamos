package com.example.dnd_quedamos.features.NFC.ui

import androidx.compose.runtime.Composable

interface NfcScannerState {
    /** True cuando el lector está activo esperando que acerques un tag. */
    val escuchando: Boolean

    /** True cuando el lector está emitiendo un tag. */
    val emitiendo: Boolean

    /** Último texto leído del tag (ej. "5:fece3d7c..."), o null si aún no se ha leído nada. */
    val ultimoTagLeido: String?

    /** True cuando la última operación de escritura en el tag terminó con éxito. */
    val tagEscritoConExito: Boolean

    /** Mensaje de error si falló la lectura o la escritura física en el chip NFC. */
    val errorHardware: String?

    /** Activa el modo lectura para detectar un tag y extraer su contenido. */
    fun iniciarLectura()

    /** Activa el modo emisión para emitir [payload] (ej. "5:fece3d7c..."). */
    fun iniciarEmision(payload: String)

    /** Activa el modo escritura para grabar [payload] (ej. "5:fece3d7c...") en el próximo tag que se acerque. */
    fun iniciarEscritura(payload: String)

    /** Detiene el lector/escritor NFC (vuelve a reposo). */
    fun detener()

    /** Limpia los resultados anteriores (ultimoTagLeido, tagEscritoConExito, errorHardware). */
    fun limpiarEstado()
}

/**
 * Contrato multiplataforma para consultar y solicitar permisos de ubicación.
 */
@Composable
expect fun rememberNfcScannerState(): NfcScannerState