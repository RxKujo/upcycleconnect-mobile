package com.upcycleconnect.mobile.data.repository

import com.upcycleconnect.mobile.data.remote.ApiService
import com.upcycleconnect.mobile.data.remote.NetworkResult
import com.upcycleconnect.mobile.data.remote.dto.Conteneur
import com.upcycleconnect.mobile.data.remote.safeApiCall

class ConteneurRepository(private val api: ApiService) {

    suspend fun liste(): NetworkResult<List<Conteneur>> = safeApiCall { api.conteneurs() }
}
