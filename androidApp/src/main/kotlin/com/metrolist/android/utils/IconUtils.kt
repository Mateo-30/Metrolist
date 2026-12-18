/**
 * Metrolist Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.metrolist.android.utils

import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.annotation.DrawableRes
import com.metrolist.android.R
import com.metrolist.shared.generated.resources.Res
import com.metrolist.shared.generated.resources.mateop_icon_aurora_espectral
import com.metrolist.shared.generated.resources.mateop_icon_aurum_oscuro
import com.metrolist.shared.generated.resources.mateop_icon_cristal_perla
import com.metrolist.shared.generated.resources.mateop_icon_degradado_electrico
import com.metrolist.shared.generated.resources.mateop_icon_nebulosa_violeta
import com.metrolist.shared.generated.resources.mateop_icon_neon_minimalista
import com.metrolist.shared.generated.resources.mateop_icon_neon_synth
import com.metrolist.shared.generated.resources.mateop_icon_plata_esmerilada
import com.metrolist.shared.generated.resources.mateop_icon_titanio_cepillado
import com.metrolist.shared.settings.Settings
import org.jetbrains.compose.resources.StringResource

enum class AppIcon(
    val aliasName: String,
    val labelRes: StringResource,
    @DrawableRes val previewRes: Int,
) {
    DEGRADADO_ELECTRICO(
        "MainActivityMateopElectricGradient",
        Res.string.mateop_icon_degradado_electrico,
        R.drawable.mateop_icon_degradado_electrico,
    ),
    AURUM_OSCURO("MainActivityMateopDarkAurum", Res.string.mateop_icon_aurum_oscuro, R.drawable.mateop_icon_aurum_oscuro),
    PLATA_ESMERILADA("MainActivityMateopFrostedSilver", Res.string.mateop_icon_plata_esmerilada, R.drawable.mateop_icon_plata_esmerilada),
    NEBULOSA_VIOLETA("MainActivityMateopVioletNebula", Res.string.mateop_icon_nebulosa_violeta, R.drawable.mateop_icon_nebulosa_violeta),
    CRISTAL_PERLA("MainActivityMateopPearlCrystal", Res.string.mateop_icon_cristal_perla, R.drawable.mateop_icon_cristal_perla),
    NEON_SYNTH("MainActivityMateopSynthNeon", Res.string.mateop_icon_neon_synth, R.drawable.mateop_icon_neon_synth),
    AURORA_ESPECTRAL("MainActivityMateopSpectralAurora", Res.string.mateop_icon_aurora_espectral, R.drawable.mateop_icon_aurora_espectral),
    TITANIO_CEPILLADO(
        "MainActivityMateopBrushedTitanium",
        Res.string.mateop_icon_titanio_cepillado,
        R.drawable.mateop_icon_titanio_cepillado,
    ),
    NEON_MINIMALISTA("MainActivityMateopMinimalNeon", Res.string.mateop_icon_neon_minimalista, R.drawable.mateop_icon_neon_minimalista),
    ;

    companion object {
        fun fromPreference(value: String): AppIcon =
            entries.firstOrNull { it.name == value } ?: when (value) {
                "AURUM_DARK" -> AURUM_OSCURO
                "NEURAL_SYNTH" -> NEON_SYNTH
                "PRIDE_SPECTRUM" -> AURORA_ESPECTRAL
                else -> DEGRADADO_ELECTRICO
            }
    }
}

object IconUtils {
    @Synchronized
    fun syncWithPreference(context: Context) {
        val settings = Settings.shared
        val selected = AppIcon.fromPreference(settings.appIcon)
        setIcon(context, selected)
        if (settings.appIcon != selected.name) settings.appIcon = selected.name
    }

    @Synchronized
    fun setIcon(
        context: Context,
        icon: AppIcon,
    ) {
        val manager = context.packageManager
        val flags = PackageManager.DONT_KILL_APP
        val changes =
            (listOf(icon) + AppIcon.entries.filterNot { it == icon }).mapNotNull { candidate ->
                val component = ComponentName(context, "com.metrolist.android.${candidate.aliasName}")
                val current = manager.getComponentEnabledSetting(component)
                val enabled =
                    current == PackageManager.COMPONENT_ENABLED_STATE_ENABLED ||
                        (current == PackageManager.COMPONENT_ENABLED_STATE_DEFAULT && candidate == AppIcon.DEGRADADO_ELECTRICO)
                if (enabled == (candidate == icon)) return@mapNotNull null
                val state =
                    if (candidate ==
                        icon
                    ) {
                        PackageManager.COMPONENT_ENABLED_STATE_ENABLED
                    } else {
                        PackageManager.COMPONENT_ENABLED_STATE_DISABLED
                    }
                component to state
            }
        if (changes.isEmpty()) return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            manager.setComponentEnabledSettings(
                changes.map { (component, state) ->
                    PackageManager.ComponentEnabledSetting(component, state, flags)
                },
            )
        } else {
            changes.forEach { (component, state) -> manager.setComponentEnabledSetting(component, state, flags) }
        }
    }
}
