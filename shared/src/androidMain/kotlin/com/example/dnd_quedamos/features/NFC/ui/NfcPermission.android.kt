package com.example.dnd_quedamos.features.NFC.ui

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.nfc.NfcAdapter
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner

@Composable
actual fun rememberNfcPermissionState(): NfcPermissionState {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    fun revisarDisponibles(): Boolean {
        val nfcAdapter = NfcAdapter.getDefaultAdapter(context)
        return nfcAdapter != null
    }

    fun revisarConcedidos(): Boolean {
        if (revisarDisponibles()){
            val nfcAdapter = NfcAdapter.getDefaultAdapter(context)
            return nfcAdapter?.isEnabled == true
        }

        return false
    }

    var permisosDisponibles by remember { mutableStateOf(revisarDisponibles()) }
    var permisosConcedidos by remember { mutableStateOf(revisarConcedidos()) }
    var yaSeHaPedido by remember { mutableStateOf(false) }

    // Reacciona al instante cuando el usuario vuelve de los Ajustes del sistema (ON_RESUME)
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                permisosDisponibles = revisarDisponibles()
                permisosConcedidos = revisarConcedidos()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    return remember(permisosConcedidos, yaSeHaPedido) {
        object : NfcPermissionState {
            override val isGranted: Boolean get() = permisosConcedidos
            override val estanDisponibles: Boolean get() = permisosDisponibles

            override fun requestPermission() {
                openAppSettings()
            }
            override fun openAppSettings() {
                try {
                    val intent = Intent(Settings.ACTION_NFC_SETTINGS).apply {
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    }
                    context.startActivity(intent)
                } catch (e: Exception) {
                    // Fallback por si el fabricante (ej. algunos Xiaomi/Huawei) no tiene esa ruta directa
                    val fallbackIntent = Intent(Settings.ACTION_SETTINGS).apply {
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    }
                    context.startActivity(fallbackIntent)
                }
            }

            override val getPlatform = "android"
            override val isRequired = true
        }
    }
}