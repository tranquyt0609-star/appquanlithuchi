plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    // Plugin này để hỗ trợ Jetpack Compose
    id("org.jetbrains.kotlin.plugin.compose")
    // Plugin xử lý Database
    id("kotlin-kapt")
}

android {
    namespace = "com.example.qlthunhap"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.example.qlthunhap"
        minSdk = 26
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_1_8
        targetCompatibility = JavaVersion.VERSION_1_8
    }
    kotlinOptions {
        jvmTarget = "1.8"
    }
    buildFeatures {
        compose = true
    }
}

dependencies {
    // === CÁC THƯ VIỆN ĐÃ ĐƯỢC CHỌN BẢN ỔN ĐỊNH ===

    // Core & Activity (Dùng bản cũ hơn chút để không lỗi SDK 36)
    implementation("androidx.core:core-ktx:1.12.0")
    implementation("androidx.activity:activity-compose:1.8.2")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.7.0")

    // Jetpack Compose (Giao diện)
    implementation(platform("androidx.compose:compose-bom:2024.02.00"))
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3")



    // Navigation (Chuyển màn hình)
    implementation("androidx.navigation:navigation-compose:2.7.7")

    // Thư viện Retrofit để gọi API
    implementation("com.squareup.retrofit2:retrofit:2.9.0")
    implementation("com.squareup.retrofit2:converter-gson:2.9.0")

    // Thư viện Coroutines để chạy nền
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.7.1")
    // Thêm thư viện icon mở rộng này vào:
    implementation("androidx.compose.material:material-icons-extended")

}