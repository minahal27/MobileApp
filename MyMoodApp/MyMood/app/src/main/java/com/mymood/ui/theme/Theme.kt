package com.mymood.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val PrimaryPastel = Color(0xFFD6E5BD)

private val LightColors = lightColorScheme(
    primary = PrimaryPastel,
    onPrimary = Color.Black, // Ensure button text is always black
    primaryContainer = Color(0xFFE9F2DA),
    secondary = Color(0xFFB8D0E6),
    secondaryContainer = Color(0xFFDCECF7),
    tertiary = Color(0xFFF2C6D0),
    background = Color(0xFFF9FAF7),
    surface = Color(0xFFFFFFFF),
    surfaceVariant = Color(0xFFEFEFEA),
)

private val DarkColors = darkColorScheme(
    primary = PrimaryPastel,
    onPrimary = Color.Black, // Ensure button text is always black
    primaryContainer = Color(0xFF3D4A2F),
    secondary = Color(0xFF8FB3D4),
    tertiary = Color(0xFFE6A7B6),
    background = Color(0xFF10120E),
    surface = Color(0xFF14120E),
    surfaceVariant = Color(0xFF252822),
)

@Composable
fun MyMoodTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        content = content
    )
}
