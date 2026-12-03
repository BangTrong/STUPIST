 plugins {
    alias(libs.plugins.android.application)
     id("com.google.gms.google-services")
}

val backendUrl = providers.gradleProperty("backendUrl").orElse("http://127.0.0.1:8080").get()

android {
    namespace = "com.studypulse.app"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.studypulse.app"
        buildConfigField("String", "BACKEND_URL", "\"${backendUrl}\"")
        minSdk = 24
        targetSdk = 37
        versionCode = 8
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            optimization {
                enable = false
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures {
        viewBinding = true
        buildConfig = true
    }
}

dependencies {
    implementation(libs.activity.ktx)
    implementation(libs.appcompat)
    implementation(libs.constraintlayout)
    implementation(libs.material)
    testImplementation(libs.junit)
    androidTestImplementation(libs.espresso.core)
    androidTestImplementation(libs.ext.junit)
    implementation("androidx.recyclerview:recyclerview:1.4.0")
    implementation("androidx.room:room-runtime:2.6.1")
    annotationProcessor("androidx.room:room-compiler:2.6.1")
    implementation(platform("com.google.firebase:firebase-bom:33.7.0"))
    implementation("com.google.firebase:firebase-auth")
}