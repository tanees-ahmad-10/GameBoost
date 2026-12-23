plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "com.gameboost"
    compileSdk = 35
    defaultConfig {
        applicationId = "com.gameboost"
        minSdk = 24
        targetSdk = 32
        versionCode = 1
        versionName = "0.1.0"
    }
    buildFeatures { aidl = true; buildConfig = true }
    sourceSets["main"].java.srcDir("../feature-resolution/src/main/kotlin")
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
}

dependencies {
    implementation("dev.rikka.shizuku:api:13.1.5")
    implementation("dev.rikka.shizuku:provider:13.1.5")
    implementation("androidx.annotation:annotation:1.8.2")
    testImplementation("junit:junit:4.13.2")
}
