package com.upcycleconnect.mobile.data.remote.dto

import com.google.gson.annotations.SerializedName

data class Annonce(
    @SerializedName("id_annonce") val idAnnonce: Long,
    @SerializedName("titre") val titre: String?,
    @SerializedName("description") val description: String?,
    @SerializedName("type_annonce") val typeAnnonce: String?, // "vente" | "don"
    @SerializedName("prix") val prix: Double?,                // null si don
    @SerializedName("mode_remise") val modeRemise: String?,
    @SerializedName("ville") val ville: String?,
    @SerializedName("date_creation") val dateCreation: String?,
    @SerializedName("adresse_remise") val adresseRemise: String?,
    @SerializedName("vendeur") val vendeur: Vendeur?,
    @SerializedName("objets") val objets: List<Objet>?,
    @SerializedName("conteneur") val conteneur: Conteneur?, // présent surtout au détail
) {
    val estDon: Boolean get() = typeAnnonce.equals("don", ignoreCase = true) || prix == null
    val premiereUrlPhoto: String?
        get() = objets?.firstOrNull { !it.photos.isNullOrEmpty() }
            ?.photos?.minByOrNull { it.ordre ?: 0 }?.url
    val toutesLesPhotos: List<String>
        get() = objets.orEmpty()
            .flatMap { it.photos.orEmpty() }
            .sortedBy { it.ordre ?: 0 }
            .mapNotNull { it.url }
}

data class Vendeur(
    @SerializedName("prenom") val prenom: String?,
    @SerializedName("nom_initiale") val nomInitiale: String?,
    @SerializedName("ville") val ville: String?,
    @SerializedName("score_upcycling") val scoreUpcycling: Int?,
    @SerializedName("niveau") val niveau: String?,
    @SerializedName("certifie") val certifie: Boolean = false,
) {
    val nomAffiche: String
        get() = listOfNotNull(prenom, nomInitiale).joinToString(" ").ifBlank { "Anonyme" }
}

data class Objet(
    @SerializedName("id_objet") val idObjet: Long,
    @SerializedName("categorie") val categorie: String?,
    @SerializedName("materiau") val materiau: String?,
    @SerializedName("etat") val etat: String?,
    @SerializedName("poids_kg") val poidsKg: Double?,
    @SerializedName("photos") val photos: List<Photo>?,
)

data class Photo(
    @SerializedName("url") val url: String?,
    @SerializedName("ordre") val ordre: Int?,
)
