package com.upcycleconnect.mobile.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary = Green40,
    onPrimary = Color.White,
    primaryContainer = Green80,
    onPrimaryContainer = Green20,
    secondary = Teal40,
    onSecondary = Color.White,
    tertiary = Amber40,
    background = LightBackground,
    onBackground = Color(0xFF1A1C19),
    surface = LightSurface,
    onSurface = Color(0xFF1A1C19),
)

private val DarkColors = darkColorScheme(
    primary = Green60,
    onPrimary = Green20,
    primaryContainer = Green20,
    onPrimaryContainer = Green80,
    secondary = Color(0xFF4DB6AC),
    onSecondary = Color(0xFF003731),
    tertiary = Amber40,
    background = DarkBackground,
    onBackground = Color(0xFFE2E3DE),
    surface = DarkSurface,
    onSurface = Color(0xFFE2E3DE),
)

@Composable
fun UpcycleConnectTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colors = if (darkTheme) DarkColors else LightColors
    MaterialTheme(
        colorScheme = colors,
        typography = AppTypography,
        content = content,
    )
}
