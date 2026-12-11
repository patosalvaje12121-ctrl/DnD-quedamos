package com.example.dnd_quedamos.features.NFC.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.LocalLifecycleOwner

/** En escritorio no hay NFC: nunca está disponible. */
@Composable
actual fun rememberNfcPermissionState(): NfcPermissionState {
    val context = null
    val lifecycleOwner = LocalLifecycleOwner.current

    val isGranted: Boolean = false
    val estanDisponibles: Boolean = false

    fun openAppSettings(){

    }

    val getPlatform: String = "web"

    val isRequired: Boolean = false

    var permisosConcedidos by remember { mutableStateOf(false) }
    var yaSeHaPedido by remember { mutableStateOf(false) }


    return remember(permisosConcedidos, yaSeHaPedido) {
        object : NfcPermissionState {
            override val isGranted: Boolean get() = permisosConcedidos
            override val estanDisponibles: Boolean = false

            override fun requestPermission() {
                openAppSettings()
            }

            override fun openAppSettings() {
                // No hace nada
            }

            override val getPlatform = "android"
            override val isRequired = true
        }
    }
}