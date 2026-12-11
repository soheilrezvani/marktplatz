plugins {
    alias(libs.plugins.marktplatz.android.library)
    alias(libs.plugins.marktplatz.android.compose)
}

android {
    namespace = "io.github.soheilrezvani.marktplatz.core.ui"
}
dependencies {
    api(projects.core.domain)
    implementation(projects.core.designsystem)
}
