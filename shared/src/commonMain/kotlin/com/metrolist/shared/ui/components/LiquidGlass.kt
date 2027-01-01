/*
 * Metrolist Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 *
 * Liquid Glass optical constants and shaders adapted from:
 *   MIT License
 *   Copyright (c) 2026 Bilal Abdullah Gürşen (https://github.com/bilalgursen/liquid-glass)
 *   Includes frosted/squircle material parameters from unzoid/liquid-glass:
 *   Copyright (c) 2026 Glass HQ, unzoid, ktiays (MIT License)
 */

package com.metrolist.shared.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.metrolist.shared.settings.Settings

/**
 * Exact frosted, hybrid, and clear optical parameters from bilalgursen/liquid-glass.
 */
object LiquidGlassDefaults {
    const val FROST_SIGMA_DP = 10f
    const val SQUIRCLE_SMOOTHING = 0.8125f

    const val LIGHT_GAMMA = 1.4f
    const val LIGHT_LIFT = 128f / 255f
    const val LIGHT_GAIN = 0.55f
    const val LIGHT_CURVE = 0.06f
    const val LIGHT_SATURATION = 1.2f
    const val LIGHT_SHINE = 0.198f
    const val LIGHT_SHEEN = 0.099f
    const val LIGHT_HAIRLINE = 0.38f
    const val LIGHT_HAIRLINE_CAP = 0.3f

    const val DARK_GAMMA = 0.8f
    const val DARK_LIFT = 30f / 255f
    const val DARK_GAIN = 0.62f
    const val DARK_CURVE = 0.34f
    const val DARK_SATURATION = 1.3f
    const val DARK_SHINE = 0.275f
    const val DARK_SHEEN = 0.0825f
    const val DARK_HAIRLINE = 0.46f
    const val DARK_HAIRLINE_CAP = 0f

    const val HYBRID_SHINE_MULTIPLIER = 1.5f
    const val CLEAR_BEZEL = 0.36f
    const val CLEAR_PULL = 1.3f
    const val CLEAR_SPLIT = 0.22f
}

/**
 * Shared live backdrop state recorded from the app content tree so floating Liquid Glass
 * surfaces can sample, blur, refract, and apply chromatic dispersion to real content behind them.
 */
@Stable
expect class LiquidGlassBackdrop() {
    val isSupported: Boolean
}

val LocalLiquidGlassBackdrop = staticCompositionLocalOf<LiquidGlassBackdrop?> { null }

@Composable
fun rememberLiquidGlassBackdrop(): LiquidGlassBackdrop = remember { LiquidGlassBackdrop() }

/**
 * Records the decorated content into [backdrop] so sibling floating glass surfaces can refract it.
 * Zero overhead when [enabled] is false or [backdrop] is null.
 */
expect fun Modifier.liquidGlassBackdropSource(
    backdrop: LiquidGlassBackdrop?,
    enabled: Boolean = true,
): Modifier

/**
 * Applies the bilalgursen/liquid-glass optical surface (squircle bevel refraction, RGB chromatic
 * dispersion, frosted tone curve, specular rim light, outer hairline, bottom caustic, and press glow)
 * using the live [backdrop] on supported Android versions (API 33+ AGSL, API 31+ blur fallback)
 * and a faithful layered sheen fallback elsewhere.
 */
@Composable
expect fun Modifier.liquidGlassSurface(
    shape: Shape,
    backdrop: LiquidGlassBackdrop? = LocalLiquidGlassBackdrop.current,
    isDark: Boolean = isLiquidGlassDark(),
    intensity: Float = liquidGlassIntensityFraction(),
    tint: Color? = null,
    blurRadius: Dp = (LiquidGlassDefaults.FROST_SIGMA_DP * (0.35f + intensity * 1.15f)).dp,
    bendScale: Float = 1f,
    interactionSource: InteractionSource? = null,
): Modifier

/**
 * Applies the bilalgursen/liquid-glass AGSL optical refraction and finish directly to an
 * existing visual layer (for example, blurred album artwork inside the MiniPlayer).
 */
@Composable
expect fun Modifier.liquidGlassShaderLayer(
    shape: Shape,
    isDark: Boolean = isLiquidGlassDark(),
    intensity: Float = liquidGlassIntensityFraction(),
    tint: Color? = null,
    blurRadiusPx: Float = 0f,
    bendScale: Float = 1f,
    interactionSource: InteractionSource? = null,
): Modifier

@Composable
fun isLiquidGlassDark(): Boolean = MaterialTheme.colorScheme.surface.luminance() < 0.5f

@Composable
fun liquidGlassIntensityFraction(): Float = Settings.shared.mateopLiquidGlassIntensity.coerceIn(0f, 100f) / 100f

@Composable
fun liquidGlassContainerColor(
    base: Color = MaterialTheme.colorScheme.surfaceContainerHigh,
    isDark: Boolean = isLiquidGlassDark(),
    intensity: Float = liquidGlassIntensityFraction(),
): Color {
    // 0% = ultra-clear crystal lens, 100% = strongly frosted hybrid glass matching glass-surface.tsx.
    val alpha =
        if (isDark) {
            0.26f + (intensity * 0.48f)
        } else {
            0.30f + (intensity * 0.50f)
        }
    return base.copy(alpha = alpha.coerceIn(0.20f, 0.86f))
}

@Composable
fun liquidGlassIndicatorColor(
    base: Color = MaterialTheme.colorScheme.secondaryContainer,
    isDark: Boolean = isLiquidGlassDark(),
): Color = if (isDark) Color.White.copy(alpha = 0.22f) else base.copy(alpha = 0.62f)

@Composable
fun liquidGlassIndicatorBorder(isDark: Boolean = isLiquidGlassDark()): BorderStroke =
    remember(isDark) {
        BorderStroke(
            width = 1.0.dp,
            brush =
                Brush.linearGradient(
                    0f to Color.White.copy(alpha = if (isDark) 0.58f else 0.96f),
                    0.35f to Color.White.copy(alpha = if (isDark) 0.16f else 0.40f),
                    0.68f to Color(0xFFB8E1FF).copy(alpha = if (isDark) 0.14f else 0.30f),
                    1f to Color.White.copy(alpha = if (isDark) 0.34f else 0.78f),
                ),
        )
    }

@Composable
fun liquidGlassBorder(isDark: Boolean = isLiquidGlassDark()): BorderStroke =
    remember(isDark) {
        val topAlpha =
            (
                if (isDark) {
                    LiquidGlassDefaults.DARK_SHINE * LiquidGlassDefaults.HYBRID_SHINE_MULTIPLIER
                } else {
                    LiquidGlassDefaults.LIGHT_SHINE * LiquidGlassDefaults.HYBRID_SHINE_MULTIPLIER * 2.2f
                }
            ).coerceIn(0.32f, 0.96f)
        val bottomAlpha = if (isDark) 0.30f else 0.66f
        BorderStroke(
            width = 1.05.dp,
            brush =
                Brush.linearGradient(
                    0f to Color.White.copy(alpha = topAlpha),
                    0.26f to Color.White.copy(alpha = if (isDark) 0.14f else 0.34f),
                    0.56f to Color(0xFFA8D8FF).copy(alpha = if (isDark) 0.10f else 0.26f),
                    0.82f to Color.Black.copy(alpha = if (isDark) 0.22f else 0.08f),
                    1f to Color.White.copy(alpha = bottomAlpha),
                ),
        )
    }

@Composable
fun Modifier.liquidGlassSheen(
    isDark: Boolean = isLiquidGlassDark(),
    shape: Shape? = null,
    intensity: Float = liquidGlassIntensityFraction(),
): Modifier {
    val bodySheen =
        remember(isDark, intensity) {
            val baseSheen = if (isDark) LiquidGlassDefaults.DARK_SHEEN else LiquidGlassDefaults.LIGHT_SHEEN
            val strength = 1.3f + (intensity * 0.9f)
            Brush.verticalGradient(
                0f to Color.White.copy(alpha = (baseSheen * strength * 2.1f).coerceAtMost(0.68f)),
                0.24f to Color.White.copy(alpha = (baseSheen * strength * 0.7f).coerceAtMost(0.28f)),
                0.55f to Color.Transparent,
                0.86f to Color(0xFFFFEBE0).copy(alpha = if (isDark) 0.04f else 0.07f),
                1f to Color.White.copy(alpha = (baseSheen * strength * 0.9f).coerceAtMost(0.30f)),
            )
        }
    return if (shape != null) {
        background(bodySheen, shape)
    } else {
        drawWithContent {
            drawContent()
            drawRect(bodySheen)
            drawRect(
                brush =
                    Brush.radialGradient(
                        colors =
                            listOf(
                                Color.White.copy(alpha = if (isDark) 0.16f else 0.36f),
                                Color.Transparent,
                            ),
                        center = Offset(size.width * 0.18f, 0f),
                        radius = size.width.coerceAtLeast(1f) * 0.50f,
                    ),
            )
            drawLine(
                color = Color.White.copy(alpha = if (isDark) 0.38f else 0.80f),
                start = Offset(0f, 0.75f),
                end = Offset(size.width, 0.75f),
                strokeWidth = 1.2f,
            )
        }
    }
}
