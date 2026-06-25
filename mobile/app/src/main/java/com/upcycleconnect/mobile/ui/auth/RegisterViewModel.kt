package com.upcycleconnect.mobile.ui.auth

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.upcycleconnect.mobile.ServiceLocator
import com.upcycleconnect.mobile.data.remote.NetworkResult
import com.upcycleconnect.mobile.data.remote.dto.RegisterRequest
import com.upcycleconnect.mobile.data.repository.AuthRepository
import kotlinx.coroutines.launch

class RegisterViewModel : ViewModel() {

    private val authRepository: AuthRepository = ServiceLocator.authRepository

    var nom by mutableStateOf("")
        private set
    var prenom by mutableStateOf("")
        private set
    var email by mutableStateOf("")
        private set
    var motDePasse by mutableStateOf("")
        private set
    var ville by mutableStateOf("")
        private set
    var telephone by mutableStateOf("")
        private set
    /** false = particulier, true = professionnel */
    var estProfessionnel by mutableStateOf(false)
        private set
    var nomEntreprise by mutableStateOf("")
        private set

    var isLoading by mutableStateOf(false)
        private set
    var errorMessage by mutableStateOf<String?>(null)
        private set
    /** Renseigné quand l'inscription a réussi → l'écran navigue vers le login. */
    var success by mutableStateOf(false)
        private set

    fun onNom(v: String) { nom = v; clearError() }
    fun onPrenom(v: String) { prenom = v; clearError() }
    fun onEmail(v: String) { email = v; clearError() }
    fun onMotDePasse(v: String) { motDePasse = v; clearError() }
    fun onVille(v: String) { ville = v; clearError() }
    fun onTelephone(v: String) { telephone = v; clearError() }
    fun onRole(pro: Boolean) { estProfessionnel = pro; clearError() }
    fun onNomEntreprise(v: String) { nomEntreprise = v; clearError() }

    private fun clearError() { errorMessage = null }

    private fun valider(): String? {
        if (nom.isBlank()) return "Le nom est obligatoire."
        if (prenom.isBlank()) return "Le prénom est obligatoire."
        if (email.isBlank() || !email.contains("@")) return "Adresse e-mail invalide."
        if (motDePasse.length < 8) return "Le mot de passe doit faire au moins 8 caractères."
        if (estProfessionnel && nomEntreprise.isBlank())
            return "Le nom de l'entreprise est obligatoire pour un professionnel."
        return null
    }

    fun register() {
        val localError = valider()
        if (localError != null) { errorMessage = localError; return }

        val body = RegisterRequest(
            nom = nom.trim(),
            prenom = prenom.trim(),
            email = email.trim(),
            motDePasse = motDePasse,
            role = if (estProfessionnel) "professionnel" else "particulier",
            ville = ville.trim().ifBlank { null },
            telephone = telephone.trim().ifBlank { null },
            nomEntreprise = if (estProfessionnel) nomEntreprise.trim().ifBlank { null } else null,
        )

        viewModelScope.launch {
            isLoading = true
            errorMessage = null
            when (val result = authRepository.register(body)) {
                is NetworkResult.Success -> success = true
                is NetworkResult.Failure -> errorMessage = result.message
            }
            isLoading = false
        }
    }
}
