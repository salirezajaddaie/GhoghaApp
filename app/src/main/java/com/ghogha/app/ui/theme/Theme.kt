package com.ghogha.app.ui.theme

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

val CalmBg = Color(0xFF0A1114)
val CalmBgDeep = Color(0xFF0E1A1F)
val CardBg = Color(0xCC132026)
val CardBgSolid = Color(0xFF142228)
val CardBorder = Color(0xFF233840)

val CalmSage = Color(0xFF6EE7B7)
val CalmTeal = Color(0xFF67E8F9)
val CalmSand = Color(0xFFF6C97E)
val CalmCoral = Color(0xFFF28B82)
val CalmLavender = Color(0xFFC4B5FD)

val TextPrimary = Color(0xFFF4F7F6)
val TextMuted = Color(0xFF8FA7A6)

private val GhoghaColorScheme = darkColorScheme(
    primary = CalmSage,
    secondary = CalmTeal,
    tertiary = CalmSand,
    error = CalmCoral,
    background = CalmBg,
    surface = CardBgSolid,
    onBackground = TextPrimary,
    onSurface = TextPrimary,
    onPrimary = Color(0xFF071310)
)

@Composable
fun GhoghaTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = GhoghaColorScheme,
        content = content
    )
}

@Composable
fun AuroraBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(CalmBg, CalmBgDeep, Color(0xFF0B1317))
                )
            )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(CalmSage.copy(alpha = 0.13f), Color.Transparent),
                    center = Offset(size.width * 0.15f, size.height * 0.10f),
                    radius = size.width * 0.75f
                ),
                radius = size.width * 0.75f,
                center = Offset(size.width * 0.15f, size.height * 0.10f)
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(CalmTeal.copy(alpha = 0.10f), Color.Transparent),
                    center = Offset(size.width * 0.88f, size.height * 0.28f),
                    radius = size.width * 0.65f
                ),
                radius = size.width * 0.65f,
                center = Offset(size.width * 0.88f, size.height * 0.28f)
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(CalmLavender.copy(alpha = 0.08f), Color.Transparent),
                    center = Offset(size.width * 0.5f, size.height * 0.88f),
                    radius = size.width * 0.70f
                ),
                radius = size.width * 0.70f,
                center = Offset(size.width * 0.5f, size.height * 0.88f)
            )
        }
        content()
    }
}

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 24.dp,
    accentBorder: Color = CardBorder,
    padding: Dp = 16.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(cornerRadius))
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        Color(0xD915252C),
                        Color(0xCC101C22)
                    )
                )
            )
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        accentBorder.copy(alpha = 0.75f),
                        CardBorder.copy(alpha = 0.35f)
                    )
                ),
                shape = RoundedCornerShape(cornerRadius)
            )
            .padding(padding),
        content = content
    )
}
