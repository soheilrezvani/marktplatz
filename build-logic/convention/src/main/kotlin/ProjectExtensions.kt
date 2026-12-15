import org.gradle.api.JavaVersion
import org.gradle.api.Project
import org.gradle.api.artifacts.MinimalExternalModuleDependency
import org.gradle.api.artifacts.VersionCatalog
import org.gradle.api.artifacts.VersionCatalogsExtension
import org.gradle.kotlin.dsl.getByType
import org.gradle.kotlin.dsl.withType
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.tasks.KotlinJvmCompile

internal val Project.libs: VersionCatalog
    get() = extensions.getByType<VersionCatalogsExtension>().named("libs")

internal fun VersionCatalog.versionInt(alias: String): Int = findVersion(alias).get().requiredVersion.toInt()

internal fun VersionCatalog.versionString(alias: String): String = findVersion(alias).get().requiredVersion

internal fun VersionCatalog.library(alias: String) = findLibrary(alias).get()

internal fun VersionCatalog.bundleList(alias: String): List<MinimalExternalModuleDependency> =
    findBundle(alias).get().get()

internal val JAVA_VERSION = JavaVersion.VERSION_17

internal fun Project.configureKotlinJvmTarget() {
    tasks.withType<KotlinJvmCompile>().configureEach {
        compilerOptions { jvmTarget.set(JvmTarget.JVM_17) }
    }
}

private const val COMPOSE_COMPILER = "plugin:androidx.compose.compiler.plugins.kotlin"

internal fun Project.configureComposeCompiler() {
    val stabilityConfig = rootProject.layout.projectDirectory
        .file("compose_compiler_config.conf").asFile.absolutePath

    val reportsEnabled = providers.gradleProperty("markplatz.composeReports").orNull.toBoolean()
    val reportsDir = layout.buildDirectory.dir("compose-reports").get().asFile.absolutePath
    val metricsDir = layout.buildDirectory.dir("compose-metrics").get().asFile.absolutePath

    tasks.withType<KotlinJvmCompile>().configureEach {
        compilerOptions.freeCompilerArgs.addAll(
            "-P",
            "$COMPOSE_COMPILER:stabilityConfigurationPath=$stabilityConfig"
        )
        if (reportsEnabled) {
            compilerOptions.freeCompilerArgs.addAll(
                "-P",
                "$COMPOSE_COMPILER:reportsDestination=$reportsDir",
                "-P",
                "$COMPOSE_COMPILER:metricsDestination=$metricsDir"
            )
        }
    }
}
