plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "ru.rdrmap"
    compileSdk = 35
    defaultConfig {
        applicationId = "ru.rdrmap"
        minSdk = 24
        targetSdk = 35
        versionCode = 1
        versionName = "0.1"
    }
    signingConfigs {
        create("fixed") {
            storeFile = file("rdrmap.jks")
            storePassword = "rdrmap123"
            keyAlias = "rdrmap"
            keyPassword = "rdrmap123"
        }
    }
    buildTypes {
        release {
            isMinifyEnabled = false
            signingConfig = signingConfigs.getByName("fixed")
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
}

dependencies {
    implementation("org.maplibre.gl:android-sdk:13.7.1")
    implementation("androidx.appcompat:appcompat:1.7.0")
}
