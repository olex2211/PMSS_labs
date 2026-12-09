package com.example.lab1.presentation.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary = Color(0xFF166B55), onPrimary = Color.White,
    primaryContainer = Color(0xFFC8F2DD), onPrimaryContainer = Color(0xFF072F24),
    secondary = Color(0xFF41617A), onSecondary = Color.White,
    secondaryContainer = Color(0xFFD4E6F7), onSecondaryContainer = Color(0xFF102D43),
    tertiary = Color(0xFF876000), tertiaryContainer = Color(0xFFFFE7A3),
    onTertiaryContainer = Color(0xFF322400),
    background = Color(0xFFF2F5F1), onBackground = Color(0xFF18221D),
    surface = Color(0xFFFFFFFF), onSurface = Color(0xFF18221D),
    surfaceVariant = Color(0xFFE3EAE2), onSurfaceVariant = Color(0xFF46564B),
    outline = Color(0xFF738379), outlineVariant = Color(0xFFCFD9D0),
    error = Color(0xFFB3261E), errorContainer = Color(0xFFFCE5E0),
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF8EDCB4), onPrimary = Color(0xFF003824),
    primaryContainer = Color(0xFF164E39), onPrimaryContainer = Color(0xFFB8F6D2),
    secondary = Color(0xFFA9CCE8), onSecondary = Color(0xFF0D334D),
    secondaryContainer = Color(0xFF2C4A61), onSecondaryContainer = Color(0xFFD4E9FA),
    tertiary = Color(0xFFF0CA6E), tertiaryContainer = Color(0xFF5A4406),
    onTertiaryContainer = Color(0xFFFFE5A0),
    background = Color(0xFF101915), onBackground = Color(0xFFE0EAE1),
    surface = Color(0xFF19251E), onSurface = Color(0xFFE0EAE1),
    surfaceVariant = Color(0xFF2D3B32), onSurfaceVariant = Color(0xFFB4C7B9),
    outline = Color(0xFF82998A), outlineVariant = Color(0xFF3C5043),
    error = Color(0xFFFFB4AB), errorContainer = Color(0xFF69352E),
)

@Composable
fun Lab1Theme(darkTheme: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = if (darkTheme) DarkColors else LightColors, typography = AppTypography, content = content)
}
