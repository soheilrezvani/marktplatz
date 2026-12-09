plugins {
    alias(libs.plugins.markplatz.android.library)
    alias(libs.plugins.markplatz.android.compose)
}

android {
    namespace = "io.github.soheilrezvani.markplatz.core.ui"
}
dependencies {
    api(projects.core.domain)
    implementation(projects.core.designsystem)
}
