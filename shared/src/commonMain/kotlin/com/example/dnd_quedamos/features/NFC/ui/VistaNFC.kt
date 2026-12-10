package com.example.dnd_quedamos.features.NFC.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.dnd_quedamos.features.NFC.presentation.NfcViewModel
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

@Composable
fun VistaNFC(
    modifier: Modifier = Modifier,
    idEvento: Int,
    viewModel: NfcViewModel = koinViewModel(parameters = { parametersOf(idEvento) })
) {
    val nfc = rememberNfcPermissionState()
    val scanner = rememberNfcScannerState()
    val uiState by viewModel.uiState.collectAsState()
    val tagPendiente by NfcIntentHolder.tagPendiente.collectAsState()

    val nfcListo = nfc.estanDisponibles && nfc.isGranted
    val esManager = viewModel.esManager()

    // 1. Cargar el evento real pasado por parámetro
    LaunchedEffect(idEvento) {
        viewModel.cargarEvento(idEvento)
    }

    // 2. Si la app se abrió al acercar un tag desde fuera, validarlo al instante
    LaunchedEffect(tagPendiente) {
        val contenido = tagPendiente ?: return@LaunchedEffect
        val partes = contenido.split(":", limit = 2)
        val eventoLeido = partes.getOrNull(0)?.toIntOrNull()
        val tokenLeido = partes.getOrNull(1)
        if (eventoLeido != null && !tokenLeido.isNullOrBlank()) {
            viewModel.validarToken(eventoLeido, tokenLeido)
        }
        NfcIntentHolder.tagPendiente.value = null
    }

    // 3. Si es jugador y el NFC está encendido, activar escucha una sola vez
    LaunchedEffect(nfcListo, esManager, uiState.eventoSeleccionado) {
        if (nfcListo && !esManager && uiState.eventoSeleccionado != null) {
            scanner.iniciarLectura()
        }
    }

    // 4. Cuando el jugador lee un tag físico o móvil emitiendo
    LaunchedEffect(scanner.ultimoTagLeido) {
        val contenido = scanner.ultimoTagLeido ?: return@LaunchedEffect
        val partes = contenido.split(":", limit = 2)
        val eventoLeido = partes.getOrNull(0)?.toIntOrNull()
        val tokenLeido = partes.getOrNull(1)

        if (eventoLeido != null && !tokenLeido.isNullOrBlank()) {
            if (eventoLeido != idEvento) {
                viewModel.mostrarMensajeTemporal(
                    "Este tag NFC no pertenece al evento ${viewModel.nombreEvento()}.",
                    esError = true
                )
            } else if (!viewModel.participa()) {
                viewModel.mostrarMensajeTemporal(
                    "No participas en el evento ${viewModel.nombreEvento()}.",
                    esError = true
                )
            } else {
                viewModel.validarToken(eventoLeido, tokenLeido)
            }
        }
        scanner.limpiarEstado()
    }

    // 5. Cuando el máster termina de grabar el tag físico
    LaunchedEffect(scanner.tagEscritoConExito) {
        if (scanner.tagEscritoConExito) {
            viewModel.mostrarMensajeTemporal(
                "✅ ¡Tag NFC grabado correctamente para el evento ${viewModel.nombreEvento()}!"
            )
            viewModel.limpiarTokenGenerado()
            scanner.limpiarEstado()
        }
    }

    Box(modifier.fillMaxSize()) {
        if (!nfcListo) {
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
                    if (!nfc.estanDisponibles) {
                        Text(
                            text = "Este dispositivo no tiene soporte NFC.",
                            textAlign = TextAlign.Center,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    } else if (!nfc.isGranted) {
                        Text(
                            text = "El NFC está desactivado.",
                            textAlign = TextAlign.Center,
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Button(onClick = { nfc.requestPermission() }) {
                            Text("Activar NFC")
                        }
                    }
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(24.dp)
                    .fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = uiState.eventoSeleccionado?.nombre ?: "Evento #$idEvento",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )

                if (esManager) {
                    // MODO MÁSTER
                    Button(
                        onClick = { viewModel.generarToken(idEvento) },
                        enabled = !uiState.cargando
                    ) {
                        Text("1. Generar token NFC")
                    }

                    val token = uiState.tokenGenerado
                    if (token != null) {
                        val payload = "$idEvento:$token"

                        Button(onClick = { scanner.iniciarEscritura(payload) }) {
                            Text(
                                if (scanner.escuchando) "Acerca el tag físico ahora..."
                                else "2A. Grabar en tag NFC físico"
                            )
                        }

                        Button(onClick = { scanner.iniciarEmision(payload) }) {
                            Text(
                                if (scanner.emitiendo) "Emitiendo desde este móvil..."
                                else "2B. Emitir desde este móvil (sin tag)"
                            )
                        }

                        if (scanner.escuchando || scanner.emitiendo) {
                            OutlinedButton(onClick = { scanner.detener() }) {
                                Text("Detener")
                            }
                        }
                    }
                } else {
                    // MODO JUGADOR
                    Text(
                        text = if (scanner.escuchando)
                            "Acerca la parte trasera de tu móvil al tag NFC o al móvil del máster."
                        else
                            "Lectura completada.",
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.bodyLarge
                    )

                    if (!scanner.escuchando && !uiState.cargando) {
                        OutlinedButton(onClick = {
                            scanner.limpiarEstado()
                            scanner.iniciarLectura()
                        }) {
                            Text("Volver a escanear")
                        }
                    }
                }

                Spacer(Modifier.height(8.dp))

                // --- ZONA ÚNICA DE FEEDBACK TEMPORAL ---
                if (uiState.cargando) {
                    CircularProgressIndicator()
                }

                uiState.mensajeFeedback?.let { msg ->
                    Text(
                        text = if (uiState.esErrorFeedback) "$msg" else msg,
                        color = if (uiState.esErrorFeedback)
                            MaterialTheme.colorScheme.error
                        else
                            MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                }

                scanner.errorHardware?.let { hwErr ->
                    Text(
                        text = "$hwErr",
                        color = MaterialTheme.colorScheme.error,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}