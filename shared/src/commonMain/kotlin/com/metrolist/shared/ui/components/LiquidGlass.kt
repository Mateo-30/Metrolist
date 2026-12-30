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

@Composable
fun isLiquidGlassDark(): Boolean = MaterialTheme.colorScheme.surface.luminance() < 0.5f

@Composable
fun liquidGlassContainerColor(
    base: Color = MaterialTheme.colorScheme.surfaceContainerHigh,
    isDark: Boolean = isLiquidGlassDark(),
): Color = base.copy(alpha = if (isDark) 0.56f else 0.58f)

@Composable
fun liquidGlassIndicatorColor(
    base: Color = MaterialTheme.colorScheme.secondaryContainer,
    isDark: Boolean = isLiquidGlassDark(),
): Color = if (isDark) Color.White.copy(alpha = 0.22f) else base.copy(alpha = 0.72f)

@Composable
fun liquidGlassBorder(isDark: Boolean = isLiquidGlassDark()): BorderStroke =
    remember(isDark) {
        BorderStroke(
            width = 1.dp,
            brush =
                Brush.verticalGradient(
                    0f to Color.White.copy(alpha = if (isDark) 0.44f else 0.90f),
                    0.45f to Color.White.copy(alpha = if (isDark) 0.10f else 0.35f),
                    1f to Color.White.copy(alpha = if (isDark) 0.24f else 0.62f),
                ),
        )
    }

@Composable
fun Modifier.liquidGlassSheen(
    isDark: Boolean = isLiquidGlassDark(),
    shape: Shape? = null,
): Modifier {
    val sheen =
        remember(isDark) {
            Brush.verticalGradient(
                0f to Color.White.copy(alpha = if (isDark) 0.18f else 0.56f),
                0.38f to Color.White.copy(alpha = if (isDark) 0.04f else 0.14f),
                1f to Color.Black.copy(alpha = if (isDark) 0.10f else 0.02f),
            )
        }
    return if (shape != null) {
        background(sheen, shape)
    } else {
        drawWithContent {
            drawContent()
            drawRect(sheen)
            drawLine(
                color = Color.White.copy(alpha = if (isDark) 0.28f else 0.68f),
                start = Offset(0f, 0.5f),
                end = Offset(size.width, 0.5f),
                strokeWidth = 1f,
            )
        }
    }
}
