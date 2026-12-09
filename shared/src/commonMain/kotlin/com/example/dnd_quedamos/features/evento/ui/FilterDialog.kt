package com.example.dnd_quedamos.features.evento.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.dnd_quedamos.core.ui.componentes.DndPanel
import com.example.dnd_quedamos.core.ui.skins.DndSkins
import com.example.dnd_quedamos.core.ui.theme.DndColores
import com.example.dnd_quedamos.core.ui.theme.dndTipografia
import com.example.dnd_quedamos.features.evento.domain.model.TipoActividad
import com.example.dnd_quedamos.features.evento.presentation.EventoUiState
import com.example.dnd_quedamos.features.evento.presentation.EventoViewModel


@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun FilterDialog(
    uiState: EventoUiState,
    viewModel: EventoViewModel,
    onClose: () -> Unit,
) {
    var nombre by remember { mutableStateOf(uiState.nombreFiltro) }
    var tipo by remember { mutableStateOf(uiState.tipoFiltro) }
    var plazas by remember { mutableStateOf(uiState.minimoPlazas.toString()) }
    var fechaMasCercana by remember { mutableStateOf(uiState.fechaMasCercana) }


    Dialog(
        onDismissRequest = onClose,
        properties = DialogProperties(usePlatformDefaultWidth = true, animateTransition = true, dismissOnClickOutside = true)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onClose
                ),
            contentAlignment = Alignment.Center,
        ) {
            DndPanel(
                skin = DndSkins.panel_alt,
                modifier = Modifier
                    .fillMaxSize(0.95f)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                    ) { },
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = "Filtrar eventos",
                        style = MaterialTheme.typography.headlineMedium
                    )

                    OutlinedTextField(
                        value = nombre,
                        onValueChange = { nombre = it },
                        label = { Text("Buscar por nombre") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    Text("Tipo de actividad")
                    Box {
                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            FilterChip(
                                selected = tipo == null,
                                onClick = { tipo = null },
                                label = { Text("Todos") },
                            )

                            TipoActividad.entries.forEach { actividad ->
                                FilterChip(
                                    selected = tipo == actividad,
                                    onClick = { tipo = actividad },
                                    label = { Text(actividad.name.replace("_", " ")) },
                                )
                            }
                        }
                    }


                    OutlinedTextField(
                        value = plazas,
                        onValueChange = { valor ->
                            if (valor.isEmpty() ||
                                (valor.toIntOrNull()?.let { it >= 0 } == true)
                            ) {
                                plazas = valor
                            }
                        },
                        label = { Text("Mínimo de plazas libres") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = fechaMasCercana,
                            onCheckedChange = { fechaMasCercana = it }
                        )

                        Text("Ordenar por fecha más cercana")
                    }

                    Row(
                        modifier = Modifier.padding(12.dp),
                    ) {
                        Button(
                            modifier = Modifier.padding(12.dp),
                            onClick = {
                                viewModel.filtrar(
                                    nombre,
                                    tipo,
                                    plazas.toIntOrNull() ?: 0,
                                    fechaMasCercana
                                )
                                onClose()
                            }
                        ) {
                            Text("Aplicar filtros")
                        }

                        TextButton(
                            modifier = Modifier.padding(12.dp),
                            onClick = {
                                viewModel.quitarFiltro()
                                onClose()
                            }
                        ) {
                            Text("Quitar filtros")
                        }
                    }

                    TextButton(
                        onClick = onClose,
                        modifier = Modifier.align(Alignment.End).padding(14.dp),
                    ) { Text("← Volver") }
                }
            }
        }
    }
}



