package com.upcycleconnect.mobile.ui.score

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.upcycleconnect.mobile.ServiceLocator
import com.upcycleconnect.mobile.data.remote.NetworkResult
import com.upcycleconnect.mobile.data.remote.dto.ScoreDashboard
import com.upcycleconnect.mobile.data.repository.ScoreRepository
import com.upcycleconnect.mobile.ui.common.UiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ScoreViewModel : ViewModel() {

    private val repository: ScoreRepository = ServiceLocator.scoreRepository

    private val _state = MutableStateFlow<UiState<ScoreDashboard>>(UiState.Loading)
    val state: StateFlow<UiState<ScoreDashboard>> = _state.asStateFlow()

    /** Passe à true sur un 401 → l'UI déclenche la déconnexion. */
    private val _unauthorized = MutableStateFlow(false)
    val unauthorized: StateFlow<Boolean> = _unauthorized.asStateFlow()

    init { load() }

    fun load() {
        viewModelScope.launch {
            _state.value = UiState.Loading
            when (val r = repository.monScore()) {
                is NetworkResult.Success -> _state.value = UiState.Success(r.data)
                is NetworkResult.Failure -> {
                    if (r.unauthorized) _unauthorized.value = true
                    _state.value = UiState.Error(r.message)
                }
            }
        }
    }
}
