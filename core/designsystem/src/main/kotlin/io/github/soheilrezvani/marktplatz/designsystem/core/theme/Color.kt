package io.github.soheilrezvani.marktplatz.designsystem.core.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

internal val LightColors = lightColorScheme(
    primary = Color(0xFF1E6B52),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFA6F2D2),
    onPrimaryContainer = Color(0xFF002116),
    secondary = Color(0xFF4C6358),
    tertiary = Color(0xFF3F6375),
    error = Color(0xFFBA1A1A),
    background = Color(0xFFFBFDF9),
    surface = Color(0xFFFBFDF9),
    surfaceVariant = Color(0xFFDBE5DD),
    onSurfaceVariant = Color(0xFF404943)
)

internal val DarkColors = darkColorScheme(
    primary = Color(0xFF8BD5B6),
    onPrimary = Color(0xFF003826),
    primaryContainer = Color(0xFF005139),
    onPrimaryContainer = Color(0xFFA6F2D2),
    secondary = Color(0xFFB3CCBF),
    tertiary = Color(0xFFA7CCE0),
    error = Color(0xFFFFB4AB),
    background = Color(0xFF191C1A),
    surface = Color(0xFF191C1A),
    surfaceVariant = Color(0xFF404943),
    onSurfaceVariant = Color(0xFFBFC9C1)
)
