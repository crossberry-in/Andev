plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

// CI can override these: gradle assembleRelease -PversionName=1.2.3 -PversionCode=42
val appVersionName = (findProperty("versionName") as String?)?.takeIf { it.isNotBlank() } ?: "0.1.0"
val appVersionCode = (findProperty("versionCode") as String?)?.toIntOrNull() ?: 1

// Release signing comes from environment variables (set from GitHub secrets in CI).
// When they are absent, the release APK is signed with the debug key so it still installs.
val releaseKeystorePath: String? = System.getenv("ANDROID_KEYSTORE_PATH")?.takeIf { it.isNotBlank() }
val hasReleaseKeystore = releaseKeystorePath != null && file(releaseKeystorePath).exists()

android {
    namespace = "in.crossberry.andev"
    compileSdk = 35

    defaultConfig {
        applicationId = "in.crossberry.andev"
        minSdk = 23
        targetSdk = 35
        versionCode = appVersionCode
        versionName = appVersionName
    }

    buildFeatures {
        // AGP 8+ no longer generates BuildConfig by default; the app uses BuildConfig.DEBUG.
        buildConfig = true
    }

    signingConfigs {
        if (hasReleaseKeystore) {
            create("release") {
                storeFile = file(releaseKeystorePath!!)
                storePassword = System.getenv("ANDROID_KEYSTORE_PASSWORD")
                keyAlias = System.getenv("ANDROID_KEY_ALIAS")
                keyPassword = System.getenv("ANDROID_KEY_PASSWORD")
            }
        }
    }

    buildTypes {
        debug {
            // WebView remote debugging is enabled only in debug builds.
            isDebuggable = true
        }
        release {
            isMinifyEnabled = false
            isDebuggable = false
            signingConfig = if (hasReleaseKeystore) {
                signingConfigs.getByName("release")
            } else {
                signingConfigs.getByName("debug")
            }
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }
}
