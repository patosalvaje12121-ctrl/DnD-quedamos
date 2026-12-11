package com.example.dnd_quedamos.features.evento.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalFlexBoxApi
import androidx.compose.foundation.layout.ExperimentalGridApi
import androidx.compose.foundation.layout.FlexBox
import androidx.compose.foundation.layout.FlexDirection
import androidx.compose.foundation.layout.FlexWrap
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Grid
import androidx.compose.foundation.layout.GridFlow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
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
import com.example.dnd_quedamos.core.ui.componentes.Separator
import com.example.dnd_quedamos.core.ui.skins.DndSkins
import com.example.dnd_quedamos.core.ui.theme.DndColores
import com.example.dnd_quedamos.core.ui.theme.dndTipografia
import com.example.dnd_quedamos.features.evento.domain.model.TipoActividad
import com.example.dnd_quedamos.features.evento.presentation.EventoUiState
import com.example.dnd_quedamos.features.evento.presentation.EventoViewModel


/** Diálogo de filtros de Inicio. */
@OptIn(ExperimentalComposeUiApi::class, ExperimentalGridApi::class, ExperimentalFlexBoxApi::class)
@Composable
fun FilterDialog(
    uiState: EventoUiState,
    viewModel: EventoViewModel,
    onClose: () -> Unit,
) {
    // Copia local: los cambios no se aplican hasta pulsar "Aplicar filtros"
    var nombre by remember { mutableStateOf(uiState.nombreFiltro) }
    var tipo by remember { mutableStateOf(uiState.tipoFiltro) }
    var plazas by remember { mutableStateOf(uiState.minimoPlazas.toString()) }
    var fechaMasCercana by remember { mutableStateOf(uiState.fechaMasCercana) }


    Dialog(
        onDismissRequest = onClose,
        properties = DialogProperties(usePlatformDefaultWidth = true, dismissOnClickOutside = true)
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
                skin = DndSkins.panel,
                modifier = Modifier
                    .fillMaxSize(0.95f)
                    // Consume el clic: pulsar dentro del panel no cierra el diálogo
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

                    DndPanel( skin = DndSkins.filaPanel) {

                        Column (modifier = Modifier.padding(6.dp)) {
                            Text("Buscar por Título")
                            OutlinedTextField(
                                value = nombre,
                                onValueChange = { nombre = it },
                                label = {Text("Título")},
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true
                            )
                        }

                    }

                    DndPanel( skin = DndSkins.filaPanel ) {
                        Column (Modifier.padding(6.dp)) {
                            Text("Tipo de actividad")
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
                    }

                    DndPanel( skin = DndSkins.filaPanel ) {
                        Column (Modifier.padding(6.dp)){
                            Text("Mínimo de plazas libres", )
                            OutlinedTextField(
                                value = plazas,
                                onValueChange = { valor ->
                                    if (valor.isEmpty() ||
                                        (valor.toIntOrNull()?.let { it >= 0 } == true)
                                    ) {
                                        plazas = valor
                                    }
                                },
                                label = { Text("Plazas") },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true
                            )
                        }
                    }

                    DndPanel( skin = DndSkins.filaPanel ) {

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(4.dp, 6.dp, 12.dp, 6.dp)
                        ) {
                            Checkbox(
                                checked = fechaMasCercana,
                                onCheckedChange = { fechaMasCercana = it }
                            )

                            Text("Ordenar por fecha más cercana")
                        }
                    }


                    FlexBox(modifier = Modifier.padding(12.dp),
                        config = {
                            direction(FlexDirection.Row)
                            wrap(FlexWrap.Wrap)
                        },) {
                        TextButton (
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

                        TextButton (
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



