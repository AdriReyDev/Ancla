plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
//    ========== Añadidas ==========
// Activa KSP en el módulo app para que Room genere su código
    alias(libs.plugins.ksp)
// Lee google-services.json y conecta la app con Firebase
    alias(libs.plugins.google.services)
}

android {
    namespace = "com.adrireydev.ancla"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.adrireydev.ancla"
        minSdk = 26
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            optimization {
                enable = true
                packageScope = setOf("androidx.**", "kotlin.**", "kotlinx.**")
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures {
        compose = true
    }
}

dependencies {
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    testImplementation(libs.junit)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)

//    ========== Añadidas ==========
//Usamos la misma versión que la librería lifecycle
    implementation(libs.androidx.lifecycle.viewmodel.compose)
// Room: base de datos local para guardar las tareas
    implementation(libs.androidx.room.runtime)
// Generador de código de Room (solo en compilación)
    ksp(libs.androidx.room.compiler)

// BoM de Firebase: pone la versión de sus librerías
    implementation(platform(libs.firebase.bom))
// Firebase AI Logic: para usar Gemini desde la app
    implementation(libs.firebase.ai)

// App Check en modo depuración (no viaja en la versión final)
    debugImplementation(libs.firebase.appcheck.debug)
}