# Conserve les DTO (champs sérialisés par Gson via réflexion).
-keep class com.upcycleconnect.mobile.data.remote.dto.** { *; }

# Gson / Retrofit
-keepattributes Signature
-keepattributes *Annotation*
-dontwarn okhttp3.**
-dontwarn retrofit2.**
