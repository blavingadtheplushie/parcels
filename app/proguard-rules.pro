# Colis Tracker R8 rules

# --- Kotlin serialization ---
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.**
-keepclassmembers class kotlinx.serialization.json.** { *** Companion; }
-keepclasseswithmembers class kotlinx.serialization.json.** { kotlinx.serialization.KSerializer serializer(...); }
-keep,includedescriptorclasses class fr.colis.**$$serializer { *; }
-keepclassmembers class fr.colis.** { *** Companion; }
-keepclasseswithmembers class fr.colis.** { kotlinx.serialization.KSerializer serializer(...); }

# --- Room ---
-keep class * extends androidx.room.RoomDatabase { <init>(); }
-keep @androidx.room.Entity class * { *; }
-keep @androidx.room.Dao class * { *; }
-dontwarn androidx.room.paging.**

# --- Glance (app widget) ---
-keep class androidx.glance.** { *; }
-dontwarn androidx.glance.**

# --- MapLibre ---
-keep class org.maplibre.android.** { *; }
-dontwarn org.maplibre.android.**
-keep class com.mapbox.android.telemetry.** { *; }
-keep class com.mapbox.mapboxsdk.** { *; }

# --- OkHttp ---
-dontwarn okhttp3.**
-dontwarn okio.**
-dontwarn org.conscrypt.**
-dontwarn org.bouncycastle.**
-dontwarn org.openjsse.**

# --- ZXing ---
-keep class com.google.zxing.** { *; }

# --- Google Play Services code scanner / ML Kit (thin, model in Play Services) ---
-dontwarn com.google.android.gms.**
-keep class com.google.mlkit.** { *; }
-dontwarn com.google.mlkit.**

# --- WorkManager ---
-keep class * extends androidx.work.CoroutineWorker { *; }
-keep class * extends androidx.work.Worker { *; }
-keep class androidx.work.impl.** { *; }
-dontwarn androidx.work.**

# --- DataStore ---
-dontwarn androidx.datastore.**

# --- keep app entry points ---
-keep class ink.blavingad.colis.** { *; }
