plugins {
    alias(libs.plugins.marktplatz.jvm.library)
}
dependencies {
    api(projects.core.model)
    api(libs.kotlinx.coroutines.core)
    api(libs.androidx.paging.common)

    testImplementation(projects.core.testing)
}
