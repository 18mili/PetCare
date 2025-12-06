plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)

    // Plugin de Google Services para usar Firebase
    id("com.google.gms.google-services")
}

android {
    namespace = "cl.duoc.petcare"
    compileSdk = 36

    defaultConfig {
        applicationId = "cl.duoc.petcare"
        minSdk = 24
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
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

    kotlinOptions {
        jvmTarget = "11"
    }

    buildFeatures {
        compose = true
    }
}

dependencies {

    // Navegación Compose
    implementation("androidx.navigation:navigation-compose:2.9.5")

    // DataStore
    implementation("androidx.datastore:datastore-preferences:1.1.1")

    // Iconos extra de Material
    implementation("androidx.compose.material:material-icons-extended:1.7.8")

    // Compose básico (desde tu libs.versions.toml)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)

    // Tests
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    debugImplementation(libs.androidx.compose.ui.tooling)
    debugImplementation(libs.androidx.compose.ui.test.manifest)

    // -------- CameraX + ML Kit --------
    implementation("androidx.camera:camera-core:1.2.3")
    implementation("androidx.camera:camera-camera2:1.2.3")
    implementation("androidx.camera:camera-lifecycle:1.2.3")
    implementation("androidx.camera:camera-view:1.2.3")

    // Necesaria para ProcessCameraProvider (ListenableFuture)
    implementation("androidx.concurrent:concurrent-futures:1.1.0")

    // ML Kit: reconocimiento de texto
    implementation("com.google.mlkit:text-recognition:16.0.0")

    // Ubicación (si la usas)
    implementation("com.google.android.gms:play-services-location:21.0.1")

    // Coil para imágenes en Compose
    implementation("io.coil-kt:coil-compose:2.4.0")

    // -------- Retrofit + OkHttp --------
    implementation("com.squareup.retrofit2:retrofit:2.11.0")
    implementation("com.squareup.retrofit2:converter-moshi:2.11.0")
    implementation("com.squareup.retrofit2:converter-gson:2.11.0")

    implementation("com.squareup.okhttp3:logging-interceptor:4.12.0")

    // -------- Coroutines --------
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.9.0")
    testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.9.0")

    // JUnit extra
    testImplementation("junit:junit:4.13.2")

    // -------- Firebase (BOM + Firestore) --------
    implementation(platform("com.google.firebase:firebase-bom:33.4.0"))
    implementation("com.google.firebase:firebase-firestore-ktx")
    // (Opcional pero recomendado: analytics)
    implementation("com.google.firebase:firebase-analytics-ktx")

    // Guava (para temas de ListenableFuture/CameraX si lo necesitas)
    implementation("com.google.guava:guava:31.1-android")
}