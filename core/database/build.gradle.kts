plugins {
    alias(libs.plugins.markplatz.android.library)
    alias(libs.plugins.markplatz.koin)
    alias(libs.plugins.ksp)
    alias(libs.plugins.room)
}

android {
    namespace = "io.github.soheilrezvani.markplatz.core.database"
    testOptions { unitTests.isIncludeAndroidResources = true }
}

room3 {
    schemaDirectory("$projectDir/schemas")
}

dependencies {
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.sqlite.framework)
    api(libs.androidx.room.paging)
    ksp(libs.androidx.room.compiler)

    testImplementation(libs.robolectric)
    testImplementation(libs.androidx.test.core)
}
