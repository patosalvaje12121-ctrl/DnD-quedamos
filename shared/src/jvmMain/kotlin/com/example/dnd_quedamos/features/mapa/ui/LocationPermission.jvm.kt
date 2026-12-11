package com.example.dnd_quedamos.features.mapa.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember

/** En escritorio no se pide permiso de ubicación: se da por concedido. */
@Composable
actual fun rememberLocationPermissionState(): LocationPermissionState {

    return remember() {
        object : LocationPermissionState {
            override val isGranted: Boolean = true
            override fun requestPermission() {}
            override fun openAppSettings() {}
            override val getPlatform = "desktop"
            override val isRequired = true
        }
    }
}