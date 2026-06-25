package com.upcycleconnect.mobile.ui.marketplace

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.upcycleconnect.mobile.ServiceLocator
import com.upcycleconnect.mobile.data.remote.NetworkResult
import com.upcycleconnect.mobile.data.remote.dto.Annonce
import com.upcycleconnect.mobile.data.repository.AnnonceRepository
import com.upcycleconnect.mobile.ui.common.UiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AnnonceDetailViewModel : ViewModel() {

    private val repository: AnnonceRepository = ServiceLocator.annonceRepository

    private val _state = MutableStateFlow<UiState<Annonce>>(UiState.Loading)
    val state: StateFlow<UiState<Annonce>> = _state.asStateFlow()

    private var currentId: Long = -1

    fun load(id: Long) {
        currentId = id
        viewModelScope.launch {
            _state.value = UiState.Loading
            _state.value = when (val r = repository.detail(id)) {
                is NetworkResult.Success -> UiState.Success(r.data)
                is NetworkResult.Failure -> UiState.Error(r.message)
            }
        }
    }

    fun retry() {
        if (currentId >= 0) load(currentId)
    }
}
