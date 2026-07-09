package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val PinkGreyLightColorScheme = lightColorScheme(
    primary = PinkPrimary,
    secondary = GreySlate,
    tertiary = PinkAccent,
    background = PinkBackground,
    surface = Color.White,
    onPrimary = Color.White,
    onSecondary = Color.White,
    onTertiary = Color.White,
    onBackground = GreySlate,
    onSurface = GreySlate,
    surfaceVariant = GreyPorcelain,
    onSurfaceVariant = GreyMedium
)

private val PinkGreyDarkColorScheme = darkColorScheme(
    primary = PinkPrimary,
    secondary = PinkSecondary,
    tertiary = PinkAccent,
    background = GreySlate,
    surface = Color(0xFF222225),
    onPrimary = Color.White,
    onSecondary = GreySlate,
    onTertiary = Color.White,
    onBackground = PinkBackground,
    onSurface = PinkBackground,
    surfaceVariant = Color(0xFF2E2E33),
    onSurfaceVariant = GreyLight
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false, // We disable dynamic color to preserve the custom Korean Pink-Grey identity
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) {
        PinkGreyDarkColorScheme
    } else {
        PinkGreyLightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
