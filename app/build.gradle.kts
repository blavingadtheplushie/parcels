plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.plugin.compose")
    id("org.jetbrains.kotlin.plugin.serialization")
}

android {
    namespace = "ink.blavingad.colis"
    compileSdk = 37
    compileSdkMinor = 2
    defaultConfig {
        applicationId = "ink.blavingad.colis"
 minSdk = 26
 targetSdk = 37
        versionCode = 14
 versionName = "1.13"
        ndk { abiFilters += listOf("arm64-v8a") }
    }
    buildFeatures { compose = true }
    signingConfigs {
        create("release") {
            storeFile = file("../release.keystore")
            storePassword = System.getenv("KS_PASS") ?: "colisrelease"
            keyAlias = "colis"
            keyPassword = System.getenv("KS_PASS") ?: "colisrelease"
        }
    }
    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            signingConfig = signingConfigs.getByName("release")
        }
    }
    compileOptions {
 sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}


dependencies {
    val composeBom = platform("androidx.compose:compose-bom:2026.11.01")
    implementation(composeBom)
    implementation("androidx.compose.material3:material3:1.5.0")          // M3 Expressive stable
    implementation("androidx.compose.material:material-icons-extended:1.7.8")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.core:core-ktx:1.17.0")
    implementation("androidx.graphics:graphics-shapes:1.0.1")
    implementation("androidx.activity:activity-compose:1.11.0")
    implementation("androidx.navigation:navigation-compose:2.9.5")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.9.4")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.9.4")

    implementation("androidx.room:room-runtime:2.8.3")
    implementation("androidx.room:room-ktx:2.8.3")
    // Room impls generated via KSP in a separate jvm project (see /tmp/roomgen), copied into sources
    implementation("androidx.datastore:datastore-preferences:1.1.7")
    implementation("androidx.work:work-runtime-ktx:2.11.0")

    implementation("androidx.glance:glance-appwidget:1.1.1")
    implementation("androidx.glance:glance-material3:1.1.1")

    implementation("com.squareup.okhttp3:okhttp:5.2.1")
    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.9.0")

    implementation("org.maplibre.gl:android-sdk:11.13.0")

    configurations.all { exclude(group = "com.intellij", module = "annotations") }

    implementation("com.google.zxing:core:3.5.3")       // génération QR / codes-barres
    implementation("com.google.android.gms:play-services-code-scanner:16.1.0")      // scan caméra sans permission
    implementation("com.google.android.gms:play-services-mlkit-barcode-scanning:18.3.1") // lecture depuis une image
}
