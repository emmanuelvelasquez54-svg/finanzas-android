plugins {
    alias(libs.plugins.android)
    alias(libs.plugins.kotlin)
    alias(libs.plugins.compose)
    alias(libs.plugins.ksp)
}
android {
    namespace = "com.finanzas.personal"
    compileSdk = 35
    defaultConfig {
        applicationId = "com.finanzas.personal"
        minSdk = 26
        targetSdk = 35
        versionCode = 10
        versionName = "0.10.0"
    }
    signingConfigs.getByName("debug") {
        System.getenv("CLAVE_ARCHIVO")?.let {
            storeFile = file(it)
            storeType = "pkcs12"
            storePassword = System.getenv("CLAVE_PASSWORD")
            keyAlias = "finanzas"
            keyPassword = System.getenv("CLAVE_PASSWORD")
        }
    }
    buildFeatures { compose = true }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
}
dependencies {
    implementation(platform(libs.bom))
    implementation(libs.material3)
    implementation(libs.icons)
    implementation(libs.activity)
    implementation(libs.navigation)
    implementation(libs.work)
    implementation(libs.room)
    ksp(libs.roomc)
    implementation(libs.viewmodel)
    testImplementation(libs.junit)
}
