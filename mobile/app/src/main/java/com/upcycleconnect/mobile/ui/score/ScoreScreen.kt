package com.upcycleconnect.mobile.ui.score

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.upcycleconnect.mobile.data.remote.dto.Palier
import com.upcycleconnect.mobile.data.remote.dto.ScoreDashboard
import com.upcycleconnect.mobile.ui.common.ErrorState
import com.upcycleconnect.mobile.ui.common.LoadingState
import com.upcycleconnect.mobile.ui.common.UiState
import com.upcycleconnect.mobile.ui.common.parseHexColor

@Composable
fun ScoreScreen(
    onUnauthorized: () -> Unit,
    viewModel: ScoreViewModel = viewModel(),
) {
    val state by viewModel.state.collectAsState()
    val unauthorized by viewModel.unauthorized.collectAsState()

    LaunchedEffect(unauthorized) {
        if (unauthorized) onUnauthorized()
    }

    when (val s = state) {
        is UiState.Loading -> LoadingState()
        is UiState.Error -> ErrorState(message = s.message, onRetry = viewModel::load)
        is UiState.Success -> ScoreContent(s.data)
    }
}

@Composable
private fun ScoreContent(d: ScoreDashboard) {
    val accent = parseHexColor(d.niveauActuel?.couleur, MaterialTheme.colorScheme.primary)

    Column(
        modifier = Modifier
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
    ) {
        // En-tête : score + niveau
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = accent.copy(alpha = 0.15f)),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text("Mon Upcycling Score", style = MaterialTheme.typography.labelLarge)
                Spacer(Modifier.height(8.dp))
                Text(
                    text = d.score.toString(),
                    style = MaterialTheme.typography.displayMedium,
                    fontWeight = FontWeight.Bold,
                    color = accent,
                )
                d.niveauActuel?.nom?.let {
                    Spacer(Modifier.height(4.dp))
                    Text(it, style = MaterialTheme.typography.titleMedium, color = accent, fontWeight = FontWeight.SemiBold)
                }
                if (d.estCertifie) {
                    Spacer(Modifier.height(6.dp))
                    Text("Certifié ✅", style = MaterialTheme.typography.labelLarge)
                }
            }
        }

        // Progression vers le prochain palier
        Spacer(Modifier.height(16.dp))
        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp)) {
                val pct = d.progressionPct.coerceIn(0, 100)
                LinearProgressIndicator(
                    progress = { pct / 100f },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(RoundedCornerShape(6.dp)),
                    color = accent,
                )
                Spacer(Modifier.height(8.dp))
                if (d.prochainPalier != null) {
                    Text(
                        text = "Plus que ${d.pointsManquants} points pour le niveau ${d.prochainPalier.nom}",
                        style = MaterialTheme.typography.bodyMedium,
                    )
                } else {
                    Text("Niveau maximum atteint 🎉", style = MaterialTheme.typography.bodyMedium)
                }
            }
        }

        // Statistiques
        Spacer(Modifier.height(16.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            StatCard(
                modifier = Modifier.weight(1f),
                value = "${formatKg(d.dechetsEvitesKg)} kg",
                label = "Déchets évités",
            )
            StatCard(
                modifier = Modifier.weight(1f),
                value = d.nbTransactions.toString(),
                label = "Transactions",
            )
        }

        // Timeline des paliers
        if (!d.paliers.isNullOrEmpty()) {
            Spacer(Modifier.height(20.dp))
            Text("Tous les paliers", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(8.dp))
            val courantId = d.niveauActuel?.idPalier
            d.paliers.sortedBy { it.ordre }.forEach { palier ->
                PalierRow(palier = palier, estCourant = palier.idPalier == courantId)
            }
        }
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun StatCard(modifier: Modifier = Modifier, value: String, label: String) {
    Card(modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(value, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(4.dp))
            Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun PalierRow(palier: Palier, estCourant: Boolean) {
    val pastille = parseHexColor(palier.couleur, MaterialTheme.colorScheme.primary)
    val bg by animateColorAsState(
        targetValue = if (estCourant) pastille.copy(alpha = 0.15f) else Color.Transparent,
        label = "palierBg",
    )
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(bg)
            .padding(vertical = 10.dp, horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(16.dp)
                .clip(RoundedCornerShape(50))
                .background(pastille),
        )
        Spacer(Modifier.size(12.dp))
        Column(Modifier.weight(1f)) {
            Text(
                text = palier.nom ?: "Palier",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = if (estCourant) FontWeight.Bold else FontWeight.Normal,
            )
            Text(
                text = "À partir de ${palier.seuilMin} points",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        if (estCourant) {
            Text("Actuel", style = MaterialTheme.typography.labelMedium, color = pastille, fontWeight = FontWeight.Bold)
        }
    }
}

private fun formatKg(v: Double): String =
    if (v % 1.0 == 0.0) v.toInt().toString() else String.format("%.1f", v)
