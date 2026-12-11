plugins { alias(libs.plugins.marktplatz.jvm.library) }
dependencies {
    api(projects.core.domain)
    api(libs.junit)
    api(libs.truth)
    api(libs.turbine)
    api(libs.kotlinx.coroutines.test)
    api(libs.androidx.paging.testing)
}
