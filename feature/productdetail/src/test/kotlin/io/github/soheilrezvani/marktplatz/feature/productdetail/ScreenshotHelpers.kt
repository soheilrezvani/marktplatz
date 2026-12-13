package io.github.soheilrezvani.marktplatz.feature.productdetail

import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import com.github.takahirom.roborazzi.captureRoboImage
import io.github.soheilrezvani.marktplatz.designsystem.core.theme.MarktplatzTheme

/** Captures [content] in light theme, dark theme, and light theme with 150% font size. */
internal fun captureThemed(name: String, content: @Composable () -> Unit) {
    captureRoboImage(filePath = "src/test/screenshots/${name}_light.png") {
        Themed(darkTheme = false, content = content)
    }
    captureRoboImage(filePath = "src/test/screenshots/${name}_dark.png") {
        Themed(darkTheme = true, content = content)
    }
    captureRoboImage(filePath = "src/test/screenshots/${name}_large_font.png") {
        val density = LocalDensity.current
        CompositionLocalProvider(LocalDensity provides Density(density.density, fontScale = 1.5f)) {
            Themed(darkTheme = false, content = content)
        }
    }
}

@Composable
private fun Themed(darkTheme: Boolean, content: @Composable () -> Unit) {
    MarktplatzTheme(darkTheme = darkTheme) {
        Surface { content() }
    }
}
