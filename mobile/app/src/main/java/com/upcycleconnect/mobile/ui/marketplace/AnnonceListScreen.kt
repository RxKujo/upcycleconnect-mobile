package com.upcycleconnect.mobile.ui.marketplace

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.upcycleconnect.mobile.data.remote.dto.Annonce
import com.upcycleconnect.mobile.ui.common.EmptyState
import com.upcycleconnect.mobile.ui.common.ErrorState
import com.upcycleconnect.mobile.ui.common.LoadingState
import com.upcycleconnect.mobile.ui.common.NetworkImage
import com.upcycleconnect.mobile.ui.common.UiState

@Composable
fun AnnonceListScreen(
    onOpenDetail: (Long) -> Unit,
    viewModel: AnnonceListViewModel = viewModel(),
) {
    val state by viewModel.state.collectAsState()

    when (val s = state) {
        is UiState.Loading -> LoadingState()
        is UiState.Error -> ErrorState(message = s.message, onRetry = viewModel::load)
        is UiState.Success -> {
            if (s.data.isEmpty()) {
                EmptyState(message = "Aucune annonce pour le moment.")
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(s.data, key = { it.idAnnonce }) { annonce ->
                        AnnonceCard(annonce = annonce, onClick = { onOpenDetail(annonce.idAnnonce) })
                    }
                }
            }
        }
    }
}

@Composable
private fun AnnonceCard(annonce: Annonce, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
    ) {
        Column {
            NetworkImage(
                path = annonce.premiereUrlPhoto,
                contentDescription = annonce.titre,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f),
            )
            Column(Modifier.padding(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = annonce.titre ?: "Sans titre",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    Spacer(Modifier.height(8.dp))
                    PrixBadge(annonce)
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    text = listOfNotNull(
                        annonce.ville,
                        annonce.vendeur?.let { "par ${it.nomAffiche}" },
                        annonce.vendeur?.niveau,
                    ).joinToString(" • "),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
fun PrixBadge(annonce: Annonce) {
    val (label, container, content) = if (annonce.estDon) {
        Triple("Don", MaterialTheme.colorScheme.tertiaryContainer, MaterialTheme.colorScheme.onTertiaryContainer)
    } else {
        Triple(
            "${formatPrix(annonce.prix)} €",
            MaterialTheme.colorScheme.primaryContainer,
            MaterialTheme.colorScheme.onPrimaryContainer,
        )
    }
    Surface(
        color = container,
        contentColor = content,
        shape = RoundedCornerShape(8.dp),
        modifier = Modifier.clip(RoundedCornerShape(8.dp)),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
        )
    }
}

fun formatPrix(prix: Double?): String {
    if (prix == null) return "0"
    return if (prix % 1.0 == 0.0) prix.toInt().toString() else String.format("%.2f", prix)
}
