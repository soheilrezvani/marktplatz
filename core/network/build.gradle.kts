plugins {
    alias(libs.plugins.marktplatz.android.library)
    alias(libs.plugins.marktplatz.koin)
    alias(libs.plugins.kotlin.serialization)
}

android {
    namespace = "io.github.soheilrezvani.marktplatz.core.network"
}
dependencies {
    api(libs.ktor.client.core)
    implementation(libs.bundles.ktor)
    implementation(libs.kotlinx.serialization.json)

    testImplementation(libs.ktor.client.mock)
}
