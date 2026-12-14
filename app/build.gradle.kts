import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)      // @Composable derleyici eklentisi (Hafta 2)
    alias(libs.plugins.kotlin.serialization) // Navigation'ın tip güvenli rotaları
    alias(libs.plugins.ksp)                 // Room'un @Entity/@Dao kodlarını derleme anında üretir (Hafta 4)
    alias(libs.plugins.room)                // Room şema dosyalarının nereye yazılacağını yönetir
    alias(libs.plugins.hilt)                // Hafta 6: Hilt'in ürettiği kodu Application'a bağlar
}

// -----------------------------------------------------------------------------
// TMDB token'ı local.properties'ten okunur. Bu dosya .gitignore'da olduğu için
// token hiçbir zaman GitHub'a gitmez. Kaynak koda da gömülmez.
// -----------------------------------------------------------------------------
val localProperties = Properties().apply {
    val file = rootProject.file("local.properties")
    if (file.exists()) file.inputStream().use { load(it) }
}
val tmdbToken: String = localProperties.getProperty("TMDB_TOKEN", "")

android {
    namespace = "com.bil403.iz"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.bil403.iz"
        minSdk = 26          // Android 8.0: java.time.LocalDate ek ayar gerektirmeden çalışır
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        // Derleme anında BuildConfig.TMDB_TOKEN adında bir sabit üretilir.
        buildConfigField("String", "TMDB_TOKEN", "\"$tmdbToken\"")
    }

    buildTypes {
        release {
            // Şablondaki kısmi R8 küçültmesi (yalnızca androidx/kotlin paketleri) release'i açılışta
            // IllegalAccessError ile çökertiyordu. Uygulama yayınlanmadığı için küçültme kapalı.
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
        buildConfig = true   // BuildConfig sınıfının üretilmesini açar (token için)
    }
}

// Hafta 4: "Veritabanı şemalarının JSON olarak dışa aktarımı".
// Her derlemede tablo yapısının haritası app/schemas/ altına yazılır, Git'te izlenir.
room {
    schemaDirectory("$projectDir/schemas")
}

dependencies {
    // --- Compose (Hafta 2) ---
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.core.splashscreen)

    // --- Lifecycle / ViewModel (Hafta 3) ---
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)

    // --- Bağımlılık enjeksiyonu (Hafta 6). Bağımlılık grafiği derleme anında KSP ile üretilir ---
    implementation(libs.hilt.android)
    ksp(libs.hilt.compiler)
    implementation(libs.androidx.hilt.lifecycle.viewmodel.compose)

    // --- Gezinme ---
    implementation(libs.androidx.navigation.compose)
    implementation(libs.kotlinx.serialization.json)

    // --- Coroutines (Hafta 3) ---
    implementation(libs.kotlinx.coroutines.android)

    // --- Tercihler (tema) ---
    implementation(libs.androidx.datastore.preferences)

    // --- Room (Hafta 4) ---
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    ksp(libs.androidx.room.compiler)

    // --- Ağ (Hafta 5) ---
    implementation(libs.retrofit)
    implementation(libs.retrofit.converter.gson)
    implementation(libs.okhttp.logging)
    implementation(libs.okhttp.dnsoverhttps)

    // --- Poster ve fragman ---
    implementation(libs.coil.compose)
    implementation(libs.coil.network.okhttp)
    implementation(libs.youtube.player.core)

    // --- Test ---
    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.room.testing)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)
}
