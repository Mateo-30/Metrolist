/*
 * Metrolist Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.metrolist.shared.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.dp
import com.metrolist.shared.settings.Settings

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
    // 0% = ultra-clear crystal lens, 100% = strongly frosted tint for maximum legibility.
    val alpha =
        if (isDark) {
            0.22f + (intensity * 0.56f)
        } else {
            0.28f + (intensity * 0.56f)
        }
    return base.copy(alpha = alpha.coerceIn(0.18f, 0.88f))
}

@Composable
fun liquidGlassIndicatorColor(
    base: Color = MaterialTheme.colorScheme.secondaryContainer,
    isDark: Boolean = isLiquidGlassDark(),
): Color = if (isDark) Color.White.copy(alpha = 0.24f) else base.copy(alpha = 0.68f)

@Composable
fun liquidGlassIndicatorBorder(isDark: Boolean = isLiquidGlassDark()): BorderStroke =
    remember(isDark) {
        BorderStroke(
            width = 0.9.dp,
            brush =
                Brush.linearGradient(
                    0f to Color.White.copy(alpha = if (isDark) 0.55f else 0.95f),
                    0.5f to Color.White.copy(alpha = if (isDark) 0.14f else 0.35f),
                    1f to Color.White.copy(alpha = if (isDark) 0.28f else 0.72f),
                ),
        )
    }

@Composable
fun liquidGlassBorder(isDark: Boolean = isLiquidGlassDark()): BorderStroke =
    remember(isDark) {
        BorderStroke(
            width = 1.15.dp,
            brush =
                Brush.linearGradient(
                    0f to Color.White.copy(alpha = if (isDark) 0.58f else 0.96f),
                    0.28f to Color.White.copy(alpha = if (isDark) 0.16f else 0.42f),
                    0.62f to Color(0xFFB8E1FF).copy(alpha = if (isDark) 0.10f else 0.28f),
                    1f to Color.White.copy(alpha = if (isDark) 0.34f else 0.78f),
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
            val strength = 0.65f + (intensity * 0.45f)
            Brush.verticalGradient(
                0f to Color.White.copy(alpha = ((if (isDark) 0.22f else 0.64f) * strength).coerceAtMost(0.76f)),
                0.22f to Color.White.copy(alpha = ((if (isDark) 0.08f else 0.28f) * strength).coerceAtMost(0.40f)),
                0.55f to Color.Transparent,
                0.85f to Color(0xFFA8D8FF).copy(alpha = if (isDark) 0.04f else 0.08f),
                1f to Color.White.copy(alpha = if (isDark) 0.10f else 0.24f),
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
                                Color.White.copy(alpha = if (isDark) 0.18f else 0.42f),
                                Color.Transparent,
                            ),
                        center = Offset(size.width * 0.16f, 0f),
                        radius = size.width.coerceAtLeast(1f) * 0.52f,
                    ),
            )
            drawLine(
                color = Color.White.copy(alpha = if (isDark) 0.36f else 0.78f),
                start = Offset(0f, 0.75f),
                end = Offset(size.width, 0.75f),
                strokeWidth = 1.25f,
            )
        }
    }
}
