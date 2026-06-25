package com.upcycleconnect.mobile

import android.content.Context
import com.upcycleconnect.mobile.data.local.TokenStore
import com.upcycleconnect.mobile.data.remote.ApiClient
import com.upcycleconnect.mobile.data.remote.ApiService
import com.upcycleconnect.mobile.data.repository.AnnonceRepository
import com.upcycleconnect.mobile.data.repository.AuthRepository
import com.upcycleconnect.mobile.data.repository.ConteneurRepository
import com.upcycleconnect.mobile.data.repository.ScoreRepository

/**
 * Conteneur de dépendances minimaliste (pas de Hilt pour rester simple).
 * Initialisé une seule fois dans [UpcycleApp.onCreate].
 */
object ServiceLocator {

    lateinit var tokenStore: TokenStore
        private set
    private lateinit var api: ApiService

    lateinit var authRepository: AuthRepository
        private set
    lateinit var annonceRepository: AnnonceRepository
        private set
    lateinit var conteneurRepository: ConteneurRepository
        private set
    lateinit var scoreRepository: ScoreRepository
        private set

    fun init(context: Context) {
        if (::api.isInitialized) return
        tokenStore = TokenStore(context.applicationContext)
        api = ApiClient.create(tokenStore)
        authRepository = AuthRepository(api, tokenStore)
        annonceRepository = AnnonceRepository(api)
        conteneurRepository = ConteneurRepository(api)
        scoreRepository = ScoreRepository(api)
    }
}
