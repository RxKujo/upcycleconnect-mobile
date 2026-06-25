package com.upcycleconnect.mobile.data.remote.dto

import com.google.gson.annotations.SerializedName

/** Format d'erreur uniforme de l'API : { "erreur": "message lisible en français" }. */
data class ApiError(
    @SerializedName("erreur") val erreur: String?,
)
