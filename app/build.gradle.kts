plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "com.rubixking.tropicalpunch"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.rubixking.tropicalpunch"
        minSdk = 26
        targetSdk = 34
        versionCode = 1
        versionName = "0.1"
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }
    androidResources {
        noCompress += listOf("mp3", "wav")
    }
}

dependencies {
    implementation("com.caverock:androidsvg-aar:1.4")
}
