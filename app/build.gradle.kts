plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.marktplatz.android.compose)
    alias(libs.plugins.marktplatz.koin)
    alias(libs.plugins.baselineprofile)
}

android {
    namespace = "io.github.soheilrezvani.marktplatz"
    compileSdk {
        version = release(libs.versions.compileSdk.get().toInt()) {
            minorApiLevel = libs.versions.compileSdkMinor.get().toInt()
        }
    }
    defaultConfig {
        applicationId = "io.github.soheilrezvani.marktplatz"
        minSdk = libs.versions.minSdk.get().toInt()
        targetSdk = libs.versions.targetSdk.get().toInt()
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            optimization {
                enable = true
                packageScope = setOf("androidx.**", "kotlin.**", "kotlinx.**")
            }
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
}

dependencies {
    implementation(libs.androidx.profileinstaller)
    implementation(projects.core.designsystem)
    implementation(projects.core.data)
    implementation(projects.feature.productlist)
    implementation(projects.feature.productdetail)
    implementation(projects.core.network)
    implementation(projects.core.database)

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(libs.bundles.navigation3)
    "baselineProfile"(project(":baselineprofile"))
}
