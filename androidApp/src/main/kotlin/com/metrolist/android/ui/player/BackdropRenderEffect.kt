package com.metrolist.android.ui.player

import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.RenderEffect
import android.graphics.Shader
import android.os.Build
import android.view.View
import androidx.annotation.RequiresApi
import com.metrolist.shared.ui.player.PlayerBackdropTreatment
import java.util.WeakHashMap

private val appliedTreatments = WeakHashMap<View, PlayerBackdropTreatment>()

fun View.applyBackdropTreatment(treatment: PlayerBackdropTreatment?) {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S || appliedTreatments[this] == treatment) return
    if (treatment == null) {
        appliedTreatments.remove(this)
    } else {
        appliedTreatments[this] = treatment
    }
    setRenderEffect(treatment?.let(::backdropEffect))
}

@RequiresApi(Build.VERSION_CODES.S)
private fun backdropEffect(treatment: PlayerBackdropTreatment): RenderEffect? {
    val radius = treatment.blurRadiusPx
    val blur = if (radius > 0f) RenderEffect.createBlurEffect(radius, radius, Shader.TileMode.CLAMP) else null
    if (treatment.saturation == 1f && treatment.brightness == 1f) return blur
    val tone =
        ColorMatrix().apply {
            setSaturation(treatment.saturation)
            postConcat(
                ColorMatrix().apply {
                    setScale(treatment.brightness, treatment.brightness, treatment.brightness, 1f)
                },
            )
        }
    val color = RenderEffect.createColorFilterEffect(ColorMatrixColorFilter(tone))
    return if (blur == null) color else RenderEffect.createChainEffect(color, blur)
}
