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
        onPrimary = Color(0xFFF9DAFF),
        primaryContainer = Color(0xFF5A1F68),
        onPrimaryContainer = Color(0xFFF3D9F7),
        inversePrimary = Color(0xFF7A2D89),

        // Crema pergamino
        secondary = Color(0xFFF2DDA4),
        onSecondary = Color(0xFF2A0F45),
        secondaryContainer = Color(0xFF462073),
        onSecondaryContainer = Color(0xFFFBE9C2),

        // Oro
        tertiary = Color(0xFFE6B447),
        onTertiary = Color(0xFF2A0F45),
        tertiaryContainer = Color(0xFF6E4A10),
        onTertiaryContainer = Color(0xFFFCE7B0),

        background = Color(0xFF1A0926),
        onBackground = Color(0xFFF6E7C4),

        surface = Color(0xFF220D31),
        onSurface = Color(0xFFF8EBCB),
        surfaceVariant = Color(0xFF3F2456),
        onSurfaceVariant = Color(0xFFD8CAE6),
        surfaceTint = Color(0xFFC77DD3),

        inverseSurface = Color(0xFFFBF0CF),
        inverseOnSurface = Color(0xFF2A0F45),

        // Rojo cuernos
        error = Color(0xFFE5604F),
        onError = Color(0xFF4A0A08),
        errorContainer = Color(0xFF8E1F1A),
        onErrorContainer = Color(0xFFFFDAD4),

        outline = Color(0xFF9A85AD),
        outlineVariant = Color(0xFF4A3563),
        scrim = Color(0xFF000000),

        surfaceDim = Color(0xFF170822),
        surfaceBright = Color(0xFF3A1F52),
        surfaceContainerLowest = Color(0xFF11051A),
        surfaceContainerLow = Color(0xFF1F0C2D),
        surfaceContainer = Color(0xFF271038),
        surfaceContainerHigh = Color(0xFF301744),
        surfaceContainerHighest = Color(0xFF391E50),

        primaryFixed = Color(0xFFF0D6F5),
        primaryFixedDim = Color(0xFFD9A9E3),
        onPrimaryFixed = Color(0xFF2E0838),
        onPrimaryFixedVariant = Color(0xFF5A1F68),

        secondaryFixed = Color(0xFFFBF0CF),
        secondaryFixedDim = Color(0xFFF2DDA4),
        onSecondaryFixed = Color(0xFF2A0F45),
        onSecondaryFixedVariant = Color(0xFF462073),

        tertiaryFixed = Color(0xFFFCE7B0),
        tertiaryFixedDim = Color(0xFFE6B447),
        onTertiaryFixed = Color(0xFF2E1A00),
        onTertiaryFixedVariant = Color(0xFF6E4A10),
    )
