package com.upcycleconnect.mobile.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// UpcycleConnect est une identité claire (fond cream). On garde un seul schéma fidèle au site.
private val UpcycleColors = lightColorScheme(
    primary = Forest,
    onPrimary = Cream,
    primaryContainer = Forest,
    onPrimaryContainer = Cream,
    secondary = Teal,
    onSecondary = Cream,
    secondaryContainer = Wheat,
    onSecondaryContainer = Coffee,
    tertiary = Cherry,
    onTertiary = Cream,
    tertiaryContainer = Cherry,
    onTertiaryContainer = Cream,
    background = Cream,
    onBackground = Coffee,
    surface = Cream,
    onSurface = Coffee,
    surfaceVariant = Wheat,
    onSurfaceVariant = CoffeeSoft,
    outline = Coffee,
    outlineVariant = Coffee,
    error = Cherry,
    onError = Cream,
    scrim = Coffee,
)

@Composable
fun UpcycleConnectTheme(
    darkTheme: Boolean = false, // identité claire imposée par la marque
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = UpcycleColors,
        typography = AppTypography,
        content = content,
    )
}
