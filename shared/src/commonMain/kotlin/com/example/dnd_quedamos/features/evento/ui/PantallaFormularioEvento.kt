@file:OptIn(ExperimentalTime::class)

package com.example.dnd_quedamos.features.evento.ui

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.dnd_quedamos.core.ui.componentes.Separator
import com.example.dnd_quedamos.features.evento.domain.model.DataEvento
import com.example.dnd_quedamos.features.evento.domain.model.TipoActividad
import com.example.dnd_quedamos.features.evento.presentation.CamposEvento
import com.example.dnd_quedamos.features.evento.presentation.FormularioEventoViewModel
import com.example.dnd_quedamos.features.mapa.domain.usecase.ManagerMapaUseCase
import com.example.dnd_quedamos.features.mapa.presentation.MapaSeleccionarViewModel
import com.example.dnd_quedamos.features.mapa.ui.VistaSeleccionMapa
import com.example.dnd_quedamos.features.mapa.ui.rememberLocationPermissionState
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.core.parameter.parametersOf
import org.koin.dsl.module
import org.maplibre.compose.camera.CameraPosition
import org.maplibre.compose.camera.rememberCameraState
import org.maplibre.compose.location.rememberDefaultLocationProvider
import org.maplibre.compose.location.rememberLocationState
import org.maplibre.spatialk.geojson.Position
import kotlin.time.ExperimentalTime
import kotlin.math.PI
import kotlin.math.asin
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

/**
 *  Funcion para la logica de colores en los botones
 */
val RADIO_TIERRA_METROS = 6_371_000.0
fun Double.aRadianes() = this * PI / 180.0

fun distanciaMetros(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
    val dLat = (lat2 - lat1).aRadianes()
    val dLon = (lon2 - lon1).aRadianes()
    val a = sin(dLat / 2).pow(2) +
            cos(lat1.aRadianes()) * cos(lat2.aRadianes()) * sin(dLon / 2).pow(2)
    return 2 * RADIO_TIERRA_METROS * asin(sqrt(a))
}

/**
 * Formulario para crear (eventoId = -1) o editar un evento.
 * Al guardar bien llama a [onGuardado] (normalmente, volver atrás).
 */
@Composable
fun PantallaFormularioEvento(
    eventoId: Int,
    onBack: () -> Unit,
    onGuardado: () -> Unit,
    viewModel: FormularioEventoViewModel = koinViewModel { parametersOf(eventoId) },
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var mostrandoMapa by remember { mutableStateOf(false) }
    var ubicacionElegida by remember { mutableStateOf<Position?>(null) }
    var posicionInicialMapa by remember { mutableStateOf<Position?>(null) }

    Box(Modifier.fillMaxSize()){
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            TextButton(onClick = onBack) { Text("←", fontSize = 20.sp) }

            if (!uiState.listo) {
                Box(Modifier.fillMaxWidth()){
                    Card(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(24.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.inverseSurface),
                        elevation = CardDefaults.cardElevation(12.dp)
                    ) {
                        Text(
                            text = "Cargando...",
                            modifier = Modifier.padding(horizontal = 24.dp, vertical = 12.dp),
                            color = MaterialTheme.colorScheme.inverseOnSurface,
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
                }
            } else {
                Formulario(
                    original = uiState.original,
                    error = uiState.error,
                    onGuardar = { campos -> viewModel.guardar(campos, onGuardado) },
                    ubicacionElegida = ubicacionElegida,
                    onElegirUbicacion = { actual ->
                        posicionInicialMapa = actual
                        mostrandoMapa = true
                    },
                )
            }
        }

        // Se muestra/oculta el mapa de seleccionar ubicación
        if (mostrandoMapa) {
            Surface(Modifier.fillMaxSize()) {
                Box(Modifier.fillMaxSize()) {
                    VistaSeleccionMapa(
                        inicial = posicionInicialMapa,
                        onConfirmar = { ubicacionElegida = it; mostrandoMapa = false },
                        onCancelar = { mostrandoMapa = false },
                    )
                }
            }
        }
    }
}

/**
 * Los campos del formulario. Si [original] no es null, empiezan rellenos con sus datos.
 * Tambien se usa en el feed para filtrar (con titulo y textoBoton cambiados).
 */
@Composable
fun Formulario(
    original: DataEvento?,
    error: String?,
    onGuardar: (CamposEvento) -> Unit,
    titulo: String = if (original == null) "Crear evento" else "Editar evento",
    textoBoton: String = "Guardar",
    ubicacionElegida: Position? = null,
    onElegirUbicacion: (Position?) -> Unit = {}
) {
    var nombre by remember { mutableStateOf(original?.nombre ?: "") }
    var descripcion by remember { mutableStateOf(original?.descripcion ?: "") }
    var tipo by remember { mutableStateOf(original?.tipoActividad ?: TipoActividad.ROL) }
    var fecha by remember { mutableStateOf(original?.let { textoFecha(it.fecha) } ?: "") }
    var hora by remember { mutableStateOf(original?.let { textoHora(it.fecha) } ?: "") }
    var direccion by remember { mutableStateOf(original?.ubicacion?.direccion ?: "") }
    var latitud by remember { mutableStateOf(original?.ubicacion?.latitud) }
    var longitud by remember { mutableStateOf(original?.ubicacion?.longitud) }
    var plazas by remember { mutableStateOf(original?.maxParticipantes?.toString() ?: "") }
    var imagenLink by remember { mutableStateOf(original?.imagenLink ?: "") }

    Text(titulo)

    OutlinedTextField(nombre, { nombre = it }, label = { Text("Nombre") }, modifier = Modifier.fillMaxWidth())
    OutlinedTextField(descripcion, { descripcion = it }, label = { Text("Descripción") }, modifier = Modifier.fillMaxWidth())
    OutlinedTextField(imagenLink, { imagenLink = it }, label = { Text("Link de la imagen (opcional)") }, singleLine = true, modifier = Modifier.fillMaxWidth())

    Text("Tipo:")
    Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        TipoActividad.entries.forEach { t ->
            FilterChip(selected = tipo == t, onClick = { tipo = t }, label = { Text(t.name) })
        }
    }

    // Variables necesarias para coger la ubicación del usuario
    val permissionState = rememberLocationPermissionState()
    var mostrarMensajePermisos: Boolean by remember { mutableStateOf(false) }

    val locationState = rememberLocationState(
        provider = rememberDefaultLocationProvider(),
        enabled = permissionState.isGranted && permissionState.isRequired
    )

    // Actualizamos ubicación
    LaunchedEffect(ubicacionElegida) {
        ubicacionElegida?.let { latitud = it.latitude; longitud = it.longitude }
    }

    OutlinedTextField(fecha, { fecha = it }, label = { Text("Fecha (dd/MM/yyyy)") }, modifier = Modifier.fillMaxWidth())
    OutlinedTextField(hora, { hora = it }, label = { Text("Hora (HH:mm)") }, modifier = Modifier.fillMaxWidth())
    OutlinedTextField(direccion, { direccion = it }, label = { Text("Dirección") }, modifier = Modifier.fillMaxWidth())
    OutlinedTextField(plazas, { plazas = it }, label = { Text("Plazas máximas") }, modifier = Modifier.fillMaxWidth())

    if (!permissionState.isGranted && mostrarMensajePermisos) {
        Card(
            modifier = Modifier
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
                    text = "La ubicación está desactivada. Actívala para poder usar tu ubicación.",
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.bodyMedium
                )
                Row(Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 3.dp, vertical = 0.dp),
                    horizontalArrangement = Arrangement.spacedBy(
                        space = 6.dp,
                        alignment = Alignment.CenterHorizontally
                    )
                ){
                    Button(onClick = { mostrarMensajePermisos = false }) {
                        Text("Cancelar")
                    }
                    Button(onClick = { permissionState.requestPermission() }) {
                        Text("Activar")
                    }
                }
            }
        }
    }

    Box(Modifier.fillMaxWidth()){
        val MARGEN_UBICACION_USUARIO_METROS = 25.0
        val userPos = locationState.location?.position?.value
        val lat = latitud
        val lon = longitud

        val hayUbicacion = lat != null && lon != null
        val esUbicacionUsuario = lat != null && lon != null && userPos != null &&
                distanciaMetros(lat, lon, userPos.latitude, userPos.longitude) <=
                MARGEN_UBICACION_USUARIO_METROS

        val dorado = Color(0xFFBD9647)
        val gris = Color(0xFFA39CAC)
        Row (Modifier
            .fillMaxWidth()
        )
        {
            // Botón de ubicación de usuario
            Button(
                modifier = Modifier.padding(6.dp),
                colors = ButtonColors(
                    // Si la ubicación del usuario es igual a la elegida, se muestra gris
                    containerColor = if (esUbicacionUsuario) gris else dorado,
                    contentColor = Color(0xFFFFFFFF),
                    disabledContainerColor = Color(0xFFA39CAC),
                    disabledContentColor = Color(0xFFFFFFFF)),
                onClick = {
                    if (permissionState.isGranted) {
                        latitud = locationState.location?.position?.value?.latitude
                        longitud = locationState.location?.position?.value?.longitude
                    }
                    else{
                        mostrarMensajePermisos = true
                    }
                }
            ){ Text("Usar ubicación actual") }

            // Botón de seleccionar ubicación
            Button(
                modifier = Modifier.padding(6.dp),
                colors = ButtonColors(
                    containerColor = if (hayUbicacion && !esUbicacionUsuario) gris else dorado,
                    contentColor = Color(0xFFFFFFFF),
                    disabledContainerColor = Color(0xFFA39CAC),
                    disabledContentColor = Color(0xFFFFFFFF)),
                onClick =  {
                    val lat = latitud
                    val lon = longitud
                    onElegirUbicacion(
                        if (lat != null && lon != null) Position(longitude = lon, latitude = lat) else null
                    )
                }
            ) { Text("Elegir ubicación") }
        }
    }



    error?.let { error ->
        Box(Modifier
            .fillMaxWidth()
            .padding(horizontal = 0.dp, vertical = 0.dp)
        ){
            Card(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.inverseSurface),
                elevation = CardDefaults.cardElevation(12.dp)
            ) {
                Text(
                    text = error,
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 12.dp),
                    color = MaterialTheme.colorScheme.inverseOnSurface,
                    style = MaterialTheme.typography.bodyLarge
                )
            }
        }
    }

    Button(
        onClick = {
            onGuardar(
                CamposEvento(
                    nombre,
                    descripcion,
                    tipo,
                    fecha,
                    hora,
                    direccion,
                    latitud.toString(),
                    longitud.toString(),
                    plazas,
                    imagenLink,
                )
            )
                  },
        modifier = Modifier.fillMaxWidth(),
    ) { Text(textoBoton) }
}