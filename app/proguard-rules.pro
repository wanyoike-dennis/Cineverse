# Keep generic type and annotation metadata used by Gson and Retrofit.
-keepattributes Signature,*Annotation*,InnerClasses,EnclosingMethod

# Gson reads TMDB DTO fields through their SerializedName annotations.
-keepclassmembers,allowobfuscation class * {
    @com.google.gson.annotations.SerializedName <fields>;
}

# Retrofit discovers API methods and their HTTP annotations at runtime.
-keep,allowoptimization interface com.inventsolutions.cineverse.core.network.TmdbApiService {
    @retrofit2.http.* <methods>;
}

# WorkManager persists worker class names between app launches.
-keepnames class * extends androidx.work.ListenableWorker
