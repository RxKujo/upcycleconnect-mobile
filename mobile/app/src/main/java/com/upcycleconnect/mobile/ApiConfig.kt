package com.upcycleconnect.mobile

/**
 * Configuration centrale de l'API. **Modifie [BASE_URL] / [MEDIA_BASE_URL] ici** selon ta cible :
 *
 *  - Émulateur Android  : 10.0.2.2 est l'alias de "localhost" de ta machine hôte.
 *      BASE_URL   = "http://10.0.2.2:8080/"
 *      MEDIA_BASE = "http://10.0.2.2:8000/uploads/"
 *
 *  - Appareil physique  : remplace 10.0.2.2 par l'IP locale de ta machine sur le réseau Wi-Fi
 *    (ex. 192.168.1.42) ; pense à ajouter cette IP dans res/xml/network_security_config.xml.
 *      BASE_URL   = "http://192.168.1.42:8080/"
 *      MEDIA_BASE = "http://192.168.1.42:8000/uploads/"
 *
 * ⚠️ L'API Go écoute sur le port 8080, mais les IMAGES sont servies par le serveur web
 *    (Laravel) sur le port 8000. D'où deux bases distinctes.
 */
object ApiConfig {

    /**
     * Racine de l'API. Le préfixe /api/v1/ est inclus dans les chemins de l'ApiService.
     *
     * ▶ PRODUCTION (en ligne) : tout est servi derrière un seul domaine HTTPS.
     * ▶ LOCAL (Docker) : décommenter les lignes 10.0.2.2 ci-dessous (API sur 8888, images sur 8000).
     */
    const val BASE_URL: String = "https://upcycleconnect.store/"
    // const val BASE_URL: String = "http://10.0.2.2:8888/"   // Docker local (émulateur)

    /** Base des médias (photos). En prod, même domaine que l'API. */
    const val MEDIA_BASE_URL: String = "https://upcycleconnect.store/uploads/"
    // const val MEDIA_BASE_URL: String = "http://10.0.2.2:8000/uploads/"  // Docker local

    /**
     * Construit l'URL absolue d'une photo à partir d'un chemin relatif renvoyé par l'API
     * (ex. "photos/abc.jpg"). Retourne null si le chemin est vide/absent (→ placeholder côté UI).
     */
    fun imageUrl(path: String?): String? {
        if (path.isNullOrBlank()) return null
        // Si l'API renvoyait déjà une URL absolue, on la garde telle quelle.
        if (path.startsWith("http://") || path.startsWith("https://")) return path
        val clean = path.trimStart('/')
        return MEDIA_BASE_URL + clean
    }
}
