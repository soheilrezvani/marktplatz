plugins {
    alias(libs.plugins.markplatz.android.library)
    alias(libs.plugins.markplatz.android.compose)
}

android {
    namespace = "io.github.soheilrezvani.markplatz.core.designsystem"
}
dependencies {
    implementation(libs.coil.compose)
    implementation(libs.coil.network.okhttp)
}
