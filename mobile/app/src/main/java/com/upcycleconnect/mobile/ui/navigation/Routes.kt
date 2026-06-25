package com.upcycleconnect.mobile.ui.navigation

/** Routes de navigation Compose. */
object Routes {
    const val SPLASH = "splash"
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val HOME = "home" // hôte de la bottom navigation

    // Onglets de l'écran principal
    const val TAB_MARKETPLACE = "tab_marketplace"
    const val TAB_MAP = "tab_map"
    const val TAB_SCORE = "tab_score"

    // Détail (avec argument)
    const val ANNONCE_DETAIL = "annonce/{id}"
    fun annonceDetail(id: Long) = "annonce/$id"
    const val ARG_ID = "id"
}
