plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp) // genera el código de Room a partir de las anotaciones
}

android {
    namespace = "com.danandrum.despensa_al_dia"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.danandrum.despensa_al_dia"
        minSdk = 26 // java.time (LocalDate) existe desde la API 26
        targetSdk = 37
        versionCode = 1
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
        compose = true
    }
}

dependencies {
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.material.icons.core)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.lifecycle.runtime.compose) // collectAsStateWithLifecycle
    implementation(libs.androidx.navigation.compose)
    // Room: base de datos local (runtime = lo que corre en la app, ktx = Flow y suspend,
    // compiler = lo que KSP usa para generar el código de los DAO)
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    ksp(libs.androidx.room.compiler)
    // Retrofit: llamadas a Open Food Facts (converter-gson convierte el JSON en clases de Kotlin)
    implementation(libs.retrofit)
    implementation(libs.retrofit.converter.gson)
    // Coil: descarga la foto del producto desde la URL que trae Open Food Facts
    implementation(libs.coil.compose)
    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test) // runTest y Dispatchers.setMain para probar el ViewModel
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)
    // WorkManager: el aviso diario corre aunque la app esté cerrada
    implementation(libs.androidx.work.runtime.ktx)


}