package com.upcycleconnect.mobile.data.remote.dto

import com.google.gson.annotations.SerializedName

data class Conteneur(
    @SerializedName("id_conteneur") val idConteneur: Long,
    @SerializedName("conteneur_ref") val conteneurRef: String?,
    @SerializedName("adresse") val adresse: String?,
    @SerializedName("ville") val ville: String?,
    @SerializedName("code_postal") val codePostal: String?,
    @SerializedName("latitude") val latitude: Double?,
    @SerializedName("longitude") val longitude: Double?,
    @SerializedName("capacite") val capacite: Int?,
    @SerializedName("statut") val statut: String?,
) {
    val aDesCoordonnees: Boolean get() = latitude != null && longitude != null
    val adresseComplete: String
        get() = listOfNotNull(
            adresse?.takeIf { it.isNotBlank() },
            listOfNotNull(codePostal, ville).joinToString(" ").takeIf { it.isNotBlank() },
        ).joinToString(", ")
}
