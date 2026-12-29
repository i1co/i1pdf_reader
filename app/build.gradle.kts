plugins {
    id("com.android.application")
}
android {
    namespace = "com.i1co.ipdfreader"
    compileSdk = 37
    defaultConfig {
        applicationId = "com.i1co.ipdfreader.external"
        minSdk = 26
        targetSdk = 37
        versionCode = 1
        versionName = "1.0.1"
    }
    buildFeatures { buildConfig = true }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}
dependencies {
    implementation("androidx.core:core-ktx:1.16.0")
    implementation("androidx.appcompat:appcompat:1.7.0")
    implementation("com.google.android.material:material:1.12.0")
    implementation("androidx.activity:activity-ktx:1.10.1")
    implementation("androidx.recyclerview:recyclerview:1.4.0")
    implementation("com.github.mhiew:android-pdf-viewer:3.2.0-beta.3")
}
