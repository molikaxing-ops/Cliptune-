package com.cliptune.app.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val Light = lightColorScheme(
    primary = Color(0xFF5B4BD6),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE6E1FF),
    onPrimaryContainer = Color(0xFF1B0F66),
    secondaryContainer = Color(0xFFD8F1F6),
    onSecondaryContainer = Color(0xFF06363F),
    background = Color(0xFFF7F6FC),
    surface = Color(0xFFF7F6FC),
    surfaceContainer = Color(0xFFFFFFFF),
    surfaceContainerHighest = Color(0xFFECEAF5),
)

private val Dark = darkColorScheme(
    primary = Color(0xFFBDB2FF),
    onPrimary = Color(0xFF251785),
    primaryContainer = Color(0xFF3D2FA8),
    onPrimaryContainer = Color(0xFFE6E1FF),
    secondaryContainer = Color(0xFF12454F),
    onSecondaryContainer = Color(0xFFD8F1F6),
    background = Color(0xFF0E0D14),
    surface = Color(0xFF0E0D14),
    surfaceContainer = Color(0xFF191822),
    surfaceContainerHighest = Color(0xFF292735),
)

private val Rounded = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp),
)

@Composable
fun ClipTuneTheme(dark: Boolean, content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = if (dark) Dark else Light, shapes = Rounded, content = content)
}
