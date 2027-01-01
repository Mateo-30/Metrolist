package com.metrolist.shared.ui.components

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarData
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.metrolist.shared.settings.Settings

@Composable
fun DynamicNotificationPill(
    snackbarData: SnackbarData,
    modifier: Modifier = Modifier,
) {
    val liquidGlass = Settings.shared.mateopLiquidGlass
    val isDark = isLiquidGlassDark()
    val shape = RoundedCornerShape(24.dp)
    Snackbar(
        snackbarData = snackbarData,
        modifier =
            modifier
                .padding(horizontal = 16.dp)
                .widthIn(min = 120.dp, max = 400.dp)
                .wrapContentWidth()
                .then(
                    if (liquidGlass) {
                        Modifier
                            .border(liquidGlassBorder(isDark), shape)
                            .liquidGlassSheen(isDark, shape)
                    } else {
                        Modifier
                    },
                ),
        actionOnNewLine = true,
        shape = shape,
        containerColor =
            if (liquidGlass) {
                liquidGlassContainerColor(MaterialTheme.colorScheme.inverseSurface, isDark)
            } else {
                MaterialTheme.colorScheme.inverseSurface
            },
        contentColor = MaterialTheme.colorScheme.inverseOnSurface,
        actionColor = MaterialTheme.colorScheme.inversePrimary,
    )
}
