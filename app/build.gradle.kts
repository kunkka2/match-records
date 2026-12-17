plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

android {
    namespace = "com.kunkka.matchrecord"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.kunkka.matchrecord"
        minSdk = 31
        targetSdk = 35
        versionCode = 1
        versionName = "0.0.1"
    }

    buildFeatures {
        compose = true
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlin {
        jvmToolchain(17)
    }
}

dependencies {
    val composeBom = platform("androidx.compose:compose-bom:${versions.compose_bom}")
    implementation(composeBom)
    androidTestImplementation(composeBom)

    implementation("androidx.core:core-ktx:${versions.androidx_core_ktx}")
    implementation("androidx.activity:activity-compose:${versions.androidx_activity_compose}")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:${versions.lifecycle_viewmodel_compose}")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:${versions.lifecycle_runtime_compose}")
    implementation("androidx.lifecycle:lifecycle-viewmodel-ktx:${versions.lifecycle_viewmodel_ktx}")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.material3:material3:${versions.compose_material3}")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.8.1")

    debugImplementation("androidx.compose.ui:ui-tooling:${versions.ui_tooling}")

    // Screenshot test support
    androidTestImplementation("androidx.compose.ui:ui-test-junit4:${versions.compose_ui}")
    androidTestImplementation("androidx.compose.ui:ui-test-manifest:${versions.compose_ui}")
    androidTestImplementation("androidx.compose.ui:screenshot:${versions.androidx_compose_screenshot}")
    debugImplementation("androidx.compose.ui:ui-test-junit4:${versions.compose_ui}")

    screenshotTestImplementation("androidx.compose.ui:screenshot:${versions.androidx_compose_screenshot}")
}