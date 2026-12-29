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
        versionCode = 2
        versionName = "1.0.2"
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
    implementation("com.infomaniak.pdfview:android-pdfview:3.2.18")
}
