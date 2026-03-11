plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.parcelize)
    alias(libs.plugins.hilt)
    alias(libs.plugins.ksp)
}

android {
    namespace  = "com.study.barakahfocus"
    compileSdk = 35

    defaultConfig {
        applicationId      = "com.study.barakahfocus"
        minSdk             = 26
        targetSdk          = 35
        versionCode        = 1
        versionName        = "1.0.0"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    // ── Signing — keys come from GitHub Actions secrets ──────────
    signingConfigs {
        create("release") {
            val ksFile  = System.getenv("KEYSTORE_FILE")
            val ksPwd   = System.getenv("KEYSTORE_PASSWORD")
            val kAlias  = System.getenv("KEY_ALIAS")
            val kPwd    = System.getenv("KEY_PASSWORD")
            if (ksFile != null) {
                storeFile     = file(ksFile)
                storePassword = ksPwd
                keyAlias      = kAlias
                keyPassword   = kPwd
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled    = true
            isShrinkResources  = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            signingConfig = signingConfigs.getByName("release")
        }
        debug {
            applicationIdSuffix = ".debug"
            versionNameSuffix   = "-debug"
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions { jvmTarget = "17" }

    buildFeatures {
        viewBinding  = true
        buildConfig  = true
    }

    // Room schema export directory
    ksp {
        arg("room.schemaLocation", "$projectDir/schemas")
        arg("room.incremental",    "true")
    }
}

dependencies {
    // ── Core ──────────────────────────────────────────────────
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.material)
    implementation(libs.androidx.activity.ktx)
    implementation(libs.androidx.fragment.ktx)
    implementation(libs.androidx.constraintlayout)
    implementation(libs.androidx.recyclerview)
    implementation(libs.androidx.viewpager2)
    implementation(libs.androidx.swiperefreshlayout)
    implementation(libs.androidx.splashscreen)

    // ── Navigation ────────────────────────────────────────────
    implementation(libs.navigation.fragment.ktx)
    implementation(libs.navigation.ui.ktx)

    // ── Lifecycle ─────────────────────────────────────────────
    implementation(libs.lifecycle.viewmodel.ktx)
    implementation(libs.lifecycle.runtime.ktx)
    implementation(libs.lifecycle.service)

    // ── Room Database ─────────────────────────────────────────
    implementation(libs.room.runtime)
    implementation(libs.room.ktx)
    ksp(libs.room.compiler)

    // ── Hilt (DI) ─────────────────────────────────────────────
    implementation(libs.hilt.android)
    ksp(libs.hilt.compiler)
    implementation(libs.hilt.work)
    ksp(libs.hilt.androidx.compiler)
    implementation(libs.hilt.navigation.fragment)

    // ── DataStore ─────────────────────────────────────────────
    implementation(libs.datastore.preferences)

    // ── WorkManager ───────────────────────────────────────────
    implementation(libs.workmanager.ktx)

    // ── Security ──────────────────────────────────────────────
    implementation(libs.security.crypto)
    implementation(libs.biometric)

    // ── Coroutines ────────────────────────────────────────────
    implementation(libs.coroutines.android)
    implementation(libs.coroutines.core)

    // ── Gson ──────────────────────────────────────────────────
    implementation(libs.gson)

    // ── Prayer Times (JitPack) ────────────────────────────────
    implementation(libs.adhan)

    // ── Charts (JitPack) ──────────────────────────────────────
    implementation(libs.mpandroidchart)

    // ── Test ──────────────────────────────────────────────────
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.espresso.core)
}
