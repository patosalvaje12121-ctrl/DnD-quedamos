package com.example.dnd_quedamos

import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.graphics.decodeToImageBitmap
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import com.example.dnd_quedamos.di.initKoin
import com.example.dnd_quedamos.resources.Mascot
import org.maplibre.compose.desktop.ProvideMapHost
import org.maplibre.compose.desktop.rememberAwtComposeMapHost
import com.example.dnd_quedamos.resources.Res
import kotlinx.coroutines.runBlocking

fun main() {
    initKoin()
    application {

        val iconBytes = runBlocking { Res.readBytes("drawable/Mascot.png") }
        val icon = BitmapPainter(iconBytes.decodeToImageBitmap())

        Window(
            onCloseRequest = ::exitApplication,
            title = "DnDquedamos",
            icon = icon
        ) {
            // MapLibre necesita la ventana AWT para poder dibujar el mapa en escritorio
            val mapHost = rememberAwtComposeMapHost(window)
            ProvideMapHost(host = mapHost) {
                App()
            }
        }
    }
}