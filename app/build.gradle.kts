plugins {
    alias(libs.plugins.android)
    alias(libs.plugins.kotlin)
    alias(libs.plugins.compose)
}
android {
    namespace = "com.finanzas.personal"
    compileSdk = 35
    defaultConfig {
        applicationId = "com.finanzas.personal"
        minSdk = 26
        targetSdk = 35
        versionCode = 1
        versionName = "0.1.0"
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
    testImplementation(libs.junit)
}
