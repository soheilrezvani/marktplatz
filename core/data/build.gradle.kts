plugins {
    alias(libs.plugins.marktplatz.android.library)
    alias(libs.plugins.marktplatz.koin)
}

android {
    namespace = "io.github.soheilrezvani.marktplatz.core.data"
    testOptions { unitTests.isIncludeAndroidResources = true }
}

dependencies {
    implementation(projects.core.domain)
    implementation(projects.core.network)
    implementation(projects.core.database)

    testImplementation(projects.core.testing)
    testImplementation(libs.ktor.client.mock)
    testImplementation(libs.robolectric)
    testImplementation(libs.androidx.test.core)
    testImplementation(libs.androidx.sqlite.framework)
}
