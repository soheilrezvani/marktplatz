plugins {
    alias(libs.plugins.marktplatz.android.feature)
}

android {
    namespace = "io.github.soheilrezvani.marktplatz.feature.productlist"
}
dependencies {
    implementation(libs.androidx.paging.compose)
    testImplementation(libs.androidx.paging.testing)
}
