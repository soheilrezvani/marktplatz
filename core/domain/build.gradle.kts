plugins {
    alias(libs.plugins.markplatz.jvm.library)
}
dependencies {
    api(projects.core.model)
    api(libs.kotlinx.coroutines.core)
    api(libs.androidx.paging.common)

    testImplementation(projects.core.testing)
}
