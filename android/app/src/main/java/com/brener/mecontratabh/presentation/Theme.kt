package com.brener.mecontratabh.presentation

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary = Color(0xFF0B6E4F),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFCDEBDD),
    onPrimaryContainer = Color(0xFF063D2C),
    secondary = Color(0xFF38618C),
    background = Color(0xFFF7FAF8),
    surface = Color.White
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF7BD8B2),
    onPrimary = Color(0xFF063D2C),
    primaryContainer = Color(0xFF0B4A36),
    onPrimaryContainer = Color(0xFFCDEBDD),
    secondary = Color(0xFFA8C7E8),
    background = Color(0xFF101613),
    surface = Color(0xFF1A201D)
)

@Composable
fun MeContrataBHTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (isSystemInDarkTheme()) DarkColors else LightColors,
        content = content
    )
}
