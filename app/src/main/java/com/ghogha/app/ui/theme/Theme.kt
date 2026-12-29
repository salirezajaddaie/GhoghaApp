package com.ghogha.app.ui.theme

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.ghogha.app.data.AppThemePreset

data class GhoghaColors(
    val bgTop: Color,
    val bgBottom: Color,
    val cardBg: Color,
    val cardSolid: Color,
    val cardBorder: Color,
    val primary: Color,      // Main green/accent
    val secondary: Color,    // Secondary accent
    val accentWarm: Color,   // Terracotta / Sand / Gold
    val danger: Color,
    val textPrimary: Color,
    val textMuted: Color,
    val onPrimary: Color,
    val glowA: Color,
    val glowB: Color,
    val isDark: Boolean
)

fun paletteFor(preset: AppThemePreset): GhoghaColors = when (preset) {
    // Default: Image 2 (Matcha Green & Warm Oatmeal with soft Terracotta accent)
    AppThemePreset.MATCHA_OATMEAL -> GhoghaColors(
        bgTop = Color(0xFFF5EFE6),
        bgBottom = Color(0xFFECE4D8),
        cardBg = Color(0xEBFDFBF7),
        cardSolid = Color(0xFFFDFBF7),
        cardBorder = Color(0xFFDCD3C4),
        primary = Color(0xFF537A5A),
        secondary = Color(0xFF709475),
        accentWarm = Color(0xFFC86D51),
        danger = Color(0xFFC85A53),
        textPrimary = Color(0xFF233226),
        textMuted = Color(0xFF6B776C),
        onPrimary = Color(0xFFFFFFFF),
        glowA = Color(0x22537A5A),
        glowB = Color(0x1EC86D51),
        isDark = false
    )
    AppThemePreset.SAGE_CREAM -> GhoghaColors(
        bgTop = Color(0xFFF4F6F1),
        bgBottom = Color(0xFFE7EDE3),
        cardBg = Color(0xEBF9FBF8),
        cardSolid = Color(0xFFF9FBF8),
        cardBorder = Color(0xFFCFD9CB),
        primary = Color(0xFF2F5D46),
        secondary = Color(0xFF5B8A72),
        accentWarm = Color(0xFFD4A373),
        danger = Color(0xFFC95B5B),
        textPrimary = Color(0xFF1C2E24),
        textMuted = Color(0xFF5F7066),
        onPrimary = Color(0xFFFFFFFF),
        glowA = Color(0x202F5D46),
        glowB = Color(0x1CD4A373),
        isDark = false
    )
    AppThemePreset.CELADON_SKY -> GhoghaColors(
        bgTop = Color(0xFFF1F7F6),
        bgBottom = Color(0xFFE3F0EE),
        cardBg = Color(0xEBFAFCFC),
        cardSolid = Color(0xFFFAFCFC),
        cardBorder = Color(0xFFC7DFDC),
        primary = Color(0xFF2B8A78),
        secondary = Color(0xFF4CA6B8),
        accentWarm = Color(0xFFD49B54),
        danger = Color(0xFFD16060),
        textPrimary = Color(0xFF15312E),
        textMuted = Color(0xFF5B7674),
        onPrimary = Color(0xFFFFFFFF),
        glowA = Color(0x222B8A78),
        glowB = Color(0x204CA6B8),
        isDark = false
    )
    AppThemePreset.OLIVE_LINEN -> GhoghaColors(
        bgTop = Color(0xFFF7F5EC),
        bgBottom = Color(0xFFEDE8D7),
        cardBg = Color(0xEBFCFBF6),
        cardSolid = Color(0xFFFCFBF6),
        cardBorder = Color(0xFFDAD3BE),
        primary = Color(0xFF4F6636),
        secondary = Color(0xFF7B8E56),
        accentWarm = Color(0xFFC59B43),
        danger = Color(0xFFC25B4E),
        textPrimary = Color(0xFF252E1B),
        textMuted = Color(0xFF6B735E),
        onPrimary = Color(0xFFFFFFFF),
        glowA = Color(0x204F6636),
        glowB = Color(0x22C59B43),
        isDark = false
    )
    AppThemePreset.MINT_EUCALYPTUS -> GhoghaColors(
        bgTop = Color(0xFFF2FAF7),
        bgBottom = Color(0xFFE5F4EE),
        cardBg = Color(0xF2FFFFFF),
        cardSolid = Color(0xFFFFFFFF),
        cardBorder = Color(0xFFCBE6DC),
        primary = Color(0xFF1E9B6E),
        secondary = Color(0xFF3BB58C),
        accentWarm = Color(0xFFE09F4B),
        danger = Color(0xFFD65A5A),
        textPrimary = Color(0xFF123025),
        textMuted = Color(0xFF5B7A6E),
        onPrimary = Color(0xFFFFFFFF),
        glowA = Color(0x221E9B6E),
        glowB = Color(0x1A3BB58C),
        isDark = false
    )
    AppThemePreset.SUNSET_SAND -> GhoghaColors(
        bgTop = Color(0xFFFAF2EB),
        bgBottom = Color(0xFFF2E3D5),
        cardBg = Color(0xEBFFFBF7),
        cardSolid = Color(0xFFFFFBF7),
        cardBorder = Color(0xFFE4CFC0),
        primary = Color(0xFFB5674D),
        secondary = Color(0xFF5E8068),
        accentWarm = Color(0xFFD89252),
        danger = Color(0xFFC94C4C),
        textPrimary = Color(0xFF33221A),
        textMuted = Color(0xFF7F6A5F),
        onPrimary = Color(0xFFFFFFFF),
        glowA = Color(0x20B5674D),
        glowB = Color(0x205E8068),
        isDark = false
    )
    AppThemePreset.FOREST_EMERALD -> GhoghaColors(
        bgTop = Color(0xFF0E2920),
        bgBottom = Color(0xFF0A1D17),
        cardBg = Color(0xCC163A2E),
        cardSolid = Color(0xFF163A2E),
        cardBorder = Color(0xFF285947),
        primary = Color(0xFF6EE7B7),
        secondary = Color(0xFF5EEAD4),
        accentWarm = Color(0xFFF3C677),
        danger = Color(0xFFF28B82),
        textPrimary = Color(0xFFF2FBF7),
        textMuted = Color(0xFF9AC2B3),
        onPrimary = Color(0xFF082018),
        glowA = Color(0x266EE7B7),
        glowB = Color(0x1CF3C677),
        isDark = true
    )
    AppThemePreset.AURORA_MIDNIGHT -> GhoghaColors(
        bgTop = Color(0xFF0D171C),
        bgBottom = Color(0xFF091115),
        cardBg = Color(0xCC14242B),
        cardSolid = Color(0xFF14242B),
        cardBorder = Color(0xFF233B45),
        primary = Color(0xFF6EE7B7),
        secondary = Color(0xFF67E8F9),
        accentWarm = Color(0xFFF6C97E),
        danger = Color(0xFFF28B82),
        textPrimary = Color(0xFFF4F7F6),
        textMuted = Color(0xFF8FA7A6),
        onPrimary = Color(0xFF071310),
        glowA = Color(0x226EE7B7),
        glowB = Color(0x1E67E8F9),
        isDark = true
    )
}

val LocalGhoghaColors = staticCompositionLocalOf { paletteFor(AppThemePreset.MATCHA_OATMEAL) }

// Backward-compatible aliases so existing screens automatically adapt!
val CalmBg: Color @Composable get() = LocalGhoghaColors.current.bgTop
val CardBg: Color @Composable get() = LocalGhoghaColors.current.cardBg
val CardBgSolid: Color @Composable get() = LocalGhoghaColors.current.cardSolid
val CardBorder: Color @Composable get() = LocalGhoghaColors.current.cardBorder
val CalmSage: Color @Composable get() = LocalGhoghaColors.current.primary
val CalmTeal: Color @Composable get() = LocalGhoghaColors.current.secondary
val CalmSand: Color @Composable get() = LocalGhoghaColors.current.accentWarm
val CalmCoral: Color @Composable get() = LocalGhoghaColors.current.danger
val CalmLavender: Color @Composable get() = LocalGhoghaColors.current.secondary
val TextPrimary: Color @Composable get() = LocalGhoghaColors.current.textPrimary
val TextMuted: Color @Composable get() = LocalGhoghaColors.current.textMuted

@Composable
fun GhoghaTheme(
    preset: AppThemePreset = AppThemePreset.MATCHA_OATMEAL,
    content: @Composable () -> Unit
) {
    val palette = paletteFor(preset)
    val scheme = if (palette.isDark) {
        darkColorScheme(
            primary = palette.primary,
            secondary = palette.secondary,
            tertiary = palette.accentWarm,
            error = palette.danger,
            background = palette.bgTop,
            surface = palette.cardSolid,
            onBackground = palette.textPrimary,
            onSurface = palette.textPrimary,
            onPrimary = palette.onPrimary
        )
    } else {
        lightColorScheme(
            primary = palette.primary,
            secondary = palette.secondary,
            tertiary = palette.accentWarm,
            error = palette.danger,
            background = palette.bgTop,
            surface = palette.cardSolid,
            onBackground = palette.textPrimary,
            onSurface = palette.textPrimary,
            onPrimary = palette.onPrimary
        )
    }

    CompositionLocalProvider(LocalGhoghaColors provides palette) {
        MaterialTheme(colorScheme = scheme, content = content)
    }
}

@Composable
fun AuroraBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val p = LocalGhoghaColors.current
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(p.bgTop, p.bgBottom)))
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(p.glowA, Color.Transparent),
                    center = Offset(size.width * 0.15f, size.height * 0.12f),
                    radius = size.width * 0.72f
                ),
                radius = size.width * 0.72f,
                center = Offset(size.width * 0.15f, size.height * 0.12f)
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(p.glowB, Color.Transparent),
                    center = Offset(size.width * 0.85f, size.height * 0.82f),
                    radius = size.width * 0.68f
                ),
                radius = size.width * 0.68f,
                center = Offset(size.width * 0.85f, size.height * 0.82f)
            )
            val leafColor = p.primary.copy(alpha = if (p.isDark) 0.14f else 0.11f)
            for (i in 0..4) {
                val fx = size.width * (0.04f + i * 0.045f)
                val fy = size.height * (0.06f + i * 0.032f)
                drawOval(color = leafColor, topLeft = Offset(fx, fy), size = androidx.compose.ui.geometry.Size(34f + i * 4f, 16f + i * 2f))
            }
            for (i in 0..4) {
                val fx = size.width * (0.76f + i * 0.04f)
                val fy = size.height * (0.78f + i * 0.028f)
                drawOval(color = leafColor, topLeft = Offset(fx, fy), size = androidx.compose.ui.geometry.Size(38f - i * 3f, 18f))
            }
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
    val p = LocalGhoghaColors.current
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(cornerRadius))
            .background(p.cardBg)
            .border(1.dp, accentBorder.copy(alpha = 0.75f), RoundedCornerShape(cornerRadius))
            .padding(padding),
        content = content
    )
}
