package ru.practice.pz11

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

internal val LightTaskColors = lightColorScheme(
    primary = Color(0xFF25584A),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFDAEDE2),
    onPrimaryContainer = Color(0xFF12392E),
    background = Color(0xFFF8F7EF),
    onBackground = Color(0xFF172620),
    surface = Color(0xFFFCFBF4),
    onSurface = Color(0xFF172620),
    surfaceVariant = Color(0xFFE9EDE3),
    onSurfaceVariant = Color(0xFF45574C),
    outline = Color(0xFF697D70),
    error = Color(0xFF942B33),
)

internal val DarkTaskColors = darkColorScheme(
    primary = Color(0xFFA8DAC6),
    onPrimary = Color(0xFF0D382C),
    primaryContainer = Color(0xFF204439),
    onPrimaryContainer = Color(0xFFD8EEE4),
    background = Color(0xFF151D19),
    onBackground = Color(0xFFE3F0E7),
    surface = Color(0xFF202C26),
    onSurface = Color(0xFFE3F0E7),
    surfaceVariant = Color(0xFF2C3B32),
    onSurfaceVariant = Color(0xFFB7CBBE),
    outline = Color(0xFF879D8F),
    error = Color(0xFFFFB3B7),
)
