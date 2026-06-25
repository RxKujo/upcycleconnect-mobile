package com.upcycleconnect.mobile.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.foundation.border
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.upcycleconnect.mobile.ui.theme.Coffee
import com.upcycleconnect.mobile.ui.theme.Cream
import com.upcycleconnect.mobile.ui.theme.Forest
import com.upcycleconnect.mobile.data.remote.dto.UserProfile
import com.upcycleconnect.mobile.ui.map.ConteneursMapScreen
import com.upcycleconnect.mobile.ui.marketplace.AnnonceListScreen
import com.upcycleconnect.mobile.ui.profile.ProfileHeader
import com.upcycleconnect.mobile.ui.score.ScoreScreen

private data class Tab(val title: String, val icon: ImageVector)

private val TABS = listOf(
    Tab("Annonces", Icons.Default.Storefront),
    Tab("Carte", Icons.Default.Map),
    Tab("Mon Score", Icons.Default.EmojiEvents),
)

/**
 * Écran principal après connexion : en-tête profil + bottom navigation à 3 onglets
 * (une feature par onglet). [onOpenDetail] navigue vers le détail d'une annonce (route racine).
 */
@Composable
fun HomeScreen(
    profile: UserProfile,
    onOpenDetail: (Long) -> Unit,
    onLogout: () -> Unit,
) {
    var selectedTab by remember { mutableIntStateOf(0) }

    Scaffold(
        topBar = {
            ProfileHeader(profile = profile, onLogout = onLogout)
        },
        bottomBar = {
            NavigationBar(
                containerColor = Cream,
                modifier = Modifier.border(width = 3.dp, color = Coffee, shape = RectangleShape),
            ) {
                TABS.forEachIndexed { index, tab ->
                    NavigationBarItem(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        icon = { Icon(tab.icon, contentDescription = tab.title) },
                        label = { Text(tab.title) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Cream,
                            selectedTextColor = Forest,
                            indicatorColor = Forest,
                            unselectedIconColor = Coffee,
                            unselectedTextColor = Coffee,
                        ),
                    )
                }
            }
        },
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
        ) {
            when (selectedTab) {
                0 -> AnnonceListScreen(onOpenDetail = onOpenDetail)
                1 -> ConteneursMapScreen()
                2 -> ScoreScreen(onUnauthorized = onLogout)
            }
        }
    }
}
