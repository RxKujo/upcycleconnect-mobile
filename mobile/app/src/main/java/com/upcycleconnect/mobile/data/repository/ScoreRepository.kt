package com.upcycleconnect.mobile.data.repository

import com.upcycleconnect.mobile.data.remote.ApiService
import com.upcycleconnect.mobile.data.remote.NetworkResult
import com.upcycleconnect.mobile.data.remote.dto.ScoreDashboard
import com.upcycleconnect.mobile.data.remote.safeApiCall

class ScoreRepository(private val api: ApiService) {

    suspend fun monScore(): NetworkResult<ScoreDashboard> = safeApiCall { api.myScore() }
}
