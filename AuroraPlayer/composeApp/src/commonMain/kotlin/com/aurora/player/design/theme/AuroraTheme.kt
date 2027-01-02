package com.aurora.player.design.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import com.aurora.player.design.icons.LocalIconFont

enum class ThemeMode(val label: String) {
    System("Usar o tema do Windows"),
    Light("Claro"),
    Dark("Escuro"),
}

internal val AuroraDarkColors = darkColorScheme(
    primary = Color(0xFF4C8DFF),
    onPrimary = Color(0xFFFFFFFF),
    background = Color(0xFF10162B),
    onBackground = Color(0xFFF2F4FF),
    surface = Color(0xFF1A2140),
    onSurface = Color(0xFFF2F4FF),
    surfaceVariant = Color(0xFF273056),
    onSurfaceVariant = Color(0xFFA9B0CC),
    outline = Color(0xFF515B87),
    outlineVariant = Color(0xFF2C3558),
)

private val LightColors = lightColorScheme(
    primary = Color(0xFF2563D9),
    onPrimary = Color(0xFFFFFFFF),
    background = Color(0xFFF1F4FB),
    onBackground = Color(0xFF171B2C),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF171B2C),
    surfaceVariant = Color(0xFFE3E9F8),
    onSurfaceVariant = Color(0xFF565E7A),
    outlineVariant = Color(0xFFDCE1EF),
)

private val AuroraShapes = Shapes(
    small = RoundedCornerShape(6.dp),
    medium = RoundedCornerShape(10.dp),
    large = RoundedCornerShape(16.dp),
)

@Composable
fun isDark(mode: ThemeMode): Boolean = when (mode) {
    ThemeMode.System -> isSystemInDarkTheme()
    ThemeMode.Light -> false
    ThemeMode.Dark -> true
}

@Composable
fun AuroraTheme(
    mode: ThemeMode,
    textFont: FontFamily,
    iconFont: FontFamily,
    content: @Composable () -> Unit,
) {
    CompositionLocalProvider(LocalIconFont provides iconFont) {
        MaterialTheme(
            colorScheme = if (isDark(mode)) AuroraDarkColors else LightColors,
            typography = auroraTypography(textFont),
            shapes = AuroraShapes,
            content = content,
        )
    }
}
