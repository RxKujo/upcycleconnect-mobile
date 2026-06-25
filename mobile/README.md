# UpcycleConnect — Application mobile Android

Client Android natif (Kotlin + Jetpack Compose) de la plateforme **UpcycleConnect**.
Il **consomme** l'API REST Go existante — il ne la modifie pas.

## Fonctionnalités

- **Authentification minimale** : inscription, connexion (JWT), session persistante, déconnexion.
- **Feature 1 — Marketplace** : liste publique des annonces + écran de détail (galerie photos, objets, vendeur, point de remise).
- **Feature 2 — Carte des points de collecte** : conteneurs affichés sur une carte OpenStreetMap (osmdroid) + liste.
- **Feature 3 — Mon Upcycling Score** : tableau de bord gamifié de l'impact écologique (protégé par token).

## Stack

Kotlin · Jetpack Compose (Material 3) · MVVM (ViewModel + StateFlow) · Retrofit 2 / OkHttp / Gson ·
Navigation Compose · Coroutines · Coil · DataStore Preferences · osmdroid · minSdk 24 / target 34.

## Ouvrir le projet

1. Ouvrir le dossier `mobile/` dans **Android Studio** (Hedgehog ou plus récent).
2. Laisser Gradle synchroniser (téléchargement des dépendances).
3. Lancer sur un **émulateur** ou un appareil physique.

> Le wrapper Gradle pointe sur Gradle 8.9. Si `gradlew` est absent, Android Studio
> régénère le wrapper automatiquement (ou : `gradle wrapper`).

## Configuration de l'API — **à lire avant de lancer**

Tout est centralisé dans [`ApiConfig.kt`](app/src/main/java/com/upcycleconnect/mobile/ApiConfig.kt).

| Constante | Rôle | Valeur par défaut (émulateur) |
|-----------|------|-------------------------------|
| `BASE_URL` | Racine de l'API Go (port **8080**) | `http://10.0.2.2:8080/` |
| `MEDIA_BASE_URL` | Base des images, servies par le serveur **web** (port **8000**) | `http://10.0.2.2:8000/uploads/` |

⚠️ **Deux ports différents** : l'API Go répond sur `8080`, mais les **photos** sont servies
par l'application web (Laravel) sur `8000`. Les chemins d'images renvoyés par l'API sont relatifs
(ex. `photos/abc.jpg`) ; `ApiConfig.imageUrl()` les préfixe avec `MEDIA_BASE_URL`.

### Émulateur Android
`10.0.2.2` est l'alias de `localhost` de la machine hôte vu depuis l'émulateur. **Rien à changer.**

### Appareil physique
1. Récupérer l'IP locale de ta machine sur le Wi-Fi (ex. `192.168.1.42`).
2. Dans `ApiConfig.kt`, remplacer `10.0.2.2` par cette IP dans **les deux** constantes :
   ```kotlin
   const val BASE_URL = "http://192.168.1.42:8080/"
   const val MEDIA_BASE_URL = "http://192.168.1.42:8000/uploads/"
   ```
3. Ajouter cette IP dans
   [`network_security_config.xml`](app/src/main/res/xml/network_security_config.xml)
   (décommenter la ligne `<domain ...>192.168.1.42</domain>` et l'adapter), car Android
   bloque le HTTP en clair par défaut. Le téléphone doit être sur le **même réseau** que l'API.

## Lancer l'API Go en local

Depuis le dépôt backend (dossier `api/`) :

```bash
# le .env du projet fixe API_PORT=8080
go run ./...        # ou la commande de build du projet (ex. make run)
```

L'API expose ses routes sous le préfixe `/api/v1`. Démarre aussi le serveur **web** (port 8000)
si tu veux voir les images.

## Authentification

- Login → l'API renvoie `{ "token": "<jwt>" }`, stocké dans DataStore.
- Un **OkHttp Interceptor** ([`AuthInterceptor`](app/src/main/java/com/upcycleconnect/mobile/data/remote/AuthInterceptor.kt))
  ajoute `Authorization: Bearer <token>` à chaque requête quand un token est présent.
- Token valable **72h**. Sur une réponse **401**, le token est effacé et l'app revient au login.
- Les erreurs API ont la forme `{ "erreur": "message" }` et le message est affiché à l'utilisateur.

## Structure

```
com.upcycleconnect.mobile/
  ApiConfig.kt              BASE_URL, MEDIA_BASE_URL, imageUrl()
  ServiceLocator.kt         DI manuel (Retrofit + repositories)
  UpcycleApp.kt             Application : init DI + osmdroid
  MainActivity.kt
  data/
    remote/                 ApiService, ApiClient, AuthInterceptor, NetworkResult, dto/
    local/                  TokenStore (DataStore)
    repository/             Auth/Annonce/Conteneur/Score repositories
  ui/
    auth/                   Login + Register (écrans & ViewModels)
    marketplace/            Liste + détail des annonces
    map/                    Carte des conteneurs (osmdroid)
    score/                  Tableau de bord Upcycling Score
    profile/                En-tête de profil + déconnexion
    navigation/             NavGraph, HomeScreen (bottom navigation), Routes
    common/                 UiState, composants Loading/Error/Empty, NetworkImage, utils
    theme/                  Thème Material 3 (palette éco)
```

## Endpoints consommés

| Méthode | Route | Auth |
|---|---|---|
| POST | `/api/v1/public/auth/register` | non |
| POST | `/api/v1/public/auth/login` | non |
| GET  | `/api/v1/utilisateurs/me` | oui |
| GET  | `/api/v1/utilisateurs/me/score` | oui |
| GET  | `/api/v1/public/annonces` | non |
| GET  | `/api/v1/public/annonces/{id}` | non |
| GET  | `/api/v1/public/conteneurs` | non |
