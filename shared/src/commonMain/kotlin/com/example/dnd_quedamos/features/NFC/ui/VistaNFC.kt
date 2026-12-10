package com.example.dnd_quedamos.features.NFC.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.dnd_quedamos.features.NFC.presentation.NfcViewModel
import com.example.dnd_quedamos.features.mapa.presentation.MapaViewModel
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun VistaNFC(
    modifier: Modifier = Modifier,
    idEvento: Int,
    viewModel: NfcViewModel = koinViewModel()
) {
    val nfc = rememberNfcPermissionState()

    Box(Modifier.fillMaxSize()){
        if (!nfc.estanDisponibles || !nfc.isGranted) {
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
        }

        if (viewModel.esManager()){
            // TODO: Emitir tag NFC

        }
        else{
            // TODO: Leer tag NFC
        }
    }
}