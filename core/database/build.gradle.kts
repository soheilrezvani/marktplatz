plugins {
    alias(libs.plugins.markplatz.android.library)
    alias(libs.plugins.markplatz.koin)
    alias(libs.plugins.ksp)
    alias(libs.plugins.room)
}

android {
    namespace = "io.github.soheilrezvani.markplatz.core.database"
}

room3 {
    schemaDirectory("$projectDir/schemas")
}

dependencies {
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.paging)
    ksp(libs.androidx.room.compiler)
}
