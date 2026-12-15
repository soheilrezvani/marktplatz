plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.android.library) apply false
    alias(libs.plugins.android.test) apply false
    alias(libs.plugins.baselineprofile) apply false
    alias(libs.plugins.kotlin.jvm) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.kotlin.serialization) apply false
    alias(libs.plugins.detekt) apply false
    alias(libs.plugins.spotless)
    alias(libs.plugins.kover)
    alias(libs.plugins.ksp) apply false
    alias(libs.plugins.room) apply false
    alias(libs.plugins.roborazzi) apply false
}
spotless {
    kotlin {
        target("**/*.kt")
        targetExclude("**/build/**")
        ktlint(libs.versions.ktlint.get())
            .setEditorConfigPath("$rootDir/.editorconfig")
            .editorConfigOverride(
                mapOf(
                    "ktlint_code_style" to "android_studio",
                    "ktlint_function_naming_ignore_when_annotated_with" to "Composable"
                )
            )
    }
    kotlinGradle {
        target("**/*.kts")
        targetExclude("**/build/**")
        ktlint(libs.versions.ktlint.get())
    }
}

dependencies {
    // kover(projects.app)
    kover(projects.core.model)
    kover(projects.core.domain)
    kover(projects.core.data)
    kover(projects.core.network)
    kover(projects.core.database)
    kover(projects.core.designsystem)
    kover(projects.core.ui)
    kover(projects.feature.productlist)
    kover(projects.feature.productdetail)
}

kover {
    reports {
        filters {
            excludes {
                classes("*.BuildConfig", "*ComposableSingletons*", "*_Impl*")
                annotatedBy("androidx.compose.ui.tooling.preview.Preview")
            }
        }
    }
}
