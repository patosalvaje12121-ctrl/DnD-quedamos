package com.example.dnd_quedamos

import android.app.Application
import com.example.dnd_quedamos.di.initKoin
import com.example.dnd_quedamos.notifications.notificacionesAndroidModule
import org.koin.android.ext.koin.androidContext

/** Arranca Koin antes de que se cree ninguna pantalla. */
class DndApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        initKoin {
            androidContext(this@DndApplication)
            modules(notificacionesAndroidModule) // recordatorios de eventos con notificaciones
        }
    }
}
