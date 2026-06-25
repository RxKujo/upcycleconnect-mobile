package com.upcycleconnect.mobile.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import com.upcycleconnect.mobile.R

// Police principale de marque : Outfit (fichier variable, on mappe les graisses usuelles).
val Outfit = FontFamily(
    Font(R.font.outfit_variable, FontWeight.Normal),
    Font(R.font.outfit_variable, FontWeight.Medium),
    Font(R.font.outfit_variable, FontWeight.SemiBold),
    Font(R.font.outfit_variable, FontWeight.Bold),
)

// Police monospace de marque : DM Mono (labels, badges, boutons).
val DmMono = FontFamily(
    Font(R.font.dmmono_regular, FontWeight.Normal),
    Font(R.font.dmmono_medium, FontWeight.Medium),
)

private val base = Typography()

// Typographie : Outfit partout, monospace réservé aux libellés (labelLarge/Medium/Small).
val AppTypography = Typography(
    displayLarge = base.displayLarge.copy(fontFamily = Outfit),
    displayMedium = base.displayMedium.copy(fontFamily = Outfit, fontWeight = FontWeight.Bold),
    displaySmall = base.displaySmall.copy(fontFamily = Outfit, fontWeight = FontWeight.Bold),
    headlineLarge = base.headlineLarge.copy(fontFamily = Outfit, fontWeight = FontWeight.Bold),
    headlineMedium = base.headlineMedium.copy(fontFamily = Outfit, fontWeight = FontWeight.Bold),
    headlineSmall = base.headlineSmall.copy(fontFamily = Outfit, fontWeight = FontWeight.Bold),
    titleLarge = base.titleLarge.copy(fontFamily = Outfit, fontWeight = FontWeight.SemiBold),
    titleMedium = base.titleMedium.copy(fontFamily = Outfit, fontWeight = FontWeight.SemiBold),
    titleSmall = base.titleSmall.copy(fontFamily = Outfit, fontWeight = FontWeight.SemiBold),
    bodyLarge = base.bodyLarge.copy(fontFamily = Outfit),
    bodyMedium = base.bodyMedium.copy(fontFamily = Outfit),
    bodySmall = base.bodySmall.copy(fontFamily = Outfit),
    labelLarge = base.labelLarge.copy(fontFamily = DmMono, fontWeight = FontWeight.Medium),
    labelMedium = base.labelMedium.copy(fontFamily = DmMono, fontWeight = FontWeight.Medium),
    labelSmall = base.labelSmall.copy(fontFamily = DmMono, fontWeight = FontWeight.Medium),
)

/** Style monospace réutilisable pour les libellés "techniques" (refs conteneur, etc.). */
val MonoLabel: TextStyle = base.labelLarge.copy(fontFamily = DmMono, fontWeight = FontWeight.Medium)
