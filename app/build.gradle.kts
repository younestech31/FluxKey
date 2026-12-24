plugins {
    id("com.android.application")
}

android {
    namespace = "com.fluxkey.app"
    compileSdk {
        version = release(37) {
            minorApiLevel = 0
        }
    }

    defaultConfig {
        applicationId = "com.fluxkey.app"
        minSdk = 26
        targetSdk = 37
        versionCode = 1
        versionName = "0.1.0-spike"
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    lint {
        abortOnError = true
        checkReleaseBuilds = true
    }
}
