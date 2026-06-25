package com.upcycleconnect.mobile.data.remote

import com.google.gson.Gson
import com.upcycleconnect.mobile.data.remote.dto.ApiError
import retrofit2.Response
import java.io.IOException

/**
 * Résultat d'un appel réseau côté repository.
 * - [Success] : corps désérialisé.
 * - [Failure] : message lisible + code HTTP éventuel. [unauthorized] indique un 401 → logout.
 */
sealed interface NetworkResult<out T> {
    data class Success<T>(val data: T) : NetworkResult<T>
    data class Failure(
        val message: String,
        val code: Int? = null,
        val unauthorized: Boolean = false,
    ) : NetworkResult<Nothing>
}

private val gson = Gson()

/** Extrait le champ `erreur` du corps d'erreur, sinon un message par défaut selon le code. */
fun parseApiError(response: Response<*>): String {
    val raw = try {
        response.errorBody()?.string()
    } catch (_: Exception) {
        null
    }
    val parsed = raw?.let {
        runCatching { gson.fromJson(it, ApiError::class.java)?.erreur }.getOrNull()
    }
    if (!parsed.isNullOrBlank()) return parsed
    return when (response.code()) {
        400 -> "Données invalides."
        401 -> "Session expirée, veuillez vous reconnecter."
        403 -> "Accès refusé."
        404 -> "Ressource introuvable."
        409 -> "Conflit : cette ressource existe déjà."
        in 500..599 -> "Erreur serveur, réessayez plus tard."
        else -> "Erreur (${response.code()})."
    }
}

/**
 * Enveloppe un appel Retrofit : gère succès, erreurs HTTP (corps `erreur`), et exceptions réseau.
 * [allowEmptyBody] : pour des 200/201 sans corps utile.
 */
suspend fun <T> safeApiCall(
    allowEmptyBody: Boolean = false,
    call: suspend () -> Response<T>,
): NetworkResult<T> {
    return try {
        val response = call()
        if (response.isSuccessful) {
            val body = response.body()
            when {
                body != null -> NetworkResult.Success(body)
                allowEmptyBody -> @Suppress("UNCHECKED_CAST") (NetworkResult.Success(Unit as T))
                else -> NetworkResult.Failure("Réponse vide du serveur.", response.code())
            }
        } else {
            NetworkResult.Failure(
                message = parseApiError(response),
                code = response.code(),
                unauthorized = response.code() == 401,
            )
        }
    } catch (e: IOException) {
        NetworkResult.Failure("Pas de connexion au serveur. Vérifiez le réseau et l'API.")
    } catch (e: Exception) {
        NetworkResult.Failure(e.message ?: "Une erreur inattendue est survenue.")
    }
}
