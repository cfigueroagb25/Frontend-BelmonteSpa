import java.net.URI

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp)
}

android {
    namespace = "com.example.belmontespa"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.example.belmontespa"
        minSdk = 26
        targetSdk = 36
        versionCode = 5
        versionName = "2.1-api"
        val apiUrl = providers.gradleProperty("BELMONTE_API_URL").orElse("http://10.0.2.2:8080/").get()
        require(apiUrl.endsWith("/")) { "BELMONTE_API_URL debe terminar con /" }
        val uri = URI(apiUrl)
        require(uri.scheme in listOf("http", "https") && uri.host != null && uri.userInfo == null) { "URL de API inválida" }
        buildConfigField("String", "BELMONTE_API_URL", "\"$apiUrl\"")
    }

    buildFeatures { compose = true; buildConfig = true }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
}

dependencies {
    implementation("com.squareup.retrofit2:retrofit:2.11.0")
    implementation("com.squareup.retrofit2:converter-gson:2.11.0")
    implementation("androidx.room:room-ktx:2.8.5")
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.foundation)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui.tooling.preview)
    debugImplementation(libs.androidx.compose.ui.tooling)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.lifecycle.viewmodel.ktx)

    // Persistencia local SQLite mediante Room.
    implementation(libs.androidx.room.runtime)
    ksp(libs.androidx.room.compiler)

    // Lector QR oficial de Google Play services (abre la cámara del dispositivo).
    implementation(libs.play.services.code.scanner)
}
