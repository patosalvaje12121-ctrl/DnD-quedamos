package com.example.dnd_quedamos.features.navegacion.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfoV2
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteDefaults
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffold
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffoldDefaults
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteType
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.compose.currentBackStackEntryAsState
import com.example.dnd_quedamos.core.ui.skins.DndSkins
import com.example.dnd_quedamos.features.navegacion.domain.model.destinosDesktop
import com.example.dnd_quedamos.features.navegacion.domain.model.destinosPhone
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.painterResource
import kotlin.time.Duration.Companion.milliseconds

/** Navegación adaptativa: barra inferior en móvil y rail lateral en pantallas anchas. */
@Composable
fun AppNavigationSuite(
    navController: NavController,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val destinoActual = navController.currentBackStackEntryAsState().value?.destination
    val colores = MaterialTheme.colorScheme

    val base = NavigationSuiteScaffoldDefaults.calculateFromAdaptiveInfo(currentWindowAdaptiveInfoV2())
    val esVertical = base != NavigationSuiteType.NavigationBar &&
            base != NavigationSuiteType.ShortNavigationBarCompact &&
            base != NavigationSuiteType.ShortNavigationBarMedium &&
            base != NavigationSuiteType.None

    var abierto by rememberSaveable { mutableStateOf(false) }

    val layoutType = when {
        !esVertical -> base
        abierto -> NavigationSuiteType.WideNavigationRailExpanded
        else -> NavigationSuiteType.WideNavigationRailCollapsed
    }


    val navColors = NavigationSuiteDefaults.itemColors(
        navigationBarItemColors = NavigationBarItemDefaults.colors(indicatorColor = colores.primaryContainer),
        navigationRailItemColors = NavigationRailItemDefaults.colors(indicatorColor = colores.primaryContainer),
        navigationDrawerItemColors = NavigationDrawerItemDefaults.colors(selectedContainerColor = colores.primaryContainer)
    )

    val hoverSource = remember { MutableInteractionSource() }
    val hovered by hoverSource.collectIsHoveredAsState()

    // El rail se abre al pasar el ratón. La pausa evita parpadeos si sale solo un instante
    LaunchedEffect(hovered) {
        if (hovered) {
            abierto = true
        } else {
            delay(150.milliseconds)
            abierto = false
        }
    }

    NavigationSuiteScaffold(
        modifier = modifier,
        layoutType = layoutType,
        navigationSuiteItems = {
            // Mostrar cada elemento ( caso distinto para horizontal )
            if(esVertical)
            {
                item(
                    selected = abierto,
                    onClick = { abierto = !abierto },
                    icon = {
                        Image(
                            painter = if(abierto) painterResource(DndSkins.Textures.navbarClose) else painterResource(DndSkins.Textures.navbarOpen),
                            contentDescription = if(abierto) "Cerrar" else "Cerrar",
                            modifier = Modifier.size(32.dp),
                        )
                    },
                    // Por alguna razon si es el label es null se elimina el padding al estar en horizontal
                    // Esta es la forma que he encontrado para que se alinee con el resto de iconos
                    label = { if(abierto) Text(" ") else null },
                    alwaysShowLabel = abierto,
                    colors = navColors,
                )
            }

            val destinos = if(esVertical) destinosDesktop else destinosPhone;
            destinos.forEach { destino ->
                val label: (@Composable () -> Unit)? =
                    if (esVertical && abierto) { { Text(destino.descripcion) } } else null

                item(
                    selected = destinoActual?.hierarchy?.any { it.hasRoute(destino.tipoRuta) } == true,
                    onClick = { navController.irA(destino) },
                    icon = {
                        Image(
                            painter = painterResource(destino.icono),
                            contentDescription = destino.descripcion,
                            modifier = Modifier.size(if (esVertical) 64.dp else 48.dp),
                        )
                    },
                    label = label,
                    alwaysShowLabel = true,
                    colors = navColors,
                )
            }
        },
        navigationSuiteColors = NavigationSuiteDefaults.colors(
            navigationBarContainerColor = colores.surfaceContainer,
            navigationRailContainerColor = colores.surfaceContainer,
            navigationDrawerContainerColor = colores.surfaceContainer,
        ),
        content = content,
    )
}
