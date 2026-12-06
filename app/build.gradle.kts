plugins {
    id("com.android.application")
}

android {
    namespace = "com.ourdays.counter"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.ourdays.counter"
        minSdk = 26
        targetSdk = 34
        versionCode = 1
        versionName = "1.0"
    }

    buildTypes {
        release { isMinifyEnabled = false }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}
