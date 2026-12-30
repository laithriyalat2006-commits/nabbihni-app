plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

android {
    namespace = "com.nabbihni.app"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.nabbihni.app[span_0](start_span)"[span_0](end_span)
        minSdk = 26[span_1](start_span)[span_1](end_span)
        targetSdk = 35[span_2](start_span)[span_2](end_span)
        versionCode = 1[span_3](start_span)[span_3](end_span)
        versionName = "1.0[span_4](start_span)"[span_4](end_span)
    }

    buildFeatures {
        compose = true[span_5](start_span)[span_5](end_span)
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }
}

dependencies {
    implementation(platform("androidx.compose:compose-bom:2024.10.00"))[span_6](start_span)[span_6](end_span)
    implementation("androidx.compose.material3:material3")
    implementation("androidx.activity:activity-compose:1.9.3")
    implementation("androidx.core:core-ktx:1.13.1")
    implementation("com.squareup.okhttp3:okhttp:4.12.0")
}
