package com.upcycleconnect.mobile.ui.auth

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.upcycleconnect.mobile.ServiceLocator
import com.upcycleconnect.mobile.data.remote.NetworkResult
import com.upcycleconnect.mobile.data.repository.AuthRepository
import kotlinx.coroutines.launch

class LoginViewModel : ViewModel() {

    private val authRepository: AuthRepository = ServiceLocator.authRepository

    var email by mutableStateOf("")
        private set
    var motDePasse by mutableStateOf("")
        private set
    var isLoading by mutableStateOf(false)
        private set
    var errorMessage by mutableStateOf<String?>(null)
        private set
    /** Passe à true une fois le login réussi → l'écran déclenche la navigation. */
    var success by mutableStateOf(false)
        private set

    fun onEmailChange(v: String) { email = v; errorMessage = null }
    fun onPasswordChange(v: String) { motDePasse = v; errorMessage = null }

    private fun valider(): String? {
        if (email.isBlank() || !email.contains("@")) return "Adresse e-mail invalide."
        if (motDePasse.length < 8) return "Le mot de passe doit faire au moins 8 caractères."
        return null
    }

    fun login() {
        val localError = valider()
        if (localError != null) { errorMessage = localError; return }

        viewModelScope.launch {
            isLoading = true
            errorMessage = null
            when (val result = authRepository.login(email.trim(), motDePasse)) {
                is NetworkResult.Success -> success = true
                is NetworkResult.Failure -> errorMessage = result.message
            }
            isLoading = false
        }
    }
}
