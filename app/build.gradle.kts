plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
}

fun apiBaseUrl(): String =
    (findProperty("API_BASE_URL") as String?) ?: "http://10.219.226.40:8000/api/"

fun buildConfigString(value: String): String = "\"$value\""

android {
    namespace = "com.example.padelapp"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.example.padelapp"
        minSdk = 26
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        buildConfigField("String", "API_BASE_URL", buildConfigString(apiBaseUrl()))
    }

    buildTypes {
        debug {
            buildConfigField("String", "API_BASE_URL", buildConfigString(apiBaseUrl()))
        }
        release {
            isMinifyEnabled = false
            buildConfigField("String", "API_BASE_URL", buildConfigString(apiBaseUrl()))
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
    }

    buildFeatures {
        buildConfig = true
        viewBinding = true // Aktifkan View Binding di sini untuk memperbaiki error adapter
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    kotlinOptions {
        jvmTarget = "11"
    }
}

// Tambahkan ini di luar blok android untuk paksa semua library pakai Kotlin 1.9.24
configurations.all {
    resolutionStrategy {
        force("org.jetbrains.kotlin:kotlin-stdlib:1.9.24")
        force("org.jetbrains.kotlin:kotlin-stdlib-jdk8:1.9.24")
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.material)
    implementation(libs.androidx.activity)
    implementation(libs.androidx.constraintlayout)
    implementation("androidx.cardview:cardview:1.0.0")

    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)

    implementation("com.squareup.retrofit2:retrofit:2.11.0")
    implementation("com.squareup.retrofit2:converter-gson:2.11.0")

    implementation("com.squareup.okhttp3:okhttp:4.12.0")
    implementation("com.squareup.okhttp3:logging-interceptor:4.12.0")

    implementation("com.google.code.gson:gson:2.10.1")

    implementation("com.github.bumptech.glide:glide:4.16.0")
    annotationProcessor("com.github.bumptech.glide:compiler:4.16.0")

    // Midtrans UI Kit
    implementation("com.midtrans:uikit:2.4.0-SANDBOX")
}
