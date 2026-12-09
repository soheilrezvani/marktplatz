plugins {
    alias(libs.plugins.markplatz.android.feature)
}

android {
    namespace = "io.github.soheilrezvani.markplatz.feature.productlist"
}
dependencies {
    implementation(libs.androidx.paging.compose)
    testImplementation(libs.androidx.paging.testing)
}
