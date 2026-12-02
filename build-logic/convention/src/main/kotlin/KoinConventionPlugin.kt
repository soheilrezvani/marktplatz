import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.dependencies

class KoinConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            dependencies {
                val bom = libs.library("koin-bom")
                add("implementation", platform(bom))
                add("testImplementation", platform(bom))
                add("implementation", libs.library("koin-android"))
                add("testImplementation", libs.library("koin-test"))
                add("testImplementation", libs.library("koin-test-junit4"))
            }
            // koinViewModel() is only needed where Compose is used
            pluginManager.withPlugin("org.jetbrains.kotlin.plugin.compose") {
                dependencies { add("implementation", libs.library("koin-androidx-compose")) }
            }
        }
    }
}
