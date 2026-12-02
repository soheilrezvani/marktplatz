plugins { alias(libs.plugins.markplatz.jvm.library) }
dependencies {
    api(projects.core.domain)
    api(libs.junit)
    api(libs.kotlinx.coroutines.test)
}
