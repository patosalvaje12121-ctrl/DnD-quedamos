package com.example.dnd_quedamos.features.mapa.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.visible
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardColors
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.example.dnd_quedamos.core.ui.componentes.DndPanel
import com.example.dnd_quedamos.core.ui.componentes.SkinPanel
import com.example.dnd_quedamos.core.ui.fondo.Fondo
import com.example.dnd_quedamos.features.evento.data.remote.dto.EventoDto
import com.example.dnd_quedamos.features.mapa.presentation.MapaSeleccionarViewModel
import com.example.dnd_quedamos.features.mapa.presentation.MapaViewModel
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.io.files.SystemFileSystem
import org.koin.compose.viewmodel.koinViewModel
import org.maplibre.compose.camera.CameraPosition
import org.maplibre.compose.camera.CameraState
import org.maplibre.compose.camera.rememberCameraState
import org.maplibre.compose.location.rememberDefaultLocationProvider
import org.maplibre.compose.location.LocationTrackingEffect
import org.maplibre.compose.location.*
import org.maplibre.compose.map.MaplibreMap
import org.maplibre.compose.style.BaseStyle
import org.maplibre.compose.util.ClickResult
import org.maplibre.spatialk.geojson.Position
import org.maplibre.spatialk.units.Length
import org.maplibre.spatialk.units.extensions.meters
import kotlin.let
import kotlin.time.Clock
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.TimeSource

/** Mapa para elegir la ubicación de un evento manteniendo pulsado un punto. */
@Composable
fun VistaSeleccionMapa(
    inicial: Position?,
    onConfirmar: (Position) -> Unit,
    onCancelar: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: MapaSeleccionarViewModel = koinViewModel()
) {
    // Estado de la pantalla desde el ViewModel
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    // Justo después de collectAsStateWithLifecycle:
    LaunchedEffect(inicial) { viewModel.iniciar(inicial) }

    // Primero revisamos permisos de ubicación
    val permissionState = rememberLocationPermissionState()

    val locationState = rememberLocationState(
        provider = rememberDefaultLocationProvider(),
        enabled = permissionState.isGranted && permissionState.isRequired
    )

    val cameraState = rememberCameraState(
        firstPosition = if (inicial != null) CameraPosition(target = inicial, zoom = 14.0)
        else CameraPosition()
    )
    val coroutineScope = rememberCoroutineScope()

    var tieneCentradoInicial by rememberSaveable { mutableStateOf(false) }
    val userPosition = locationState.location?.position?.value

    LaunchedEffect(userPosition) {
        if (inicial == null && userPosition != null && !tieneCentradoInicial) {
            // Se ejecuta para centrar la camara en el usuario al abrir el mapa la unica vez y dejar la camara
            // libre el resto de tiempo
            cameraState.position = cameraState.position.copy(
                zoom = 12.0,
                target = userPosition
            )
            tieneCentradoInicial = true
        }
    }

    Box(modifier = modifier.fillMaxSize()) {

        // Se utiliza para establecer interfaz grafica del mapa
        MaplibreMap(
            modifier = Modifier.fillMaxSize(),
            baseStyle = BaseStyle.Uri("https://tiles.openfreemap.org/styles/liberty"),
            cameraState = cameraState,
            zoomRange = 1.0f..22.0f,
            onMapLongClick = { posicion, _ ->
                viewModel.seleccionarUbicacion(posicion)
                ClickResult.Consume
            }
        ) {
            if (permissionState.isGranted) {
                // Punto azul del usuario
                LocationPuck(
                    idPrefix = "user-location",
                    cameraState = cameraState,
                    location = locationState.location
                )
            }
            uiState.ubicacionSeleccionada?.let { MarcadorUbicacionSeleccionada(it) }
        }

        // Centrar vista en el usuario
        if (permissionState.isGranted) {
            FloatingActionButton(
                onClick = {
                    userPosition?.let { pos ->
                        coroutineScope.launch {
                            cameraState.animateTo(
                                CameraPosition(
                                    target = pos,
                                    zoom = 12.0
                                ),
                                duration = 500.milliseconds
                            )
                        }
                    }
                },
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(bottom = 24.dp, end = 16.dp),
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.primary
            ) {
                Text("\uD83D\uDD35", fontSize = 22.sp)
            }
        }

        if (!permissionState.isGranted) {
            Card(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(16.dp)
                    .fillMaxWidth(),
                elevation = CardDefaults.cardElevation(8.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "La ubicación está desactivada. Actívala para centrar el mapa en tu posición y ver eventos cercanos.",
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Button(onClick = { permissionState.requestPermission() }) {
                        Text("Activar ubicación")
                    }
                }
            }
        }

        // Guardado de ubicación
        Card(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(16.dp)
                .fillMaxWidth(),
            elevation = CardDefaults.cardElevation(8.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    if (uiState.ubicacionSeleccionada == null)
                        "Mantén pulsado en el mapa para elegir un punto"
                    else
                        "Punto elegido. Pulsa en otro sitio para cambiarlo."
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TextButton(onClick = onCancelar) { Text("Cancelar") }
                    Button(
                        enabled = uiState.ubicacionSeleccionada != null,
                        onClick = { uiState.ubicacionSeleccionada?.let(onConfirmar) }
                    ) { Text("Confirmar ubicación") }
                }
            }
        }
    }
}