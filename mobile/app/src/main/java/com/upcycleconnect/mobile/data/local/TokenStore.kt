package com.upcycleconnect.mobile.data.local

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.runBlocking

// Une seule instance DataStore pour tout le process.
private val Context.dataStore by preferencesDataStore(name = "upcycle_session")

/**
 * Stockage persistant du token JWT via DataStore Preferences.
 * Le token est valable 72h ; sur 401 l'app appelle [clearToken] et revient au login.
 */
class TokenStore(private val context: Context) {

    private val tokenKey = stringPreferencesKey("auth_token")

    /** Flux observable du token (null si déconnecté). */
    val tokenFlow: Flow<String?> = context.dataStore.data.map { it[tokenKey] }

    suspend fun saveToken(token: String) {
        context.dataStore.edit { it[tokenKey] = token }
    }

    suspend fun clearToken() {
        context.dataStore.edit { it.remove(tokenKey) }
    }

    suspend fun getToken(): String? = tokenFlow.first()

    /**
     * Lecture synchrone, utilisée par l'OkHttp Interceptor (qui s'exécute hors coroutine).
     * runBlocking est acceptable ici : DataStore lit depuis un petit cache mémoire.
     */
    fun getTokenBlocking(): String? = runBlocking { getToken() }
}
