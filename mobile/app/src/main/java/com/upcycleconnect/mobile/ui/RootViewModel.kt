package com.upcycleconnect.mobile.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.upcycleconnect.mobile.ServiceLocator
import com.upcycleconnect.mobile.data.remote.NetworkResult
import com.upcycleconnect.mobile.data.remote.dto.UserProfile
import com.upcycleconnect.mobile.data.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/** État global de session, qui pilote la destination de départ et le logout. */
sealed interface SessionState {
    data object Loading : SessionState
    data object LoggedOut : SessionState
    data class LoggedIn(val profile: UserProfile) : SessionState
}

class RootViewModel : ViewModel() {

    private val authRepository: AuthRepository = ServiceLocator.authRepository

    private val _session = MutableStateFlow<SessionState>(SessionState.Loading)
    val session: StateFlow<SessionState> = _session.asStateFlow()

    init {
        checkSession()
    }

    /** Au démarrage : si token présent → GET /me. 401 ou absence de token → LoggedOut. */
    fun checkSession() {
        viewModelScope.launch {
            _session.value = SessionState.Loading
            if (!authRepository.hasToken()) {
                _session.value = SessionState.LoggedOut
                return@launch
            }
            when (val result = authRepository.me()) {
                is NetworkResult.Success -> _session.value = SessionState.LoggedIn(result.data)
                is NetworkResult.Failure -> {
                    // 401 (ou autre) → on nettoie et on repart au login.
                    authRepository.logout()
                    _session.value = SessionState.LoggedOut
                }
            }
        }
    }

    /** Appelé après un login réussi pour charger le profil et passer à l'écran principal. */
    fun onLoggedIn() = checkSession()

    /** Déconnexion explicite ou suite à un 401 dans une feature protégée. */
    fun logout() {
        viewModelScope.launch {
            authRepository.logout()
            _session.value = SessionState.LoggedOut
        }
    }
}
