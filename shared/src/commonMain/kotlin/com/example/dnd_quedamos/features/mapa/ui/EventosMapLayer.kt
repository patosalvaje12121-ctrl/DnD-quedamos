package com.example.dnd_quedamos.features.mapa.ui

import androidx.compose.runtime.Composable
import com.example.dnd_quedamos.features.evento.domain.model.DataEvento
import com.example.dnd_quedamos.features.mapa.presentation.MapaViewModel
import org.maplibre.compose.camera.CameraState

/** Marcadores de los eventos. Android y escritorio usan LocationPuck; web, círculos GeoJSON. */
@Composable
expect fun EventosMapLayer(
    eventos: List<DataEvento>,
    usuarioActualId: Int?,
    viewModel: MapaViewModel,
    cameraState: CameraState,
    onEventoSelected: (DataEvento) -> Unit
)