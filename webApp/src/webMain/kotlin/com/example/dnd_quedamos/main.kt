package com.example.dnd_quedamos

import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.window.ComposeViewport
import com.example.dnd_quedamos.di.initKoin
import org.jetbrains.skiko.wasm.onWasmReady

@OptIn(ExperimentalComposeUiApi::class)
@Suppress("INVISIBLE_MEMBER", "INVISIBLE_REFERENCE")
fun main() {
    initKoin()
    onWasmReady {
        org.maplibre.compose.gljs.SkikoGpuBridge.install()
        ComposeViewport {
            App()
        }
    }
}
