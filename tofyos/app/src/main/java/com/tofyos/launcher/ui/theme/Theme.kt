package com.tofyos.launcher.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColors: ColorScheme = darkColorScheme(
    primary = Color(0xFF9FB2FF),
    secondary = Color(0xFF9AA0A6),
    background = Color(0xFF0B0B0C),
    surface = Color(0xFF0F1012),
    onPrimary = Color(0xFF0B0B0C),
    onSecondary = Color(0xFFEDEEF0),
    onBackground = Color(0xFFEDEEF0),
    onSurface = Color(0xFFEDEEF0)
)

@Composable
fun TofyTheme(content: @Composable () -> Unit) {
    val colors = DarkColors
    MaterialTheme(
        colorScheme = colors,
        typography = Typography,
        shapes = Shapes,
        content = content
    )
}