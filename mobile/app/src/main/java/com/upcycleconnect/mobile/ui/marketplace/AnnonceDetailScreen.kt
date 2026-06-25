package com.upcycleconnect.mobile.ui.marketplace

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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.upcycleconnect.mobile.data.remote.dto.Annonce
import com.upcycleconnect.mobile.data.remote.dto.Conteneur
import com.upcycleconnect.mobile.data.remote.dto.Objet
import com.upcycleconnect.mobile.ui.common.ErrorState
import com.upcycleconnect.mobile.ui.common.LoadingState
import com.upcycleconnect.mobile.ui.common.NetworkImage
import com.upcycleconnect.mobile.ui.common.UiState
import com.upcycleconnect.mobile.ui.theme.Coffee
import com.upcycleconnect.mobile.ui.theme.Cream
import com.upcycleconnect.mobile.ui.theme.Forest
import com.upcycleconnect.mobile.ui.theme.NeoSurface
import com.upcycleconnect.mobile.ui.theme.Wheat

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AnnonceDetailScreen(
    annonceId: Long,
    onBack: () -> Unit,
    viewModel: AnnonceDetailViewModel = viewModel(),
) {
    LaunchedEffect(annonceId) { viewModel.load(annonceId) }
    val state by viewModel.state.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Détail de l'annonce") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Retour")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Forest,
                    titleContentColor = Cream,
                    navigationIconContentColor = Cream,
                ),
            )
        },
    ) { padding ->
        Box(Modifier.padding(padding)) {
            when (val s = state) {
                is UiState.Loading -> LoadingState()
                is UiState.Error -> ErrorState(message = s.message, onRetry = viewModel::retry)
                is UiState.Success -> DetailContent(s.data)
            }
        }
    }
}

@Composable
private fun DetailContent(annonce: Annonce) {
    Column(
        modifier = Modifier
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
    ) {
        // Galerie horizontale de toutes les photos
        val photos = annonce.toutesLesPhotos
        if (photos.isNotEmpty()) {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(photos) { url ->
                    NeoSurface(borderWidth = 3.dp, shadow = 4.dp) {
                        NetworkImage(
                            path = url,
                            contentDescription = annonce.titre,
                            modifier = Modifier.size(260.dp, 180.dp),
                        )
                    }
                }
            }
        } else {
            NeoSurface(modifier = Modifier.fillMaxWidth()) {
                NetworkImage(
                    path = null,
                    contentDescription = null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp),
                )
            }
        }

        Spacer(Modifier.height(16.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = annonce.titre ?: "Sans titre",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f),
            )
            PrixBadge(annonce)
        }

        if (!annonce.description.isNullOrBlank()) {
            Spacer(Modifier.height(12.dp))
            Text(annonce.description, style = MaterialTheme.typography.bodyMedium)
        }

        // Objets
        if (!annonce.objets.isNullOrEmpty()) {
            Spacer(Modifier.height(20.dp))
            Text("Objets", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(8.dp))
            annonce.objets.forEach { ObjetRow(it) }
        }

        // Vendeur
        annonce.vendeur?.let { v ->
            Spacer(Modifier.height(20.dp))
            NeoSurface(modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "Vendeur : ${v.nomAffiche}",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                        )
                        if (v.certifie) {
                            Spacer(Modifier.size(6.dp))
                            Icon(
                                Icons.Default.Verified,
                                contentDescription = "Certifié",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = listOfNotNull(
                            v.ville,
                            v.niveau?.let { "Niveau : $it" },
                            v.scoreUpcycling?.let { "Score : $it" },
                        ).joinToString(" • "),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        // Point de remise (conteneur) ou adresse de remise
        annonce.conteneur?.let { ConteneurCard(it) }
        if (annonce.conteneur == null && !annonce.adresseRemise.isNullOrBlank()) {
            Spacer(Modifier.height(16.dp))
            NeoSurface(modifier = Modifier.fillMaxWidth()) {
                Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Place, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.size(8.dp))
                    Text("Remise : ${annonce.adresseRemise}", style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun ObjetRow(objet: Objet) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(9.dp)
                .background(Forest),
        )
        Spacer(Modifier.size(10.dp))
        Text(
            text = listOfNotNull(
                objet.categorie,
                objet.materiau,
                objet.etat?.let { "état : $it" },
                objet.poidsKg?.let { "${it} kg" },
            ).joinToString(" • ").ifBlank { "Objet" },
            style = MaterialTheme.typography.bodyMedium,
        )
    }
}

@Composable
private fun ConteneurCard(c: Conteneur) {
    Spacer(Modifier.height(16.dp))
    NeoSurface(modifier = Modifier.fillMaxWidth(), background = Wheat) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Place, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.size(8.dp))
                Text(
                    text = "Point de remise ${c.conteneurRef ?: ""}".trim(),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                )
            }
            Spacer(Modifier.height(6.dp))
            Text(c.adresseComplete.ifBlank { "Adresse non précisée" }, style = MaterialTheme.typography.bodyMedium)
        }
    }
}
