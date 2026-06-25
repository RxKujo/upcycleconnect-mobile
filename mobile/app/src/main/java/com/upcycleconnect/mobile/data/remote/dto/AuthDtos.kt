package com.upcycleconnect.mobile.data.remote.dto

import com.google.gson.annotations.SerializedName

/** Corps de POST /public/auth/register. Les champs null ne sont pas envoyés (Gson les omet). */
data class RegisterRequest(
    @SerializedName("nom") val nom: String,
    @SerializedName("prenom") val prenom: String,
    @SerializedName("email") val email: String,
    @SerializedName("mot_de_passe") val motDePasse: String,
    @SerializedName("role") val role: String, // "particulier" | "professionnel"
    @SerializedName("ville") val ville: String? = null,
    @SerializedName("telephone") val telephone: String? = null,
    @SerializedName("adresse_complete") val adresseComplete: String? = null,
    @SerializedName("code_postal") val codePostal: String? = null,
    @SerializedName("nom_entreprise") val nomEntreprise: String? = null,
    @SerializedName("numero_siret") val numeroSiret: String? = null,
)

/** Réponse 201 de register. */
data class RegisterResponse(
    @SerializedName("message") val message: String?,
    @SerializedName("id") val id: Long?,
)

/** Corps de POST /public/auth/login. */
data class LoginRequest(
    @SerializedName("email") val email: String,
    @SerializedName("mot_de_passe") val motDePasse: String,
)

/** Réponse 200 de login. */
data class LoginResponse(
    @SerializedName("token") val token: String,
)

/** Réponse 200 de GET /utilisateurs/me. */
data class UserProfile(
    @SerializedName("id_utilisateur") val idUtilisateur: Long,
    @SerializedName("nom") val nom: String?,
    @SerializedName("prenom") val prenom: String?,
    @SerializedName("email") val email: String?,
    @SerializedName("telephone") val telephone: String?,
    @SerializedName("ville") val ville: String?,
    @SerializedName("photo_profil_url") val photoProfilUrl: String?,
    @SerializedName("role") val role: String?,
    @SerializedName("est_banni") val estBanni: Boolean = false,
    @SerializedName("upcycling_score") val upcyclingScore: Int = 0,
    @SerializedName("est_certifie") val estCertifie: Boolean = false,
    @SerializedName("niveau_score") val niveauScore: String?,
    @SerializedName("date_creation") val dateCreation: String?,
)
