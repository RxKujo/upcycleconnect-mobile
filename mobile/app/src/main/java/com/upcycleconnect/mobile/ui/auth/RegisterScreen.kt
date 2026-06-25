package com.upcycleconnect.mobile.ui.auth

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.upcycleconnect.mobile.ui.theme.Cream
import com.upcycleconnect.mobile.ui.theme.Forest
import com.upcycleconnect.mobile.ui.theme.NeoButton
import com.upcycleconnect.mobile.ui.theme.neoTextFieldColors

@Composable
fun RegisterScreen(
    onRegistered: () -> Unit,
    onBackToLogin: () -> Unit,
    viewModel: RegisterViewModel = viewModel(),
) {
    LaunchedEffect(viewModel.success) {
        if (viewModel.success) onRegistered()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
    ) {
        Spacer(Modifier.height(16.dp))
        Text(
            text = "Créer un compte",
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.primary,
        )
        Spacer(Modifier.height(20.dp))

        OutlinedTextField(
            value = viewModel.prenom,
            onValueChange = viewModel::onPrenom,
            label = { Text("Prénom *") },
            singleLine = true,
            shape = RectangleShape,
            colors = neoTextFieldColors(),
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(10.dp))
        OutlinedTextField(
            value = viewModel.nom,
            onValueChange = viewModel::onNom,
            label = { Text("Nom *") },
            singleLine = true,
            shape = RectangleShape,
            colors = neoTextFieldColors(),
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(10.dp))
        OutlinedTextField(
            value = viewModel.email,
            onValueChange = viewModel::onEmail,
            label = { Text("E-mail *") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next),
            shape = RectangleShape,
            colors = neoTextFieldColors(),
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(10.dp))
        OutlinedTextField(
            value = viewModel.motDePasse,
            onValueChange = viewModel::onMotDePasse,
            label = { Text("Mot de passe (8 caractères min.) *") },
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Next),
            shape = RectangleShape,
            colors = neoTextFieldColors(),
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(10.dp))
        OutlinedTextField(
            value = viewModel.ville,
            onValueChange = viewModel::onVille,
            label = { Text("Ville") },
            singleLine = true,
            shape = RectangleShape,
            colors = neoTextFieldColors(),
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(10.dp))
        OutlinedTextField(
            value = viewModel.telephone,
            onValueChange = viewModel::onTelephone,
            label = { Text("Téléphone") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone, imeAction = ImeAction.Next),
            shape = RectangleShape,
            colors = neoTextFieldColors(),
            modifier = Modifier.fillMaxWidth(),
        )

        Spacer(Modifier.height(16.dp))
        Text("Type de compte", style = MaterialTheme.typography.labelLarge)
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(
                selected = !viewModel.estProfessionnel,
                onClick = { viewModel.onRole(false) },
                label = { Text("Particulier") },
                shape = RectangleShape,
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = Forest,
                    selectedLabelColor = Cream,
                ),
            )
            FilterChip(
                selected = viewModel.estProfessionnel,
                onClick = { viewModel.onRole(true) },
                label = { Text("Professionnel") },
                shape = RectangleShape,
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = Forest,
                    selectedLabelColor = Cream,
                ),
            )
        }

        if (viewModel.estProfessionnel) {
            Spacer(Modifier.height(10.dp))
            OutlinedTextField(
                value = viewModel.nomEntreprise,
                onValueChange = viewModel::onNomEntreprise,
                label = { Text("Nom de l'entreprise *") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
        }

        if (viewModel.errorMessage != null) {
            Spacer(Modifier.height(12.dp))
            Text(
                text = viewModel.errorMessage!!,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodyMedium,
            )
        }

        Spacer(Modifier.height(20.dp))
        NeoButton(
            text = "S'inscrire",
            onClick = viewModel::register,
            enabled = !viewModel.isLoading,
            modifier = Modifier.fillMaxWidth(),
        ) {
            if (viewModel.isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.height(20.dp),
                    color = Cream,
                    strokeWidth = 2.dp,
                )
            } else {
                Text("S'INSCRIRE", color = Cream, style = MaterialTheme.typography.labelLarge)
            }
        }
        Spacer(Modifier.height(4.dp))
        TextButton(
            onClick = onBackToLogin,
            modifier = Modifier.align(Alignment.CenterHorizontally),
        ) {
            Text("Déjà un compte ? Se connecter")
        }
        Spacer(Modifier.height(16.dp))
    }
}
