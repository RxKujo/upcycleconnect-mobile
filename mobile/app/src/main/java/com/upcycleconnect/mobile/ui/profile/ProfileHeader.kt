package com.upcycleconnect.mobile.ui.profile

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.upcycleconnect.mobile.data.remote.dto.UserProfile
import com.upcycleconnect.mobile.ui.common.NetworkImage
import com.upcycleconnect.mobile.ui.theme.Coffee
import com.upcycleconnect.mobile.ui.theme.Cream
import com.upcycleconnect.mobile.ui.theme.Forest

/** En-tête de profil affiché en haut de l'écran principal, avec bouton déconnexion. */
@Composable
fun ProfileHeader(
    profile: UserProfile,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        color = Forest,
        contentColor = Cream,
        modifier = modifier
            .fillMaxWidth()
            .border(width = 3.dp, color = Coffee, shape = RectangleShape),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            NetworkImage(
                path = profile.photoProfilUrl,
                contentDescription = "Photo de profil",
                modifier = Modifier
                    .size(44.dp)
                    .clip(RectangleShape)
                    .border(2.dp, Coffee, RectangleShape),
            )
            Spacer(Modifier.size(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = "Bonjour ${profile.prenom ?: ""}".trim(),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                )
                Text(
                    text = listOfNotNull(
                        profile.ville,
                        profile.niveauScore?.let { "Niveau : $it" },
                    ).joinToString(" • "),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                )
            }
            IconButton(onClick = onLogout) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Logout,
                    contentDescription = "Se déconnecter",
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                )
            }
        }
    }
}
