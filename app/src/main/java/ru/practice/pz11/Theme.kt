package ru.practice.pz11

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight

@OptIn(ExperimentalTextApi::class)
private val Manrope = FontFamily(
    Font(R.font.manrope, FontWeight.Normal, variationSettings = FontVariation.Settings(FontVariation.weight(400))),
    Font(R.font.manrope, FontWeight.Medium, variationSettings = FontVariation.Settings(FontVariation.weight(500))),
    Font(R.font.manrope, FontWeight.Bold, variationSettings = FontVariation.Settings(FontVariation.weight(700))),
)

private val TaskTypography = Typography().let {
    it.copy(
        headlineMedium = it.headlineMedium.copy(fontFamily = Manrope, fontWeight = FontWeight.Bold),
        titleLarge = it.titleLarge.copy(fontFamily = Manrope, fontWeight = FontWeight.Bold),
        titleMedium = it.titleMedium.copy(fontFamily = Manrope),
        bodyLarge = it.bodyLarge.copy(fontFamily = Manrope),
        bodyMedium = it.bodyMedium.copy(fontFamily = Manrope),
        bodySmall = it.bodySmall.copy(fontFamily = Manrope),
        labelLarge = it.labelLarge.copy(fontFamily = Manrope),
        labelMedium = it.labelMedium.copy(fontFamily = Manrope),
    )
}

@Composable
internal fun TaskTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (isSystemInDarkTheme()) DarkTaskColors else LightTaskColors,
        typography = TaskTypography,
        content = content,
    )
}
