/*
 * Metrolist Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.metrolist.shared.ui.components

import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp

@Stable
actual class LiquidGlassBackdrop {
    actual val isSupported: Boolean = false
}

actual fun Modifier.liquidGlassBackdropSource(
    backdrop: LiquidGlassBackdrop?,
    enabled: Boolean,
): Modifier = this

@Composable
actual fun Modifier.liquidGlassSurface(
    shape: Shape,
    backdrop: LiquidGlassBackdrop?,
    isDark: Boolean,
    intensity: Float,
    tint: Color?,
    blurRadius: Dp,
    bendScale: Float,
    interactionSource: InteractionSource?,
): Modifier = this.liquidGlassSheen(isDark = isDark, shape = shape, intensity = intensity)

@Composable
actual fun Modifier.liquidGlassShaderLayer(
    shape: Shape,
    isDark: Boolean,
    intensity: Float,
    tint: Color?,
    blurRadiusPx: Float,
    bendScale: Float,
    interactionSource: InteractionSource?,
): Modifier = this.liquidGlassSheen(isDark = isDark, shape = shape, intensity = intensity)
