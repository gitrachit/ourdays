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
        versionCode = 6
        versionName = "1.5"
    }

    // Fixed key so every new build installs as an update over the previous one.
    signingConfigs {
        create("ourdays") {
            storeFile = file("ourdays.keystore")
            storePassword = "ourdays123"
            keyAlias = "ourdays"
            keyPassword = "ourdays123"
        }
    }

    buildTypes {
        debug { signingConfig = signingConfigs.getByName("ourdays") }
        release {
            isMinifyEnabled = false
            signingConfig = signingConfigs.getByName("ourdays")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}
