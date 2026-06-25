package com.upcycleconnect.mobile.data.repository

import com.upcycleconnect.mobile.data.remote.ApiService
import com.upcycleconnect.mobile.data.remote.NetworkResult
import com.upcycleconnect.mobile.data.remote.dto.Annonce
import com.upcycleconnect.mobile.data.remote.safeApiCall

class AnnonceRepository(private val api: ApiService) {

    suspend fun liste(): NetworkResult<List<Annonce>> = safeApiCall { api.annonces() }

    suspend fun detail(id: Long): NetworkResult<Annonce> = safeApiCall { api.annonce(id) }
}
