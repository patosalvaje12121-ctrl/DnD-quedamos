package com.example.dnd_quedamos.features.mapa.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import org.maplibre.compose.expressions.dsl.const
import org.maplibre.compose.layers.CircleLayer
import org.maplibre.compose.sources.GeoJsonData
import org.maplibre.compose.sources.rememberGeoJsonSource
import org.maplibre.spatialk.geojson.Point
import org.maplibre.spatialk.geojson.Position

@Composable
fun MarcadorUbicacionSeleccionada(posicion: Position) {
    val source = rememberGeoJsonSource(
        data = GeoJsonData.Features(Point(posicion))
    )
    CircleLayer(
        id = "layer-ubicacion-seleccionada",
        source = source,
        color = const(Color(0xFFFF9800)),
        radius = const(10.dp),
        strokeColor = const(Color.White),
        strokeWidth = const(2.dp)
    )
}