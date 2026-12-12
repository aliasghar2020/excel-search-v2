plugins {
    id("com.android.application")
}

android {
    namespace = "com.app.exelsearch"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.app.exelsearch"
        minSdk = 21
        targetSdk = 34
        versionCode = 1
        versionName = "1.0"
    }
    
    buildTypes {
        release {
            isMinifyEnabled = false
        }
    }
}

dependencies {
    // ✅ درست (استاندارد جدید)
    implementation("androidx.appcompat:appcompat:1.6.1")
}
