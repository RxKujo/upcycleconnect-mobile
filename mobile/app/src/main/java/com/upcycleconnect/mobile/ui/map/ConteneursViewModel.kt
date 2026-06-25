package com.upcycleconnect.mobile.ui.map

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.upcycleconnect.mobile.ServiceLocator
import com.upcycleconnect.mobile.data.remote.NetworkResult
import com.upcycleconnect.mobile.data.remote.dto.Conteneur
import com.upcycleconnect.mobile.data.repository.ConteneurRepository
import com.upcycleconnect.mobile.ui.common.UiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ConteneursViewModel : ViewModel() {

    private val repository: ConteneurRepository = ServiceLocator.conteneurRepository

    private val _state = MutableStateFlow<UiState<List<Conteneur>>>(UiState.Loading)
    val state: StateFlow<UiState<List<Conteneur>>> = _state.asStateFlow()

    init { load() }

    fun load() {
        viewModelScope.launch {
            _state.value = UiState.Loading
            _state.value = when (val r = repository.liste()) {
                is NetworkResult.Success -> UiState.Success(r.data)
                is NetworkResult.Failure -> UiState.Error(r.message)
            }
        }
    }
}
