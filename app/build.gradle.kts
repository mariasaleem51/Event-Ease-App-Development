plugins {
    alias(libs.plugins.android.application)
    // Apply Google Services plugin so google-services.json is processed during build
    id("com.google.gms.google-services")
}

android {
    namespace = "com.example.eventease"

    // Adjustable parameters: Android SDK versions and app identity
    compileSdk = 34

    defaultConfig {
        applicationId = "com.example.eventease"
        minSdk = 24
        targetSdk = 34
        versionCode = 2
        versionName = "2.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            // Keep minification off during active development and include default ProGuard rules
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }

    androidResources {
        noCompress += "tflite"
    }

    buildFeatures {
        viewBinding = true
    }
}

dependencies {
    implementation(libs.core.splashscreen)
    implementation(libs.activity.ktx)
    implementation(libs.appcompat)
    implementation(libs.constraintlayout)
    implementation(libs.material)
    implementation(libs.navigation.fragment)
    implementation(libs.navigation.ui)

    // Adjustable parameter: Firebase Bill of Materials (BoM) version
    implementation(platform("com.google.firebase:firebase-bom:33.5.1"))

    // Firebase Realtime Database SDK for reading and writing data
    implementation("com.google.firebase:firebase-database")

    testImplementation(libs.junit)
    androidTestImplementation(libs.espresso.core)
    androidTestImplementation(libs.ext.junit)

    // TensorFlow Lite dependency for EventEase AI model
    implementation("org.tensorflow:tensorflow-lite-api:2.14.0")

    // AndroidX Biometric Dependency for Fingerprint & Face Authentication
    implementation("androidx.biometric:biometric:1.1.0")
}