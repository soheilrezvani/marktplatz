plugins {
    alias(libs.plugins.markplatz.android.library)
    alias(libs.plugins.markplatz.koin)
    alias(libs.plugins.kotlin.serialization)
}

android {
    namespace = "io.github.soheilrezvani.markplatz.core.network"
}
