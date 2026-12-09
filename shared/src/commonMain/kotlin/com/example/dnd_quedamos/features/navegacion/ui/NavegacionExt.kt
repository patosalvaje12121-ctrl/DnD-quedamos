package com.example.dnd_quedamos.features.navegacion.ui

import androidx.navigation.NavController
import com.example.dnd_quedamos.Route
import com.example.dnd_quedamos.features.navegacion.domain.model.DestinoNav

internal fun NavController.irA(destino: DestinoNav, save: Boolean = false) {
    navigate(destino.ruta) {
        if (destino.esInicio) {
            popUpTo(Route.Home) { inclusive = true }
            launchSingleTop = true
        } else {
            popUpTo(Route.Home) { saveState = save }
            launchSingleTop = true
            restoreState = save
        }
    }
}
