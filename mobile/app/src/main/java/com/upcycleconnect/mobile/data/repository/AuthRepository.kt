package com.upcycleconnect.mobile.data.repository

import com.upcycleconnect.mobile.data.local.TokenStore
import com.upcycleconnect.mobile.data.remote.ApiService
import com.upcycleconnect.mobile.data.remote.NetworkResult
import com.upcycleconnect.mobile.data.remote.dto.LoginRequest
import com.upcycleconnect.mobile.data.remote.dto.RegisterRequest
import com.upcycleconnect.mobile.data.remote.dto.RegisterResponse
import com.upcycleconnect.mobile.data.remote.dto.UserProfile
import com.upcycleconnect.mobile.data.remote.safeApiCall

class AuthRepository(
    private val api: ApiService,
    private val tokenStore: TokenStore,
) {

    suspend fun register(body: RegisterRequest): NetworkResult<RegisterResponse> =
        safeApiCall { api.register(body) }

    /** Connexion : en cas de succès, persiste le token avant de renvoyer le résultat. */
    suspend fun login(email: String, motDePasse: String): NetworkResult<Unit> {
        val result = safeApiCall { api.login(LoginRequest(email, motDePasse)) }
        return when (result) {
            is NetworkResult.Success -> {
                tokenStore.saveToken(result.data.token)
                NetworkResult.Success(Unit)
            }
            is NetworkResult.Failure -> result
        }
    }

    suspend fun me(): NetworkResult<UserProfile> = safeApiCall { api.me() }

    suspend fun hasToken(): Boolean = !tokenStore.getToken().isNullOrBlank()

    suspend fun logout() = tokenStore.clearToken()
}
