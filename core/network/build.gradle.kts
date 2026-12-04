plugins {
    alias(libs.plugins.markplatz.android.library)
    alias(libs.plugins.markplatz.koin)
    alias(libs.plugins.kotlin.serialization)
}

android {
    namespace = "io.github.soheilrezvani.markplatz.core.network"
}
dependencies {
    api(libs.ktor.client.core)
    implementation(libs.bundles.ktor)
    implementation(libs.kotlinx.serialization.json)

    testImplementation(libs.ktor.client.mock)
}
