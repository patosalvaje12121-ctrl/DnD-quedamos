package com.example.dnd_quedamos.core.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.ui.graphics.Color

/**
 * Paleta de la app (tema oscuro sacado del logo: dragón morado, pergamino crema y granate).
 * Dentro de las pantallas se lee SIEMPRE con MaterialTheme.colorScheme, nunca con esta val:
 * así, si algún día hay tema claro o variantes, ninguna pantalla cambia.
 */
val DndColores: ColorScheme =
    ColorScheme(
        // Morado dragón
        primary = Color(0xFFA04FB0),
        onPrimary = Color(0xFFFFF4DA),
        primaryContainer = Color(0xFF5A1F68),
        onPrimaryContainer = Color(0xFFF3D9F7),
        inversePrimary = Color(0xFF7A2D89),

        // Crema pergamino
        secondary = Color(0xFFF2DDA4),
        onSecondary = Color(0xFF3E0F24),
        secondaryContainer = Color(0xFF6B1D35),
        onSecondaryContainer = Color(0xFFFBE9C2),

        // Oro
        tertiary = Color(0xFFE6B447),
        onTertiary = Color(0xFF3E0F24),
        tertiaryContainer = Color(0xFF6E4A10),
        onTertiaryContainer = Color(0xFFFCE7B0),

        background = Color(0xFF24091A),
        onBackground = Color(0xFFF6E7C4),

        surface = Color(0xFF2E0D20),
        onSurface = Color(0xFFF8EBCB),
        surfaceVariant = Color(0xFF4F2240),
        onSurfaceVariant = Color(0xFFE2C8DA),
        surfaceTint = Color(0xFFC77DD3),

        inverseSurface = Color(0xFFFBF0CF),
        inverseOnSurface = Color(0xFF3E0F24),

        // Rojo cuernos
        error = Color(0xFFE5604F),
        onError = Color(0xFF4A0A08),
        errorContainer = Color(0xFF8E1F1A),
        onErrorContainer = Color(0xFFFFDAD4),

        outline = Color(0xFFA782A0),
        outlineVariant = Color(0xFF5C3352),
        scrim = Color(0xFF000000),

        surfaceDim = Color(0xFF200816),
        surfaceBright = Color(0xFF4A1E3C),
        surfaceContainerLowest = Color(0xFF180511),
        surfaceContainerLow = Color(0xFF2A0C1E),
        surfaceContainer = Color(0xFF341027),
        surfaceContainerHigh = Color(0xFF3F1631),
        surfaceContainerHighest = Color(0xFF4A1D3B),

        primaryFixed = Color(0xFFF0D6F5),
        primaryFixedDim = Color(0xFFD9A9E3),
        onPrimaryFixed = Color(0xFF2E0838),
        onPrimaryFixedVariant = Color(0xFF5A1F68),

        secondaryFixed = Color(0xFFFBF0CF),
        secondaryFixedDim = Color(0xFFF2DDA4),
        onSecondaryFixed = Color(0xFF3E0F24),
        onSecondaryFixedVariant = Color(0xFF6B1D35),

        tertiaryFixed = Color(0xFFFCE7B0),
        tertiaryFixedDim = Color(0xFFE6B447),
        onTertiaryFixed = Color(0xFF2E1A00),
        onTertiaryFixedVariant = Color(0xFF6E4A10),
    )
