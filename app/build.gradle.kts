plugins {
    id("com.android.application")
}

android {
    namespace = "com.app.exelsearch" // مطمئن شو نام پکیج پروژه با این یکی باشد
    compileSdk = 34

    defaultConfig {
        applicationId = "com.app.exelsearch"
        minSdk = 21
        targetSdk = 34
        versionCode = 1
        versionName = "1.0"
        
        testInstrumentationRunner "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro"
        }
    }
    
    compileOptions {
        sourceCompatibility JavaVersion.VERSION_17
        targetCompatibility JavaVersion.VERSION_17
    }
    
    kotlinOptions {
        jvmTarget = "17"
    }
}

dependencies {
    // ✅ استفاده از implementation به جای module برای سازگاری با Gradle 9
    implementation("androidx.core:core-ktx:1.12.0")
    implementation("androidx.appcompat:appcompat:1.6.1")
    implementation("com.google.android.material:material:1.11.0")
    implementation("androidx.constraintlayout:constraintlayout:2.1.4")
    
    // اگر کتابخانه دیگری داری، اینجا اضافه کن
    // example: implementation("some.library:artifact:1.0.0")
}
