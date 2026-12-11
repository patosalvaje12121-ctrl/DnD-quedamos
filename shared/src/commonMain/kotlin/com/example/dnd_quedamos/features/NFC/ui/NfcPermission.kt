package com.example.dnd_quedamos.features.NFC.ui

import androidx.compose.runtime.Composable

interface NfcPermissionState {
    val isGranted: Boolean
    val estanDisponibles: Boolean
    fun requestPermission()
    fun openAppSettings()

    val getPlatform: String

    val isRequired: Boolean
}

/**
 * Contrato multiplataforma para consultar y solicitar permisos de ubicación.
 */
@Composable
expect fun rememberNfcPermissionState(): NfcPermissionState