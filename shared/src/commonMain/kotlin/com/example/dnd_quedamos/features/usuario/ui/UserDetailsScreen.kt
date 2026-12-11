package com.example.dnd_quedamos.features.usuario.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.paddingFromBaseline
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ShapeDefaults
import androidx.compose.material3.Shapes
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.example.dnd_quedamos.features.insignia.domain.model.Insignia
import com.example.dnd_quedamos.features.insignia.ui.BannerInsignias
import com.example.dnd_quedamos.features.insignia.ui.InsigniasDialog
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.modifier.modifierLocalProvider
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.TextUnitType
import androidx.compose.ui.unit.dp
import com.example.dnd_quedamos.core.ui.componentes.DndPanel
import com.example.dnd_quedamos.core.ui.skins.DndSkins
import com.example.dnd_quedamos.features.usuario.presentation.ViewUserUiState
import com.example.dnd_quedamos.core.ui.componentes.AccionBoton
import com.example.dnd_quedamos.core.ui.componentes.DndBoton
import com.example.dnd_quedamos.core.ui.componentes.SeparatorOr
import com.example.dnd_quedamos.core.ui.theme.DndColores
import com.example.dnd_quedamos.resources.Res
import com.example.dnd_quedamos.resources.app_logo
import org.jetbrains.compose.resources.painterResource
import org.maplibre.compose.expressions.value.TextUnitValue

/** Solo pinta el estado que recibe. Sin sesión muestra las opciones de acceso. */
@Composable
fun UserDetailsScreen(
    viewModel: ViewUserUiState,
    onRegistrarse: (() -> Unit)? = null,
    onIniciarSesion: (() -> Unit)? = null,
    onEditarUsuario: (() -> Unit)? = null,
    onCerrarSesion: (() -> Unit)? = null,
    onOpenMessageList: (() -> Unit)? = null,
    onMensage: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
    onOpenHistorial: (() -> Unit)? = null,
) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center,
    ) {
        when {
            viewModel.loading -> CircularProgressIndicator()

            viewModel.sinSesion -> AccesoUsuario(
                onRegistrarse = onRegistrarse,
                onIniciarSesion = onIniciarSesion,
            )

            viewModel.error != null -> Text(text = viewModel.error)

            viewModel.dataUsuario != null -> CartaUsuario(
                nombre = viewModel.dataUsuario.nombre,
                descripcion = viewModel.dataUsuario.descBio,
                imagenId = viewModel.dataUsuario.imageID,
                esPerfilPropio = viewModel.esPerfilPropio,
                esAdminPerfil = viewModel.esAdminDelPerfil(),
                insignias = viewModel.insignias,
                onEditarUsuario = onEditarUsuario,
                onCerrarSesion = onCerrarSesion,
                onOpenHistorial = onOpenHistorial,
                onMensage = { if(viewModel.esPerfilPropio) onOpenMessageList?.invoke() else onMensage?.invoke() }
            )

            else -> Text("No hay información del usuario")
        }
    }
}

/** Si el perfil mostrado es el propio, el flag viene de la sesión; si no, del perfil ajeno. */
private fun ViewUserUiState.esAdminDelPerfil(): Boolean =
    (if (esPerfilPropio) esAdmin else esAdminPerfil) == true

@Composable
private fun AccesoUsuario(
    onRegistrarse: (() -> Unit)?,
    onIniciarSesion: (() -> Unit)?,
) {
    val bienvenida: @Composable (Modifier) -> Unit = { modifier ->
        Column(
            modifier = modifier,
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Image(
                painter = painterResource(Res.drawable.app_logo),
                contentDescription = null, // the title already names the app
                modifier = Modifier.height(120.dp),
                contentScale = ContentScale.Fit,
            )
            Text(
                text = "Bienvenido a DnD Quedamos",
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
            )
            Text(
                text = "Powered by SalDK S.A.",
                style = MaterialTheme.typography.bodyMedium,
            )
        }
    }

    val acciones: @Composable (Modifier) -> Unit = { modifier ->
        Column(
            modifier = modifier,
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            AccionBoton(
                texto = "Iniciar sesión",
                onClick = onIniciarSesion,
                modifier = Modifier.fillMaxWidth(0.8f),
                skin = DndSkins.Botones.secundario,
            )
            SeparatorOr()
            AccionBoton(
                texto = "Registrarse",
                onClick = onRegistrarse,
                modifier = Modifier.fillMaxWidth(0.8f),
                skin = DndSkins.Botones.secundario,
            )
        }
    }


    DndPanel(
        modifier = Modifier.fillMaxSize(0.9f),
        verticalArrangement = Arrangement.spacedBy(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {

        bienvenida(Modifier.fillMaxWidth().weight(1f))
        acciones(Modifier.fillMaxWidth().weight(0.45f))

    }

}

@Composable
private fun CartaUsuario(
    nombre: String,
    descripcion: String,
    imagenId: Int,
    esPerfilPropio: Boolean,
    esAdminPerfil: Boolean,
    insignias: List<Insignia>,
    onEditarUsuario: (() -> Unit)?,
    onCerrarSesion: (() -> Unit)?,
    onMensage: (() -> Unit)?,
    onOpenHistorial: (() -> Unit)?,
) {
    var verInsignias by remember { mutableStateOf(false) }
    if (verInsignias) {
        InsigniasDialog(insignias = insignias, onCerrar = { verInsignias = false })
    }

    // identidad y detalles se guardan como bloques para colocarlos en fila o en columna según el ancho
    val identidad: @Composable (Modifier) -> Unit = { modifier ->
        Row(
            modifier = modifier,
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AvatarUsuario(imagenId = imagenId)

            Column(
                modifier = Modifier
                    .weight(1f, fill = false) // long names wrap
                    .padding(16.dp)
            ) {
                Text(
                    text = nombre,
                    style = MaterialTheme.typography.headlineLarge,
                    fontWeight = FontWeight.Bold,
                )
                if (esAdminPerfil) {
                    Text(
                        text = "Administrador",
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            }
        }
    }

    val detalles: @Composable (Modifier) -> Unit = { modifier ->
        Column(
            modifier = modifier,
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            if (descripcion.isNotBlank()) {
                Text(
                    text = descripcion,
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            DndBoton(
                onClick = onMensage,
                skin = DndSkins.Botones.texto,
            ) {
                Text(text = "Mensaje \uD83D\uDCAC")
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp)
    ) {
        if (esPerfilPropio) {
            AccionBoton(
                texto = "Editar usuario",
                onClick = onEditarUsuario,
                modifier = Modifier.align(Alignment.Start),
                skin = DndSkins.Botones.texto,
            )
        }

        // Measured outside DndPanel, so it still works if the panel uses intrinsic sizes
        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            val enFila = maxWidth >= 600.dp

            DndPanel(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth(),
            ) {
                if (enFila) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        identidad(Modifier.weight(1f))
                        detalles(Modifier.weight(1f))
                    }
                } else {
                    identidad(Modifier.fillMaxWidth())
                    detalles(Modifier.fillMaxWidth())
                }
            }
        }

        BannerInsignias(
            insignias = insignias,
            onClick = { verInsignias = true },
            modifier = Modifier.padding(vertical = 8.dp),
        )


        if (esPerfilPropio) {

            DndBoton(
                onClick = onOpenHistorial,
                modifier = Modifier.height(IntrinsicSize.Min),
                skin = DndSkins.Botones.principal_fino,
            ) {
                Text("Historial de eventos")
            }

            Spacer(modifier = Modifier.height(8.dp))

            DndBoton(
                onClick = onCerrarSesion,
                modifier = Modifier.height(IntrinsicSize.Min),
                skin = DndSkins.Botones.principal_fino,
            ) {
                Text("Cerrar sesión")
            }
        }
    }
}
