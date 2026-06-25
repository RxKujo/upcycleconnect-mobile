package com.upcycleconnect.mobile.data.remote

import com.upcycleconnect.mobile.data.remote.dto.Annonce
import com.upcycleconnect.mobile.data.remote.dto.Conteneur
import com.upcycleconnect.mobile.data.remote.dto.LoginRequest
import com.upcycleconnect.mobile.data.remote.dto.LoginResponse
import com.upcycleconnect.mobile.data.remote.dto.RegisterRequest
import com.upcycleconnect.mobile.data.remote.dto.RegisterResponse
import com.upcycleconnect.mobile.data.remote.dto.ScoreDashboard
import com.upcycleconnect.mobile.data.remote.dto.UserProfile
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

/**
 * Déclaration de tous les endpoints consommés. On renvoie des [Response] afin de pouvoir
 * inspecter le code HTTP (401, 409, ...) et lire le corps d'erreur { "erreur": ... }.
 */
interface ApiService {

    // ---- Auth (non protégé, mais hors préfixe /public sur cette API) ----
    @POST("api/v1/auth/register")
    suspend fun register(@Body body: RegisterRequest): Response<RegisterResponse>

    @POST("api/v1/auth/login")
    suspend fun login(@Body body: LoginRequest): Response<LoginResponse>

    // ---- Utilisateur (protégé) ----
    @GET("api/v1/utilisateurs/me")
    suspend fun me(): Response<UserProfile>

    @GET("api/v1/utilisateurs/me/score")
    suspend fun myScore(): Response<ScoreDashboard>

    // ---- Marketplace (public) ----
    @GET("api/v1/public/annonces")
    suspend fun annonces(): Response<List<Annonce>>

    @GET("api/v1/public/annonces/{id}")
    suspend fun annonce(@Path("id") id: Long): Response<Annonce>

    // ---- Conteneurs (public) ----
    @GET("api/v1/public/conteneurs")
    suspend fun conteneurs(): Response<List<Conteneur>>
}
