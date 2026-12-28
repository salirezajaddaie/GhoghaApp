package com.ghogha.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val ObsidianBg = Color(0xFF090E1A)
val CardBg = Color(0xFF111827)
val CardBorder = Color(0xFF1F2937)
val NeonEmerald = Color(0xFF10B981)
val NeonCyan = Color(0xFF06B6D4)
val NeonAmber = Color(0xFFF59E0B)
val NeonRose = Color(0xFFF43F5E)
val NeonViolet = Color(0xFF8B5CF6)
val TextPrimary = Color(0xFFF8FAFC)
val TextMuted = Color(0xFF94A3B8)

private val GhoghaColorScheme = darkColorScheme(
    primary = NeonEmerald,
    secondary = NeonCyan,
    tertiary = NeonAmber,
    error = NeonRose,
    background = ObsidianBg,
    surface = CardBg,
    onBackground = TextPrimary,
    onSurface = TextPrimary,
    onPrimary = Color(0xFF020617)
)

@Composable
fun GhoghaTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = GhoghaColorScheme,
        content = content
    )
}
