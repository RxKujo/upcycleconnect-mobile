package com.upcycleconnect.mobile.ui.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldColors
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Surface "néo-brutaliste" : coins carrés, bordure épaisse coffee et ombre dure décalée
 * (4px 4px 0), comme sur le site upcycleconnect. Reproduit la signature visuelle de la marque.
 */
@Composable
fun NeoSurface(
    modifier: Modifier = Modifier,
    background: Color = Cream,
    borderColor: Color = Coffee,
    borderWidth: Dp = 3.dp,
    shadow: Dp = 4.dp,
    onClick: (() -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    val clickMod = if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier
    Box(
        modifier = modifier
            // Ombre dure décalée vers le bas-droite, dessinée derrière le fond.
            .drawBehind {
                drawRect(
                    color = Coffee,
                    topLeft = Offset(shadow.toPx(), shadow.toPx()),
                    size = size,
                )
            }
            .background(background)
            .border(borderWidth, borderColor, RectangleShape)
            .then(clickMod),
    ) {
        content()
    }
}

/** Bouton plein style marque : fond coloré, bordure coffee, ombre dure, libellé mono majuscule. */
@Composable
fun NeoButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    container: Color = Forest,
    contentColor: Color = Cream,
    content: (@Composable () -> Unit)? = null,
) {
    Box(
        modifier = modifier
            .drawBehind {
                if (enabled) {
                    drawRect(
                        color = Coffee,
                        topLeft = Offset(4.dp.toPx(), 4.dp.toPx()),
                        size = size,
                    )
                }
            }
            .background(if (enabled) container else Wheat)
            .border(3.dp, Coffee, RectangleShape)
            .clickable(enabled = enabled, onClick = onClick)
            .padding(vertical = 14.dp, horizontal = 20.dp),
        contentAlignment = androidx.compose.ui.Alignment.Center,
    ) {
        if (content != null) {
            content()
        } else {
            Text(
                text = text.uppercase(),
                color = if (enabled) contentColor else CoffeeSoft,
                fontFamily = DmMono,
                fontWeight = FontWeight.Medium,
            )
        }
    }
}

/** Champ de saisie carré, bordure coffee, fond crème : cohérent avec le style du site. */
@Composable
fun neoTextFieldColors(): TextFieldColors = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = Forest,
    unfocusedBorderColor = Coffee,
    focusedContainerColor = Color.White,
    unfocusedContainerColor = Color.White,
    focusedTextColor = Coffee,
    unfocusedTextColor = Coffee,
    cursorColor = Forest,
    focusedLabelColor = Forest,
    unfocusedLabelColor = CoffeeSoft,
)

/** Petit badge carré bordé (Don / prix / statut). */
@Composable
fun NeoBadge(
    text: String,
    container: Color,
    contentColor: Color,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .background(container)
            .border(2.dp, Coffee, RectangleShape)
            .padding(horizontal = 8.dp, vertical = 3.dp),
    ) {
        Text(
            text = text,
            color = contentColor,
            fontFamily = DmMono,
            fontWeight = FontWeight.Medium,
            style = androidx.compose.material3.MaterialTheme.typography.labelMedium,
        )
    }
}
