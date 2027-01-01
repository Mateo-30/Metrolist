/**
 * Metrolist Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package com.metrolist.android.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.captionBar
import androidx.compose.foundation.layout.exclude
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.metrolist.shared.settings.Settings
import com.metrolist.shared.ui.components.LocalLiquidGlassBackdrop
import com.metrolist.shared.ui.components.isLiquidGlassDark
import com.metrolist.shared.ui.components.liquidGlassBorder
import com.metrolist.shared.ui.components.liquidGlassContainerColor
import com.metrolist.shared.ui.components.liquidGlassIntensityFraction
import com.metrolist.shared.ui.components.liquidGlassSurface

private val FloatingBarElementSize = 48.dp
private val FloatingBarElementShadow = 4.dp

/** Modifier that makes any 48dp action (such as the account button) look like a floating circle. */
@Composable
fun Modifier.floatingBarCircle(): Modifier {
    val liquidGlass = Settings.shared.mateopLiquidGlass
    val isDark = isLiquidGlassDark()
    val intensity = liquidGlassIntensityFraction()
    val backdrop = LocalLiquidGlassBackdrop.current
    val useLiveGlass = liquidGlass && backdrop?.isSupported == true
    val rawSurface = MaterialTheme.colorScheme.surfaceContainerHigh
    val color =
        when {
            useLiveGlass -> Color.Transparent
            liquidGlass -> liquidGlassContainerColor(rawSurface, isDark, intensity)
            else -> rawSurface
        }
    val tint = if (useLiveGlass) rawSurface.copy(alpha = (0.14f + intensity * 0.24f).coerceIn(0.10f, 0.42f)) else null
    return this
        .size(FloatingBarElementSize)
        .shadow(if (liquidGlass) 10.dp else FloatingBarElementShadow, CircleShape)
        .background(color, CircleShape)
        .then(
            if (liquidGlass) {
                Modifier
                    .liquidGlassSurface(
                        shape = CircleShape,
                        backdrop = backdrop,
                        isDark = isDark,
                        intensity = intensity,
                        tint = tint,
                    ).border(liquidGlassBorder(isDark), CircleShape)
            } else {
                Modifier
            },
        )
}

/**
 * Icon button used by the top bar. Renders as a plain [IconButton] in the classic top bar,
 * and as a separate floating circle in the floating top bar.
 */
@Composable
fun TopBarIconButton(
    onClick: () -> Unit,
    floating: Boolean,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    if (floating) {
        val liquidGlass = Settings.shared.mateopLiquidGlass
        val isDark = isLiquidGlassDark()
        val intensity = liquidGlassIntensityFraction()
        val backdrop = LocalLiquidGlassBackdrop.current
        val useLiveGlass = liquidGlass && backdrop?.isSupported == true
        val rawSurface = MaterialTheme.colorScheme.surfaceContainerHigh
        val interactionSource = remember { MutableInteractionSource() }
        val container =
            when {
                useLiveGlass -> Color.Transparent
                liquidGlass -> liquidGlassContainerColor(rawSurface, isDark, intensity)
                else -> rawSurface
            }
        val tint = if (useLiveGlass) rawSurface.copy(alpha = (0.14f + intensity * 0.24f).coerceIn(0.10f, 0.42f)) else null
        FilledTonalIconButton(
            onClick = onClick,
            interactionSource = interactionSource,
            modifier =
                modifier
                    .size(FloatingBarElementSize)
                    .shadow(if (liquidGlass) 10.dp else FloatingBarElementShadow, CircleShape)
                    .then(
                        if (liquidGlass) {
                            Modifier
                                .liquidGlassSurface(
                                    shape = CircleShape,
                                    backdrop = backdrop,
                                    isDark = isDark,
                                    intensity = intensity,
                                    tint = tint,
                                    interactionSource = interactionSource,
                                ).border(liquidGlassBorder(isDark), CircleShape)
                        } else {
                            Modifier
                        },
                    ),
            shape = CircleShape,
            colors =
                IconButtonDefaults.filledTonalIconButtonColors(
                    containerColor = container,
                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                ),
            content = content,
        )
    } else {
        IconButton(
            onClick = onClick,
            modifier = modifier,
            shapes = IconButtonDefaults.shapes(),
            content = content,
        )
    }
}

/**
 * Floating top bar: a rounded title pill followed by separate circular action buttons,
 * all floating above the content.
 */
@Composable
fun FloatingTopAppBar(
    title: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    subtitle: @Composable () -> Unit = {},
    actions: @Composable RowScope.() -> Unit,
) {
    val liquidGlass = Settings.shared.mateopLiquidGlass
    val isDark = isLiquidGlassDark()
    val intensity = liquidGlassIntensityFraction()
    val backdrop = LocalLiquidGlassBackdrop.current
    val useLiveGlass = liquidGlass && backdrop?.isSupported == true
    val rawSurface = MaterialTheme.colorScheme.surfaceContainerHigh
    val pillColor =
        when {
            useLiveGlass -> Color.Transparent
            liquidGlass -> liquidGlassContainerColor(rawSurface, isDark, intensity)
            else -> rawSurface
        }
    val tint = if (useLiveGlass) rawSurface.copy(alpha = (0.14f + intensity * 0.24f).coerceIn(0.10f, 0.42f)) else null
    Row(
        modifier =
            modifier
                .fillMaxWidth()
                .windowInsetsPadding(TopAppBarDefaults.windowInsets.exclude(WindowInsets.captionBar))
                .padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Surface(
            modifier = Modifier.weight(1f).height(FloatingBarElementSize),
            shape = CircleShape,
            color = pillColor,
            contentColor = MaterialTheme.colorScheme.onSurface,
            shadowElevation = if (liquidGlass) 10.dp else FloatingBarElementShadow,
            border = if (liquidGlass) liquidGlassBorder(isDark) else null,
        ) {
            Row(
                modifier =
                    Modifier
                        .then(
                            if (liquidGlass) {
                                Modifier.liquidGlassSurface(
                                    shape = CircleShape,
                                    backdrop = backdrop,
                                    isDark = isDark,
                                    intensity = intensity,
                                    tint = tint,
                                )
                            } else {
                                Modifier
                            },
                        ).padding(horizontal = 20.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                title()
                CompositionLocalProvider(LocalContentColor provides MaterialTheme.colorScheme.onSurfaceVariant) {
                    // The pill has a fixed height, so the subtitle takes only the space left after the title.
                    Row(modifier = Modifier.weight(1f, fill = false).padding(start = 8.dp)) { subtitle() }
                }
            }
        }
        actions()
    }
}
