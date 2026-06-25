package com.upcycleconnect.mobile.ui.map

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Place
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.viewmodel.compose.viewModel
import com.upcycleconnect.mobile.data.remote.dto.Conteneur
import com.upcycleconnect.mobile.ui.common.ErrorState
import com.upcycleconnect.mobile.ui.common.LoadingState
import com.upcycleconnect.mobile.ui.theme.Coffee
import com.upcycleconnect.mobile.ui.theme.Cream
import com.upcycleconnect.mobile.ui.theme.Forest
import com.upcycleconnect.mobile.ui.theme.NeoSurface
import com.upcycleconnect.mobile.ui.theme.Wheat
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker

@Composable
fun ConteneursMapScreen(
    viewModel: ConteneursViewModel = viewModel(),
) {
    val state by viewModel.state.collectAsState()

    when (val s = state) {
        is com.upcycleconnect.mobile.ui.common.UiState.Loading -> LoadingState()
        is com.upcycleconnect.mobile.ui.common.UiState.Error ->
            ErrorState(message = s.message, onRetry = viewModel::load)
        is com.upcycleconnect.mobile.ui.common.UiState.Success -> {
            val conteneurs = s.data
            val avecCoord = conteneurs.filter { it.aDesCoordonnees }
            var selection by remember { mutableStateOf<Conteneur?>(null) }

            Column(Modifier.fillMaxSize()) {
                // --- Carte osmdroid (poids 1, prend la majeure partie de l'écran) ---
                OsmMap(
                    conteneurs = avecCoord,
                    onMarkerClick = { selection = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                )

                // --- Détail du conteneur sélectionné (bottom sheet simplifié) ---
                selection?.let { SelectionCard(it) }

                // --- Liste de secours / complément ---
                Surface(color = Forest, contentColor = Cream, modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "POINTS DE COLLECTE (${conteneurs.size})",
                        style = MaterialTheme.typography.labelLarge,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                    )
                }
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(conteneurs, key = { it.idConteneur }) { c ->
                        ConteneurRow(c, onClick = { selection = c })
                    }
                }
                Spacer(Modifier.height(8.dp))
            }
        }
    }
}

@Composable
private fun OsmMap(
    conteneurs: List<Conteneur>,
    onMarkerClick: (Conteneur) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val mapView = remember {
        MapView(context).apply {
            setTileSource(TileSourceFactory.MAPNIK)
            setMultiTouchControls(true)
            controller.setZoom(6.0)
            // Centre par défaut : France métropolitaine.
            controller.setCenter(GeoPoint(46.6, 2.5))
        }
    }

    // Gère le cycle de vie d'osmdroid.
    DisposableEffect(Unit) {
        mapView.onResume()
        onDispose { mapView.onPause() }
    }

    AndroidView(
        factory = { mapView },
        modifier = modifier,
        update = { map ->
            map.overlays.clear()
            val points = mutableListOf<GeoPoint>()
            conteneurs.forEach { c ->
                val lat = c.latitude ?: return@forEach
                val lon = c.longitude ?: return@forEach
                val point = GeoPoint(lat, lon)
                points += point
                val marker = Marker(map).apply {
                    position = point
                    setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                    title = c.conteneurRef ?: "Conteneur"
                    snippet = c.adresseComplete
                    setOnMarkerClickListener { m, _ ->
                        onMarkerClick(c)
                        m.showInfoWindow()
                        true
                    }
                }
                map.overlays.add(marker)
            }
            // Recentre sur le barycentre des conteneurs s'il y en a.
            if (points.isNotEmpty()) {
                val avgLat = points.map { it.latitude }.average()
                val avgLon = points.map { it.longitude }.average()
                map.controller.setCenter(GeoPoint(avgLat, avgLon))
            }
            map.invalidate()
        },
    )
}

@Composable
private fun SelectionCard(c: Conteneur) {
    NeoSurface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        background = Wheat,
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Place, contentDescription = null, tint = Forest)
                Spacer(Modifier.size(8.dp))
                Text(
                    text = c.conteneurRef ?: "Conteneur",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                )
            }
            Spacer(Modifier.height(6.dp))
            Text(c.adresseComplete.ifBlank { "Adresse non précisée" }, style = MaterialTheme.typography.bodyMedium)
            c.capacite?.let {
                Spacer(Modifier.height(4.dp))
                Text("Capacité : $it", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun ConteneurRow(c: Conteneur, onClick: () -> Unit) {
    NeoSurface(
        modifier = Modifier.fillMaxWidth(),
        shadow = 3.dp,
        onClick = onClick,
    ) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(
                Icons.Default.Place,
                contentDescription = null,
                tint = if (c.aDesCoordonnees) Forest else MaterialTheme.colorScheme.outline,
            )
            Spacer(Modifier.size(10.dp))
            Column {
                Text(c.conteneurRef ?: "Conteneur", style = MaterialTheme.typography.titleSmall)
                Text(
                    c.adresseComplete.ifBlank { "Adresse non précisée" },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}
