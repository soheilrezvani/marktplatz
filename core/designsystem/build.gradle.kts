plugins {
    alias(libs.plugins.marktplatz.android.library)
    alias(libs.plugins.marktplatz.android.compose)
}

android {
    namespace = "io.github.soheilrezvani.marktplatz.core.designsystem"
}
dependencies {
    implementation(libs.coil.compose)
    implementation(libs.coil.network.okhttp)
}
