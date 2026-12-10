package com.example.dnd_quedamos

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import coil3.ImageLoader
import coil3.compose.setSingletonImageLoaderFactory
import coil3.request.crossfade
import com.example.dnd_quedamos.core.ui.theme.DndTheme
import com.example.dnd_quedamos.features.NFC.ui.VistaNFC
import com.example.dnd_quedamos.features.chat.domain.model.TipoChat
import com.example.dnd_quedamos.features.chat.domain.model.asInt
import com.example.dnd_quedamos.features.chat.ui.ChatDirectoResolver
import com.example.dnd_quedamos.features.chat.ui.ChatEventoResolver
import com.example.dnd_quedamos.features.chat.ui.ChatScreenRoot
import com.example.dnd_quedamos.features.chat.ui.ChatView
import com.example.dnd_quedamos.features.chat.ui.NuevoChatScreen
import com.example.dnd_quedamos.features.evento.ui.HomeEventViewRoot
import com.example.dnd_quedamos.features.evento.ui.PantallaFormularioEvento
import com.example.dnd_quedamos.features.evento.ui.PantallaGestion
import com.example.dnd_quedamos.features.evento.ui.PantallaViewEvent
import com.example.dnd_quedamos.features.mapa.ui.VistaMainMapa
import com.example.dnd_quedamos.features.usuario.ui.ViewUserRoot
import com.example.dnd_quedamos.resources.Res
import com.example.dnd_quedamos.resources.app_logo
import org.jetbrains.compose.resources.painterResource

@Composable
fun App(
    toScreen: Route? = null,
    onToScreenConsumed: () -> Unit = {}
) {
    val navController = rememberNavController();
    //val destinoActual = navController.currentBackStackEntryAsState().value?.destination

    setSingletonImageLoaderFactory { context ->
        ImageLoader.Builder(context)
            .crossfade(true)
            .build()
    }


    DndTheme {
        AppNavigationSuite(navController) {
            Scaffold(
                modifier = Modifier.fillMaxSize(),
                // The suite already handles the system bar insets for the bar/rail,
                // so the inner Scaffold must not add the bottom/side insets again
                contentWindowInsets = WindowInsets(0, 0, 0, 0),
                topBar = {
                    CenterAlignedTopAppBar(
                        colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                        title = { Image(
                            painter = painterResource(Res.drawable.app_logo),
                            contentDescription = "DnD Quedamos",
                            modifier = Modifier.height(80.dp),
                            contentScale = ContentScale.Fit,
                        )
                        }
                    )
                },

                ) { innerPadding ->

                // Navegar a una pantalla cuando toScreen vale algo, por ejemplo con una notificacion
                LaunchedEffect(toScreen) {
                    toScreen?.let {
                        navController.navigate(it) { launchSingleTop = true }
                        onToScreenConsumed()
                    }
                }


                NavHost(
                    navController = navController,
                    startDestination = Route.Home,
                    modifier = Modifier.padding(innerPadding)
                ) {
                    composable<Route.Home> {
                        HomeEventViewRoot(
                            onAbrirDesc = { eventoId ->
                                navController.navigate(
                                    Route.InspectEvent(
                                        eventoId
                                    )
                                )
                            },
                            onAbrirChat = { eventoId ->
                                navController.navigate(
                                    Route.ChatEvento(
                                        eventoId
                                    )
                                )
                            }
                        )
                    }
                    composable<Route.InspectEvent> { entry ->
                        val ruta = entry.toRoute<Route.InspectEvent>()
                        PantallaViewEvent(
                            eventoId = ruta.eventID,
                            onBack = { navController.popBackStack() },
                            onAbrirChat = {
                                navController.navigate(
                                    Route.ChatEvento(
                                        ruta.eventID
                                    )
                                )
                            },
                            abrirVistaNfc = { idEvento ->
                                navController.navigate(Route.MainNFC(idEvento))
                            },
                            onEditar = { navController.navigate(Route.EditEvent(ruta.eventID)) },
                        )
                    }

                    composable<Route.MainNFC> { backStackEntry ->
                        val ruta = backStackEntry.toRoute<Route.MainNFC>()
                        VistaNFC(
                            idEvento = ruta.eventoId
                        )
                    }

                    // ---------- Gestión de eventos ----------
                    composable<Route.GestionEvento> {
                        PantallaGestion(
                            onAbrirChat = { i ->
                                navController.navigate(
                                    Route.ChatEvento(
                                        i
                                    )
                                )
                            },
                            onAbrirNfc = { i ->
                                navController.navigate(Route.MainNFC(i))
                            }
                        )
                    }
                    composable<Route.CreateEvent> {
                        PantallaFormularioEvento(
                            eventoId = -1, // -1 = crear uno nuevo
                            onBack = { navController.popBackStack() },
                            onGuardado = { navController.popBackStack() },
                        )
                    }
                    composable<Route.EditEvent> { entry ->
                        val ruta = entry.toRoute<Route.EditEvent>()
                        PantallaFormularioEvento(
                            eventoId = ruta.eventoId,
                            onBack = { navController.popBackStack() },
                            onGuardado = { navController.popBackStack() },
                        )
                    }
                    composable<Route.MainMap> {
                        VistaMainMapa(
                            abrirDetalleEvento = { eventoId ->
                                navController.navigate(Route.InspectEvent(eventoId))
                            }
                        )
                    }

                    // ---------- Usuario ----------
                    composable<Route.UserProfile> { entry ->
                        val ruta = entry.toRoute<Route.UserProfile>()
                        ViewUserRoot(
                            iD = ruta.userID,
                            onOpenMessageList = { navController.navigate(Route.Chat(-1, -1, TipoChat.DIRECTO.asInt())) },
                            onOpenMessage = { navController.navigate(Route.ChatWith(ruta.userID)) }
                        )
                    }

                    // ---------- Chat ----------
                    composable<Route.ChatRoot> {
                        ChatScreenRoot(
                            onNuevoChat = { navController.navigate(Route.NuevoChat) },
                            onInspectEvento = { navController.navigate(Route.InspectEvent(it)) },
                            onInspectUsuario = { navController.navigate(Route.UserProfile(it)); println(it) },
                        )
                    }
                    composable<Route.NuevoChat> {
                        NuevoChatScreen(
                            onElegir = { userId ->
                                // Se quita el selector de la pila: "atrás" desde el chat vuelve a la lista
                                navController.navigate(Route.ChatWith(userId)) {
                                    popUpTo<Route.NuevoChat> { inclusive = true }
                                }
                            },
                            onBack = { navController.popBackStack() },
                        )
                    }
                    composable<Route.Chat> { entry ->
                        val ruta = entry.toRoute<Route.Chat>()
                        ChatView(
                            chatId = ruta.chatId,
                            onBack = { navController.popBackStack() },
                            onInspectEvento = { navController.navigate(Route.InspectEvent(it)) },
                            onInspectUsuario = { navController.navigate(Route.UserProfile(it)) },
                            showBack = true,
                        )
                    }
                    // Pantallas puente: resuelven el id del chat y se sustituyen por Route.Chat,
                    // así "atrás" vuelve a donde estabas (Inicio, perfil...) y no a la pantalla de carga.
                    composable<Route.ChatEvento> { entry ->
                        val ruta = entry.toRoute<Route.ChatEvento>()
                        ChatEventoResolver(
                            eventoId = ruta.eventoId,
                            onResuelto = { chatId ->
                                navController.navigate(Route.Chat(chatId, ruta.eventoId, TipoChat.EVENTO.asInt())) {
                                    popUpTo<Route.ChatEvento> { inclusive = true }
                                }
                            },
                            onBack = { navController.popBackStack() },
                        )
                    }
                    composable<Route.ChatWith> { entry ->
                        val ruta = entry.toRoute<Route.ChatWith>()
                        ChatDirectoResolver(
                            userId = ruta.userID,
                            onResuelto = { chatId ->
                                navController.navigate(Route.Chat(chatId, ruta.userID, TipoChat.DIRECTO.asInt())) {
                                    popUpTo<Route.ChatWith> { inclusive = true }
                                }
                            },
                            onBack = { navController.popBackStack() },
                        )
                    }
                }

            }
        }
    }
}