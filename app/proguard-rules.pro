# Kynetra ProGuard rules
-keep class in.kynetra.app.** { *; }
-keep class androidx.room.** { *; }
-keep class kotlinx.serialization.** { *; }
-keep class com.google.dagger.hilt.** { *; }
-keepnames class * extends androidx.lifecycle.ViewModel
-keepnames class * extends androidx.lifecycle.AndroidViewModel
-keep class androidx.navigation.** { *; }
-keepnames class androidx.navigation.** { *; }

# Retrofit
-keep class retrofit2.** { *; }
-keep interface retrofit2.** { *; }

# OkHttp
-keep class okhttp3.** { *; }
-keep interface okhttp3.** { *; }

# Firebase
-keep class com.google.firebase.** { *; }
-keep class com.google.android.gms.** { *; }

# WorkManager
-keep class androidx.work.** { *; }

# Security/Crypto
-keep class androidx.security.** { *; }

# Material
-keep class com.google.android.material.** { *; }
