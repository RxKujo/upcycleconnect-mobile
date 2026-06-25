package com.upcycleconnect.mobile.ui.common

/** État générique d'écran : chargement / succès / erreur. */
sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}
