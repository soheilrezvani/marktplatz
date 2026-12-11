plugins {
    alias(libs.plugins.marktplatz.android.feature)
}

android {
    namespace = "io.github.soheilrezvani.marktplatz.feature.productdetail"
}
dependencies {
    implementation(libs.kotlinx.collections.immutable)
}
