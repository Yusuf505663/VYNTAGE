package com.vyntage.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val Black = Color(0xFF000000)
val Surface0 = Color(0xFF0D0D0D)
val SurfaceHi = Color(0xFF1A1714)
val Champagne = Color(0xFFD9B979)
val Ivory = Color(0xFFFFF8E7)
val Muted = Color(0xFF9C9486)

private val VyntageScheme = darkColorScheme(
    primary = Champagne,
    onPrimary = Black,
    secondary = Champagne,
    background = Black,
    onBackground = Ivory,
    surface = Surface0,
    onSurface = Ivory,
    surfaceVariant = SurfaceHi,
    onSurfaceVariant = Muted,
    outline = Champagne.copy(alpha = 0.4f)
)

@Composable
fun VyntageTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = VyntageScheme, content = content)
}
