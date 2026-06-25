package com.upcycleconnect.mobile

import android.app.Application
import org.osmdroid.config.Configuration

class UpcycleApp : Application() {

    override fun onCreate() {
        super.onCreate()
        // Dépendances (Retrofit, repositories, DataStore).
        ServiceLocator.init(this)

        // osmdroid exige un User-Agent (sinon les serveurs de tuiles OSM rejettent les requêtes).
        Configuration.getInstance().userAgentValue = packageName
    }
}
