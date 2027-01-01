@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package com.metrolist.shared.ui.navigation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ShortNavigationBarDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.metrolist.shared.settings.Settings
import com.metrolist.shared.ui.components.LocalLiquidGlassBackdrop
import com.metrolist.shared.ui.components.focusOutline
import com.metrolist.shared.ui.components.isLiquidGlassDark
import com.metrolist.shared.ui.components.liquidGlassBorder
import com.metrolist.shared.ui.components.liquidGlassContainerColor
import com.metrolist.shared.ui.components.liquidGlassIndicatorBorder
import com.metrolist.shared.ui.components.liquidGlassIndicatorColor
import com.metrolist.shared.ui.components.liquidGlassIntensityFraction
import com.metrolist.shared.ui.components.liquidGlassSheen
import com.metrolist.shared.ui.components.liquidGlassSurface

val LocalFloatingNavBar = compositionLocalOf { false }

private val FloatingBarHeight = 64.dp
private val FloatingItemHeight = 48.dp
private val FloatingBarShadow = 6.dp

@Composable
internal fun <T> FloatingNavigation(
    items: List<AdaptiveNavigationItem<T>>,
    selectedKey: T?,
    onSelect: (T) -> Unit,
    navigationVisible: Boolean,
    separateKey: T?,
    itemModifier: @Composable (T) -> Modifier,
    onBarHeightChanged: (Dp) -> Unit,
    modifier: Modifier = Modifier,
) {
    val density = LocalDensity.current
    AnimatedVisibility(
        visible = navigationVisible,
        modifier = modifier,
        enter =
            expandVertically(
                animationSpec = spring(dampingRatio = 0.9f, stiffness = 700f),
                expandFrom = Alignment.Bottom,
            ),
        exit =
            shrinkVertically(
                animationSpec = spring(dampingRatio = 0.9f, stiffness = 700f),
                shrinkTowards = Alignment.Bottom,
            ),
    ) {
        FloatingNavigationBar(
            items = items,
            selectedKey = selectedKey,
            onSelect = onSelect,
            separateKey = separateKey,
            itemModifier = itemModifier,
            modifier =
                Modifier.onSizeChanged { size ->
                    onBarHeightChanged(with(density) { size.height.toDp() })
                },
        )
    }
}

@Composable
private fun <T> FloatingNavigationBar(
    items: List<AdaptiveNavigationItem<T>>,
    selectedKey: T?,
    onSelect: (T) -> Unit,
    separateKey: T?,
    itemModifier: @Composable (T) -> Modifier,
    modifier: Modifier = Modifier,
) {
    val pillItems = items.filter { it.key != separateKey }
    val separateItem = items.firstOrNull { it.key == separateKey }
    val liquidGlass = Settings.shared.mateopLiquidGlass
    val isDark = isLiquidGlassDark()
    val intensity = liquidGlassIntensityFraction()
    val backdrop = LocalLiquidGlassBackdrop.current
    val useLiveGlass = liquidGlass && backdrop?.isSupported == true
    val glassBorder = if (liquidGlass) liquidGlassBorder(isDark) else null
    val rawSurface = MaterialTheme.colorScheme.surfaceContainer
    val baseContainerColor =
        when {
            useLiveGlass -> Color.Transparent
            liquidGlass -> liquidGlassContainerColor(rawSurface, isDark, intensity)
            else -> rawSurface
        }
    val glassTint =
        if (useLiveGlass) {
            rawSurface.copy(alpha = (0.14f + intensity * 0.24f).coerceIn(0.10f, 0.42f))
        } else {
            null
        }

    Row(
        modifier =
            modifier
                .wrapContentWidth()
                .windowInsetsPadding(ShortNavigationBarDefaults.windowInsets)
                .padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Surface(
            modifier = Modifier.wrapContentWidth().height(FloatingBarHeight),
            shape = CircleShape,
            color = baseContainerColor,
            contentColor = MaterialTheme.colorScheme.onSurface,
            shadowElevation = if (liquidGlass) 12.dp else FloatingBarShadow,
            border = glassBorder,
        ) {
            Row(
                modifier =
                    Modifier
                        .wrapContentWidth()
                        .then(
                            if (liquidGlass) {
                                Modifier.liquidGlassSurface(
                                    shape = CircleShape,
                                    backdrop = backdrop,
                                    isDark = isDark,
                                    intensity = intensity,
                                    tint = glassTint,
                                )
                            } else {
                                Modifier
                            },
                        ).padding(horizontal = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                pillItems.forEach { item ->
                    FloatingNavigationItem(
                        item = item,
                        selected = item.key == selectedKey,
                        onClick = { onSelect(item.key) },
                        liquidGlass = liquidGlass,
                        isDark = isDark,
                        modifier = itemModifier(item.key),
                    )
                }
            }
        }

        if (separateItem != null) {
            val selected = separateItem.key == selectedKey
            val searchInteraction = remember { MutableInteractionSource() }
            val rawSearchColor =
                if (selected) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceContainer
            val targetContainer =
                when {
                    useLiveGlass -> Color.Transparent
                    liquidGlass && selected -> liquidGlassIndicatorColor(MaterialTheme.colorScheme.secondaryContainer, isDark)
                    liquidGlass -> baseContainerColor
                    else -> rawSearchColor
                }
            val searchTint =
                if (useLiveGlass) {
                    if (selected) {
                        liquidGlassIndicatorColor(MaterialTheme.colorScheme.secondaryContainer, isDark)
                            .copy(alpha = (0.30f + intensity * 0.24f).coerceIn(0.24f, 0.62f))
                    } else {
                        glassTint
                    }
                } else {
                    null
                }
            val container by animateColorAsState(
                targetContainer,
                label = "floatingSearchContainer",
            )
            val content by animateColorAsState(
                if (selected) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onSurface,
                label = "floatingSearchContent",
            )
            Surface(
                onClick = { onSelect(separateItem.key) },
                modifier = Modifier.size(FloatingBarHeight).then(itemModifier(separateItem.key)),
                shape = CircleShape,
                color = container,
                contentColor = content,
                shadowElevation = if (liquidGlass) 12.dp else FloatingBarShadow,
                border = if (liquidGlass && selected) liquidGlassIndicatorBorder(isDark) else glassBorder,
                interactionSource = searchInteraction,
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier =
                        Modifier
                            .fillMaxSize()
                            .then(
                                if (liquidGlass) {
                                    Modifier.liquidGlassSurface(
                                        shape = CircleShape,
                                        backdrop = backdrop,
                                        isDark = isDark,
                                        intensity = intensity,
                                        tint = searchTint,
                                        interactionSource = searchInteraction,
                                    )
                                } else {
                                    Modifier
                                },
                            ),
                ) {
                    Icon(
                        imageVector = if (selected) separateItem.selectedIcon else separateItem.icon,
                        contentDescription = separateItem.label,
                    )
                }
            }
        }
    }
}

@Composable
private fun <T> FloatingNavigationItem(
    item: AdaptiveNavigationItem<T>,
    selected: Boolean,
    onClick: () -> Unit,
    liquidGlass: Boolean,
    isDark: Boolean,
    modifier: Modifier = Modifier,
) {
    val activeIndicator =
        if (liquidGlass) {
            liquidGlassIndicatorColor(MaterialTheme.colorScheme.secondaryContainer, isDark)
        } else {
            MaterialTheme.colorScheme.secondaryContainer
        }
    val indicator by animateColorAsState(
        if (selected) activeIndicator else activeIndicator.copy(alpha = 0f),
        label = "floatingItemIndicator",
    )
    val contentColor by animateColorAsState(
        if (selected) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
        label = "floatingItemContent",
    )
    Row(
        modifier =
            modifier
                .height(FloatingItemHeight)
                .clip(CircleShape)
                .background(indicator)
                .then(
                    if (liquidGlass && selected) {
                        Modifier
                            .border(liquidGlassIndicatorBorder(isDark), CircleShape)
                            .liquidGlassSheen(isDark, CircleShape)
                    } else {
                        Modifier
                    },
                ).focusOutline(CircleShape)
                .selectable(
                    selected = selected,
                    onClick = onClick,
                    role = Role.Tab,
                    interactionSource = remember { MutableInteractionSource() },
                    indication = ripple(),
                ).padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
    ) {
        AnimatedVisibility(
            visible = selected,
            enter = fadeIn() + expandHorizontally(spring(dampingRatio = 0.9f, stiffness = 700f)),
            exit = fadeOut() + shrinkHorizontally(spring(dampingRatio = 0.9f, stiffness = 700f)),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(imageVector = item.selectedIcon, contentDescription = null, tint = contentColor)
                Spacer(Modifier.width(8.dp))
            }
        }
        Text(
            text = item.label,
            color = contentColor,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
