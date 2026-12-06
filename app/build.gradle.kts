plugins {
    id("com.android.application")
}

android {
    namespace = "com.example.healthreminder"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.example.healthreminder"
        minSdk = 26
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}
