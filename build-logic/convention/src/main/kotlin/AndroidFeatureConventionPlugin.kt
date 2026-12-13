import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.dependencies

class AndroidFeatureConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            pluginManager.apply("marktplatz.android.library")
            pluginManager.apply("marktplatz.android.compose")
            pluginManager.apply("marktplatz.koin")
            pluginManager.apply("markplatz.android.roborazzi")
            pluginManager.apply("org.jetbrains.kotlin.plugin.serialization") // @Serializable NavKeys

            dependencies {
                add("api", project(":core:model"))
                add("implementation", project(":core:domain"))
                add("implementation", project(":core:designsystem"))
                add("implementation", project(":core:ui"))
                add("testImplementation", project(":core:testing"))

                libs.bundleList("lifecycle").forEach { add("implementation", it) }
                add("api", libs.library("androidx-navigation3-runtime"))
                add("implementation", libs.library("kotlinx-serialization-json"))
            }
        }
    }
}
