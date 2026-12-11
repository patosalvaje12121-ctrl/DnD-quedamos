package com.example.dnd_quedamos.features.insignia.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.dnd_quedamos.core.ui.componentes.DndPanel
import com.example.dnd_quedamos.core.ui.skins.DndSkins
import com.example.dnd_quedamos.features.insignia.domain.model.Insignia
import com.example.dnd_quedamos.resources.Res
import com.example.dnd_quedamos.resources.*
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource

// TODO: imágenes provisionales (las de perfil) hasta tener el arte de cada insignia
val imagenesInsignia: Map<Insignia, DrawableResource> = mapOf(
    Insignia.PRIMERA_PARTIDA to Res.drawable.icono_insignia_5,
    Insignia.AVENTURERO to Res.drawable.icono_insignia_2,
    Insignia.VETERANO to Res.drawable.icono_insignia_4,
    Insignia.MASTER to Res.drawable.icono_insignia_1,
    Insignia.GRAN_MASTER to Res.drawable.icono_insignia_6,
    Insignia.EXPLORADOR to Res.drawable.icono_insignia_7,
)

@Composable
fun ImagenInsignia(
    insignia: Insignia,
    modifier: Modifier = Modifier,
    size: Dp = 80.dp,
) {
    val recurso = imagenesInsignia[insignia] ?: return
    Image(
        painter = painterResource(recurso),
        contentDescription = insignia.nombre,
        contentScale = ContentScale.Fit,
        modifier = modifier.size(size).clip(CircleShape),
    )
}

/** Banner del perfil: al pulsarlo abre la carta con las insignias conseguidas. */
@Composable
fun BannerInsignias(
    insignias: List<Insignia>,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    // IntrinsicSize.Min: sin él, el fondo (Modifier.paint) estira el panel a todo el alto disponible
    DndPanel(skin = DndSkins.filaPanel, modifier = modifier.fillMaxWidth().height(IntrinsicSize.Min), onClick = onClick) {
        Column (modifier = Modifier.padding(6.dp), horizontalAlignment =  Alignment.CenterHorizontally) {
            Text(
                text = "Insignias (${insignias.size}/${Insignia.entries.size})",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
            Row(
                modifier = Modifier.padding(6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                insignias.forEach { ImagenInsignia(it, size = 45.dp) }
            }
        }
    }
}

@Composable
fun InsigniasDialog(
    insignias: List<Insignia>,
    onCerrar: () -> Unit,
) {
    Dialog(onDismissRequest = onCerrar) {
        Card {
            if (insignias.isEmpty()) {
                Text("Todavía no hay insignias conseguidas", modifier = Modifier.padding(16.dp))
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(insignias) { insignia ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            ImagenInsignia(insignia)
                            Column {
                                Text(
                                    text = insignia.nombre,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                )
                                Text(text = insignia.descripcion, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                }
            }
        }
    }
}
