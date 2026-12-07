plugins {
    alias(libs.plugins.markplatz.android.library)
    alias(libs.plugins.markplatz.koin)
}

android {
    namespace = "io.github.soheilrezvani.markplatz.core.data"
}

dependencies {
    implementation(projects.core.domain)
    implementation(projects.core.network)
    implementation(projects.core.database)

    testImplementation(projects.core.testing)
}
