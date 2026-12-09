package com.example.dnd_quedamos.core.ui.skins

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.vector.DefaultTintBlendMode
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import com.example.dnd_quedamos.core.ui.componentes.SkinBoton
import com.example.dnd_quedamos.core.ui.componentes.SkinPanel
import com.example.dnd_quedamos.core.ui.fondo.Borde
import com.example.dnd_quedamos.core.ui.fondo.Corte
import com.example.dnd_quedamos.core.ui.fondo.Fondo
import com.example.dnd_quedamos.core.ui.fondo.Fondo.Companion.lightTint
import com.example.dnd_quedamos.core.ui.fondo.conTinte
import com.example.dnd_quedamos.core.ui.theme.DndColores
import com.example.dnd_quedamos.resources.Res
import com.example.dnd_quedamos.resources.fondo_mosaico
import com.example.dnd_quedamos.resources.icono_nav_crear_evento
import com.example.dnd_quedamos.resources.icono_nav_inicio
import com.example.dnd_quedamos.resources.icono_nav_mapa
import com.example.dnd_quedamos.resources.icono_nav_mensajes
import com.example.dnd_quedamos.resources.icono_nav_perfil
import com.example.dnd_quedamos.resources.menu_close
import com.example.dnd_quedamos.resources.menu_open
import com.example.dnd_quedamos.resources.panel_fila
import com.example.dnd_quedamos.resources.panel_fila_inside
import com.example.dnd_quedamos.resources.panel_mapa
import com.example.dnd_quedamos.resources.panel_marco
import org.jetbrains.compose.resources.DrawableResource

/**
 * ÚNICO sitio que conoce las imágenes de composeResources/drawable.
 * Las pantallas piden "el panel de fila de chat", no "MSPanel.png": si cambia el arte,
 * solo se toca este archivo.
 *
 * Nombres de los PNG por tipo: fondo_*, panel_*, boton_*, icono_*.
 *
 * PNG de varios tamaños: los cortes van en fracciones (Corte.px mide sobre la imagen
 * original), así que puedes:
 *  - cambiar un PNG por otro más pequeño con el mismo dibujo sin tocar nada aquí, o
 *  - añadir variantes por densidad con el MISMO nombre en drawable-mdpi, -hdpi, -xhdpi,
 *    -xxhdpi, -xxxhdpi. Compose elige la variante según la pantalla; la carpeta
 *    drawable/ (sin sufijo) se usa cuando no hay una variante que encaje.
 *    Todas las variantes de una imagen deben tener la misma proporción.
 */
object DndSkins {

    // ---------- Paneles 9-slice (se estiran sin deformar el borde) ----------

    /** Marco de pergamino con borde marrón; para tarjetas y diálogos. Borde de ~11 dp. */
    val panelMarco = Fondo.NineSlice(
        Textures.marco,
        Corte.px(izq = 90, arriba = 115, der = 90, abajo = 115, ancho = 2048, alto = 2048),
        anchoDiseno = 250.dp,
    )

    // Se adaptan al contenedor
    val panelFilaChat = Fondo.NineSlice(
        res = Textures.panelOuter,
        corte = Corte.px(izq = 60, arriba = 90, der = 60, abajo = 100, ancho = 2048, alto = 412),
        anchoDiseno = 512.dp,
    )

    val panelINFilaChat = Fondo.NineSlice(
        res = Textures.panelInner,
        corte = Corte.px(izq = 40, arriba = 30, der = 40, abajo = 60, ancho = 300, alto = 450),
        anchoDiseno = 300.dp,
    )

    // Son estáticos
    val panelMapa = Fondo.Imagen(Res.drawable.panel_mapa, ContentScale.Crop)

    // Se repite en vertical
    val fondoMosaico: DrawableResource = Res.drawable.fondo_mosaico

    // Presets
    val panel = SkinPanel(
        fondo = panelMarco,
        colorContenido = DndColores.onSecondary,
        padding = PaddingValues(8.dp),
    )

    val panel_secondary = SkinPanel(
        fondo = panelMarco.conTinte(ColorFilter.tint(DndColores.primary)),
        colorContenido = DndColores.onPrimary,
        padding = PaddingValues(8.dp),
    )

    val panel_alt = SkinPanel(
        fondo = panelMarco.conTinte(lightTint(DndColores.primaryFixedDim, 0.6f)),
        colorContenido = DndColores.onSecondary,
        padding = PaddingValues(8.dp),
    )

    val filaPanel = SkinPanel(
        fondo = panelFilaChat.conTinte(ColorFilter.tint(DndColores.inversePrimary)),
        colorContenido = DndColores.onPrimary,
    )

    val filaInPanel = SkinPanel(
        fondo = panelINFilaChat.conTinte(ColorFilter.tint(DndColores.secondaryContainer)),
        colorContenido = DndColores.onSecondaryContainer,
    )

    object Botones {
        private val forma = RoundedCornerShape(3.dp)

        /** Acción principal de la pantalla (Guardar, Apuntarme, Iniciar sesión…). */
        val principal = SkinBoton(
            normal = Fondo.Solido(DndColores.primary, borde = Borde.Linea(DndColores.inversePrimary)),
            pulsado = Fondo.Solido(DndColores.inversePrimary, borde = Borde.Linea(DndColores.primaryContainer)),
            colorContenido = DndColores.onPrimary,
        )

        /** Acción secundaria: el mismo marco de pergamino, con el borde más fino. */
        val principal_fino: SkinBoton = panelMarco.copy(anchoDiseno = 110.dp).let { marcoFino ->
            SkinBoton(
                normal = marcoFino,
                pulsado = marcoFino.conTinte(Fondo.OSCURECER),
                colorContenido = DndColores.onSecondary,
                padding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
            )
        }

        /** Acción terciaria: destacar. */
        val secundario: SkinBoton = SkinBoton(
            normal = Fondo.Gradient(DndColores.primary, DndColores.inversePrimary, forma = forma, borde = Borde.Doble(DndColores.secondary)),
            pulsado = Fondo.Solido(DndColores.primaryContainer, forma = forma, borde = Borde.Doble(DndColores.secondary)),
            colorContenido = DndColores.onPrimary,
        )

        val terciario = SkinBoton(
            normal = Fondo.Solido(DndColores.primaryFixed, borde = Borde.Linea(DndColores.primary)),
            pulsado = Fondo.Solido(DndColores.primaryFixedDim, borde = Borde.Linea(DndColores.inversePrimary)),
            colorContenido = DndColores.onPrimaryFixed,
        )


        /** Acción discreta (Cancelar, Volver, Editar en una lista…): solo texto. */
        val texto = SkinBoton(
            normal = Fondo.Solido(Color.Transparent, forma),
            pulsado = Fondo.Solido(DndColores.primary.copy(alpha = 0.12f), forma),
            colorContenido = DndColores.inversePrimary,
            padding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
        )
    }

    // ---------- Iconos ----------

    object Iconos {
        val navCrearEvento: DrawableResource = Res.drawable.icono_nav_crear_evento
        val navMensajes: DrawableResource = Res.drawable.icono_nav_mensajes
        val navInicio: DrawableResource = Res.drawable.icono_nav_inicio
        val navMapa: DrawableResource = Res.drawable.icono_nav_mapa
        val navPerfil: DrawableResource = Res.drawable.icono_nav_perfil
    }

    object Textures {
        val navbarOpen: DrawableResource = Res.drawable.menu_open;
        val navbarClose: DrawableResource = Res.drawable.menu_close;
        val marco: DrawableResource = Res.drawable.panel_marco;
        val panelOuter: DrawableResource = Res.drawable.panel_fila;
        val panelInner: DrawableResource = Res.drawable.panel_fila_inside;
    }
}
