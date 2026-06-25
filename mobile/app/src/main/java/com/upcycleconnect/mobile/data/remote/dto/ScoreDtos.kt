package com.upcycleconnect.mobile.data.remote.dto

import com.google.gson.annotations.SerializedName

data class ScoreDashboard(
    @SerializedName("score") val score: Int = 0,
    @SerializedName("dechets_evites_kg") val dechetsEvitesKg: Double = 0.0,
    @SerializedName("nb_transactions") val nbTransactions: Int = 0,
    @SerializedName("est_certifie") val estCertifie: Boolean = false,
    @SerializedName("niveau_actuel") val niveauActuel: Palier?,
    @SerializedName("prochain_palier") val prochainPalier: Palier?, // absent si niveau max
    @SerializedName("points_manquants") val pointsManquants: Int = 0,
    @SerializedName("progression_pct") val progressionPct: Int = 0, // 0-100
    @SerializedName("paliers") val paliers: List<Palier>?,
)

data class Palier(
    @SerializedName("id_palier") val idPalier: Long,
    @SerializedName("nom") val nom: String?,
    @SerializedName("seuil_min") val seuilMin: Int = 0,
    @SerializedName("ordre") val ordre: Int = 0,
    @SerializedName("couleur") val couleur: String?, // code hex "#4CAF50"
    @SerializedName("confere_certification") val confereCertification: Boolean = false,
    @SerializedName("mise_en_avant") val miseEnAvant: Boolean = false,
)
