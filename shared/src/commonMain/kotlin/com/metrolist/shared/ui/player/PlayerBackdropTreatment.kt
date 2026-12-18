package com.metrolist.shared.ui.player

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix

@Immutable
data class PlayerBackdropTreatment(
    val blurRadiusPx: Float,
    val saturation: Float,
    val brightness: Float,
)

val LocalPlayerBackdropTreatment = compositionLocalOf<PlayerBackdropTreatment?> { null }

@Composable
internal fun rememberBackdropColorFilter(
    saturation: Float,
    brightness: Float,
): ColorFilter? =
    remember(saturation, brightness) {
        if (saturation == 1f && brightness == 1f) {
            null
        } else {
            val tone =
                ColorMatrix().apply {
                    setToSaturation(saturation)
                    this *= ColorMatrix().apply { setToScale(brightness, brightness, brightness, 1f) }
                }
            ColorFilter.colorMatrix(tone)
        }
    }
