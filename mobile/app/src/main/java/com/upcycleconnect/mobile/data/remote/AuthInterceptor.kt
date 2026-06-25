package com.upcycleconnect.mobile.data.remote

import com.upcycleconnect.mobile.data.local.TokenStore
import okhttp3.Interceptor
import okhttp3.Response

/**
 * Injecte automatiquement l'en-tête `Authorization: Bearer <token>` quand un token
 * est présent dans le [TokenStore]. Les routes publiques fonctionnent sans (header omis).
 */
class AuthInterceptor(private val tokenStore: TokenStore) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val original = chain.request()
        val token = tokenStore.getTokenBlocking()

        val request = if (!token.isNullOrBlank()) {
            original.newBuilder()
                .header("Authorization", "Bearer $token")
                .build()
        } else {
            original
        }
        return chain.proceed(request)
    }
}
