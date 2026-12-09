package com.example.dnd_quedamos.features.navegacion.domain.model

import com.example.dnd_quedamos.Route
import com.example.dnd_quedamos.core.ui.skins.DndSkins
import org.jetbrains.compose.resources.DrawableResource
import kotlin.reflect.KClass

/** Cada pestaña: icono, descripción (solo accesibilidad), ruta destino y tipo de ruta para saber si está activa. */
internal data class DestinoNav(
    val icono: DrawableResource,
    val descripcion: String,
    val ruta: Any,
    val tipoRuta: KClass<*>,
    val esInicio: Boolean = false,
)

private val gestion = DestinoNav(DndSkins.Iconos.navCrearEvento, "Administrar eventos", Route.GestionEvento, Route.GestionEvento::class)
private val chats = DestinoNav(DndSkins.Iconos.navMensajes, "Chats", Route.ChatRoot, Route.ChatRoot::class)
private val inicio = DestinoNav(DndSkins.Iconos.navInicio, "Inicio", Route.Home, Route.Home::class, esInicio = true)
private val mapa = DestinoNav(DndSkins.Iconos.navMapa, "Mapa", Route.MainMap, Route.MainMap::class)
private val perfil = DestinoNav(DndSkins.Iconos.navPerfil, "Perfil", Route.UserProfile(-1), Route.UserProfile::class)

internal val destinosPhone = listOf(gestion, chats, inicio, mapa, perfil)

internal val destinosDesktop = listOf(inicio, chats, mapa, gestion, perfil)
