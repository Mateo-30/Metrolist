/*
 * Metrolist Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

@file:OptIn(
    ExperimentalMaterial3Api::class,
    ExperimentalMaterial3ExpressiveApi::class,
)
@file:Suppress("FunctionName", "ktlint:standard:no-wildcard-imports")

package com.metrolist.shared.ui.settings

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.metrolist.shared.api.lyrics.AiProviderPresets
import com.metrolist.shared.generated.resources.*
import com.metrolist.shared.generated.resources.mateop_animation_speed
import com.metrolist.shared.generated.resources.mateop_automatic_lyrics
import com.metrolist.shared.generated.resources.mateop_backdrop_artwork
import com.metrolist.shared.generated.resources.mateop_backdrop_auto
import com.metrolist.shared.generated.resources.mateop_backdrop_blur
import com.metrolist.shared.generated.resources.mateop_backdrop_brightness
import com.metrolist.shared.generated.resources.mateop_backdrop_darkness
import com.metrolist.shared.generated.resources.mateop_backdrop_opacity
import com.metrolist.shared.generated.resources.mateop_backdrop_original
import com.metrolist.shared.generated.resources.mateop_backdrop_saturation
import com.metrolist.shared.generated.resources.mateop_backdrop_type
import com.metrolist.shared.generated.resources.mateop_backdrop_video
import com.metrolist.shared.generated.resources.mateop_blur_enabled
import com.metrolist.shared.generated.resources.mateop_brightness
import com.metrolist.shared.generated.resources.mateop_central_style
import com.metrolist.shared.generated.resources.mateop_color
import com.metrolist.shared.generated.resources.mateop_color_accent
import com.metrolist.shared.generated.resources.mateop_color_auto
import com.metrolist.shared.generated.resources.mateop_color_warm
import com.metrolist.shared.generated.resources.mateop_color_white
import com.metrolist.shared.generated.resources.mateop_font_weight
import com.metrolist.shared.generated.resources.mateop_glow
import com.metrolist.shared.generated.resources.mateop_hybrid_style
import com.metrolist.shared.generated.resources.mateop_instagram_style
import com.metrolist.shared.generated.resources.mateop_lyrics_animations
import com.metrolist.shared.generated.resources.mateop_motion
import com.metrolist.shared.generated.resources.mateop_position_bottom
import com.metrolist.shared.generated.resources.mateop_position_center
import com.metrolist.shared.generated.resources.mateop_position_top
import com.metrolist.shared.generated.resources.mateop_vertical_placement
import com.metrolist.shared.generated.resources.mateop_video_blur
import com.metrolist.shared.generated.resources.reset
import com.metrolist.shared.repository.LyricsRepository
import com.metrolist.shared.settings.LyricsTextSizeRange
import com.metrolist.shared.settings.PlayerBackgroundStyle
import com.metrolist.shared.settings.Settings
import com.metrolist.shared.ui.components.lyrics.LyricsOffsetEditor
import com.metrolist.shared.ui.icons.MetrolistIcons
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource
import org.koin.mp.KoinPlatform
import kotlin.math.roundToInt

private fun isDirectLyricsTranslationProvider(provider: String): Boolean = provider == "DeepL (keyless)" || provider == "Google Translate"

@Composable
internal fun SettingsUiRegistryBuilder.registerLyricsSettings(host: SharedSettingsHost) {
    val settings = Settings.shared
    val lyricsPositionChoices =
        listOf(
            SettingsChoice("LEFT", stringResource(Res.string.lyrics_text_position_left)),
            SettingsChoice("CENTER", stringResource(Res.string.lyrics_text_position_center)),
            SettingsChoice("RIGHT", stringResource(Res.string.lyrics_text_position_right)),
        )
    val lyricsAnimationChoices =
        listOf(
            SettingsChoice("Apple", stringResource(Res.string.apple_music_style)),
            SettingsChoice("Braccato", stringResource(Res.string.braccato_style)),
            SettingsChoice("Instagram", stringResource(Res.string.mateop_instagram_style)),
            SettingsChoice("Expressive", stringResource(Res.string.expressive_style)),
            SettingsChoice("Simple", stringResource(Res.string.simple_style)),
            SettingsChoice("None", stringResource(Res.string.none)),
        )
    if (SettingsPageId.MATEOP30 in host.availablePages) {
        page(
            id = SettingsPageId.MATEOP30,
            title = "mateop30",
            subtitle = stringResource(Res.string.mateop_settings_summary),
            icon = MetrolistIcons.Outlined.Settings,
            tone = SettingsTone.GREEN,
        ) {
            val icons = host.hostChoices[SettingsHostChoice.APP_ICON].orEmpty()
            host.onAppIconClick?.let { openSelector ->
                group("appIcon", stringResource(Res.string.appearance_app_icon)) {
                    action(
                        id = "appIcon",
                        title = stringResource(Res.string.mateop_choose_app_icon),
                        valueLabel = icons.firstOrNull { it.id == settings.appIcon }?.label ?: icons.firstOrNull()?.label,
                        choices = icons,
                        onClick = openSelector,
                    )
                }
            }
            registerMateopControls(lyricsPositionChoices)
        }
    }
    page(
        id = SettingsPageId.LYRICS,
        title = stringResource(Res.string.lyrics_settings_title),
        subtitle = stringResource(Res.string.settings_lyrics_description),
        icon = MetrolistIcons.Outlined.Lyrics,
        tone = SettingsTone.ROSE,
    ) {
        if (SettingsPageId.MATEOP30 !in host.availablePages) {
            registerMateopControls(lyricsPositionChoices)
        }
        group("alignment", stringResource(Res.string.lyrics_alignment)) {
            choice(
                id = "activeLyricsPosition",
                title = stringResource(Res.string.active_lyrics_alignment),
                valueLabel = lyricsPositionChoices.firstOrNull { it.id == settings.activeLyricsTextPosition.uppercase() }?.label,
                choices = lyricsPositionChoices,
                selectedChoiceId = settings.activeLyricsTextPosition.uppercase(),
            ) { settings.activeLyricsTextPosition = it }
            switch(
                id = "respectAgentPositioning",
                title = stringResource(Res.string.lyrics_respect_agent_positioning),
                description = stringResource(Res.string.lyrics_respect_agent_positioning_desc),
                checked = settings.respectAgentPositioning,
            ) { settings.respectAgentPositioning = it }
        }
        group("behavior", stringResource(Res.string.lyrics_behavior)) {
            switch(
                id = "preferWordSyncedLyrics",
                title = stringResource(Res.string.prefer_word_synced_lyrics),
                description = stringResource(Res.string.prefer_word_synced_lyrics_description),
                checked = settings.preferWordSyncedLyrics,
            ) { settings.preferWordSyncedLyrics = it }
            custom(
                id = "globalLyricsOffset",
                title = stringResource(Res.string.global_lyrics_offset),
                description = stringResource(Res.string.global_lyrics_offset_description),
            ) { onSettingValueChanged ->
                Column(Modifier.fillMaxWidth().padding(start = 16.dp, end = 8.dp, top = 8.dp, bottom = 16.dp)) {
                    LyricsOffsetEditor(
                        offsetMs = settings.globalLyricsOffsetMs,
                        onOffsetChange = {
                            settings.globalLyricsOffsetMs = it
                            onSettingValueChanged()
                        },
                        onDone = null,
                        title = stringResource(Res.string.global_lyrics_offset),
                    )
                    Text(
                        text = stringResource(Res.string.global_lyrics_offset_description),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(end = 8.dp),
                    )
                }
            }
            switch(
                id = "lyricsClickToSeek",
                title = stringResource(Res.string.lyrics_change_on_tap),
                description = stringResource(Res.string.lyrics_change_on_tap_desc),
                checked = settings.lyricsClickToSeek,
            ) { settings.lyricsClickToSeek = it }
            switch(
                id = "lyricsAutoScroll",
                title = stringResource(Res.string.lyrics_auto_scroll),
                description = stringResource(Res.string.lyrics_auto_scroll_desc),
                checked = settings.lyricsAutoScroll,
            ) { settings.lyricsAutoScroll = it }
            switch(
                id = "showLyricsOnPlayer",
                title = stringResource(Res.string.lyrics_show_on_player),
                description = stringResource(Res.string.lyrics_show_on_player_desc),
                checked = settings.showLyricsOnPlayer,
            ) { settings.showLyricsOnPlayer = it }
            // The desktop player has its own layout and does not place the line by this setting.
            if (host.platform != SettingsPlatform.DESKTOP) {
                switch(
                    id = "activeLyricsAboveArtwork",
                    title = stringResource(Res.string.lyrics_active_line_above_artwork),
                    description = stringResource(Res.string.lyrics_active_line_above_artwork_desc),
                    checked = settings.activeLyricsAboveArtwork,
                    enabled = settings.showLyricsOnPlayer,
                ) { settings.activeLyricsAboveArtwork = it }
            }
            switch(
                id = "hideStatusBar",
                title = stringResource(Res.string.lyrics_hide_status_bar_fullscreen),
                description = stringResource(Res.string.lyrics_hide_status_bar_fullscreen_desc),
                checked = settings.lyricsHideStatusBarInFullscreen,
            ) { settings.lyricsHideStatusBarInFullscreen = it }
        }
        group("display", stringResource(Res.string.lyrics_display)) {
            val colorChoices =
                listOf(
                    SettingsChoice("Theme", stringResource(Res.string.lyrics_color_follow_theme)),
                    SettingsChoice("Neutral", stringResource(Res.string.theme_palette_neutral)),
                )
            val colorChoice = if (settings.lyricsNeutralColor) "Neutral" else "Theme"
            choice(
                id = "lyricsColor",
                title = stringResource(Res.string.lyrics_text_color),
                valueLabel = colorChoices.first { it.id == colorChoice }.label,
                choices = colorChoices,
                selectedChoiceId = colorChoice,
            ) { settings.lyricsNeutralColor = it == "Neutral" }
            choice(
                id = "lyricsAnimation",
                title = stringResource(Res.string.lyrics_animation_style),
                valueLabel = lyricsAnimationChoices.firstOrNull { it.id == settings.lyricsAnimationStyle }?.label,
                choices = lyricsAnimationChoices,
                selectedChoiceId = settings.lyricsAnimationStyle,
            ) { settings.lyricsAnimationStyle = it }
            switch(
                id = "lyricsAlwaysShowBackgroundLines",
                title = stringResource(Res.string.lyrics_always_show_background_lines),
                description = stringResource(Res.string.lyrics_always_show_background_lines_description),
                checked = settings.lyricsAlwaysShowBackgroundLines,
            ) { settings.lyricsAlwaysShowBackgroundLines = it }
            inlineSlider(
                id = "lyricsLineSpacing",
                title = stringResource(Res.string.lyrics_line_spacing),
                valueLabel = "${(settings.lyricsLineSpacing * 10).roundToInt() / 10f}x",
                value = settings.lyricsLineSpacing,
                defaultValue = settings.defaultValue(settings::lyricsLineSpacing),
                range = 1f..2.5f,
                steps = 14,
            ) { settings.lyricsLineSpacing = (it * 10).roundToInt() / 10f }
            inlineSlider(
                id = "subtitleTextSize",
                title = stringResource(Res.string.subtitle_text_size),
                valueLabel = settings.subtitleTextSize.roundToInt().toString(),
                value = settings.subtitleTextSize,
                defaultValue = settings.defaultValue(settings::subtitleTextSize),
                range = 10f..40f,
                steps = 29,
            ) { settings.subtitleTextSize = it.roundToInt().toFloat() }
        }
        group("accessibility", stringResource(Res.string.lyrics_accessibility)) {
            switch(
                id = "lyricsActiveByRealTiming",
                title = stringResource(Res.string.lyrics_active_by_real_timing),
                description = stringResource(Res.string.lyrics_active_by_real_timing_description),
                checked = settings.lyricsActiveByRealTiming,
            ) { settings.lyricsActiveByRealTiming = it }
            switch(
                id = "lyricsProgressiveBlur",
                title = stringResource(Res.string.lyrics_progressive_blur),
                description = stringResource(Res.string.lyrics_progressive_blur_description),
                checked = settings.lyricsProgressiveBlur,
            ) { settings.lyricsProgressiveBlur = it }
            if (settings.playerBackgroundStyle == PlayerBackgroundStyle.LIQUID) {
                switch(
                    id = "lyricsPlusLighter",
                    title = stringResource(Res.string.lyrics_plus_lighter),
                    description = stringResource(Res.string.lyrics_plus_lighter_desc),
                    checked = settings.lyricsPlusLighter,
                ) { settings.lyricsPlusLighter = it }
            }
        }
        group("lyricsAdvanced", stringResource(Res.string.lyrics_settings_title)) {
            if (SettingsPageId.LYRICS_SOURCES in host.availablePages) {
                navigation(
                    "sources",
                    stringResource(Res.string.lyrics_source_preference),
                    SettingsPageId.LYRICS_SOURCES,
                    description = stringResource(Res.string.settings_lyrics_sources_overview),
                )
            }
            if (SettingsPageId.LYRICS_AI_TRANSLATION in host.availablePages) {
                navigation(
                    "aiTranslation",
                    stringResource(Res.string.settings_ai_lyrics_translation),
                    SettingsPageId.LYRICS_AI_TRANSLATION,
                    description = stringResource(Res.string.settings_lyrics_translation_overview),
                )
            }
            if (SettingsPageId.LYRICS_ROMANIZATION in host.availablePages) {
                navigation(
                    "romanization",
                    stringResource(Res.string.lyrics_romanize_title),
                    SettingsPageId.LYRICS_ROMANIZATION,
                    description = stringResource(Res.string.settings_lyrics_romanization_overview),
                )
            }
        }
    }

    if (SettingsPageId.LYRICS_SOURCES in host.availablePages) {
        page(
            id = SettingsPageId.LYRICS_SOURCES,
            title = stringResource(Res.string.lyrics_source_preference),
            subtitle = stringResource(Res.string.settings_lyrics_sources_overview),
            icon = MetrolistIcons.Outlined.Lyrics,
            tone = SettingsTone.ROSE,
        ) {
            group(
                id = "providers",
                title = stringResource(Res.string.lyrics_source_preference),
                description = stringResource(Res.string.drag_to_reorder),
            ) {
                custom(
                    id = "providerOrder",
                    title = stringResource(Res.string.lyrics_source_preference),
                ) {
                    LyricsProviderOrderSetting()
                }
            }
            val scope = rememberCoroutineScope()
            val lyricsRepository = remember { KoinPlatform.getKoin().get<LyricsRepository>() }
            group("fetchedLyrics", stringResource(Res.string.fetched_lyrics)) {
                action(
                    id = "clearFetchedLyrics",
                    title = stringResource(Res.string.clear_fetched_lyrics),
                    description = stringResource(Res.string.clear_fetched_lyrics_description),
                    confirmationMessage = stringResource(Res.string.clear_fetched_lyrics_confirm),
                ) { scope.launch { lyricsRepository.clearFetchedLyrics() } }
            }
        }
    }

    if (SettingsPageId.LYRICS_AI_TRANSLATION in host.availablePages) {
        val preset = AiProviderPresets.find(settings.lyricsAiProvider) ?: AiProviderPresets.all.first()
        val provider = preset.id
        val directProvider = isDirectLyricsTranslationProvider(provider)
        val oauthConnected = preset.supportsOAuth && settings.lyricsOpenRouterOAuthKey.isNotBlank()
        val connectionTestState = rememberAiLyricsConnectionTestState(provider)
        val activationChoices =
            listOf(
                SettingsChoice("Automatic", stringResource(Res.string.automatic)),
                SettingsChoice("Manual", stringResource(Res.string.manual)),
            )
        val translationModeChoices =
            listOf(
                SettingsChoice("Literal", stringResource(Res.string.ai_translation_mode_literal)),
                SettingsChoice("Transcribed", stringResource(Res.string.ai_translation_mode_transcribed)),
            )
        val targetLanguageChoices = host.hostChoices[SettingsHostChoice.LYRICS_TARGET_LANGUAGE].orEmpty()
        val formalityChoices =
            listOf(
                SettingsChoice("default", stringResource(Res.string.ai_deepl_formality_default)),
                SettingsChoice("prefer_more", stringResource(Res.string.ai_deepl_formality_more)),
                SettingsChoice("prefer_less", stringResource(Res.string.ai_deepl_formality_less)),
            )
        customPage(
            id = SettingsPageId.LYRICS_AI_SETUP,
            title = stringResource(Res.string.ai_setup_title),
            subtitle = stringResource(Res.string.ai_setup_description),
            icon = MetrolistIcons.Outlined.Translate,
            tone = SettingsTone.ROSE,
        )
        page(
            id = SettingsPageId.LYRICS_AI_TRANSLATION,
            title = stringResource(Res.string.settings_ai_lyrics_translation),
            subtitle = stringResource(Res.string.settings_lyrics_translation_overview),
            icon = MetrolistIcons.Outlined.Translate,
            tone = SettingsTone.ROSE,
        ) {
            group("setup", stringResource(Res.string.ai_setup_title)) {
                navigation(
                    "aiSetup",
                    stringResource(Res.string.ai_setup_title),
                    SettingsPageId.LYRICS_AI_SETUP,
                    description = stringResource(Res.string.ai_setup_description),
                )
            }
            group("runtime", stringResource(Res.string.ai_runtime)) {
                switch(
                    id = "translationEnabled",
                    title = stringResource(Res.string.ai_translation_enable),
                    description = stringResource(Res.string.ai_translation_enable_description),
                    checked = settings.lyricsAiTranslationEnabled,
                ) { settings.lyricsAiTranslationEnabled = it }
                choice(
                    id = "activationMode",
                    title = stringResource(Res.string.ai_translation_trigger),
                    description =
                        stringResource(
                            if (settings.lyricsAiActivationMode == "Manual") {
                                Res.string.ai_translation_trigger_manual_description
                            } else {
                                Res.string.ai_translation_trigger_automatic_description
                            },
                        ),
                    valueLabel = activationChoices.firstOrNull { it.id == settings.lyricsAiActivationMode }?.label,
                    choices = activationChoices,
                    selectedChoiceId = settings.lyricsAiActivationMode,
                ) { settings.lyricsAiActivationMode = it }
                choice(
                    id = "translationMode",
                    title = stringResource(Res.string.mode),
                    valueLabel = translationModeChoices.firstOrNull { it.id == settings.lyricsAiTranslationMode }?.label,
                    choices = translationModeChoices,
                    selectedChoiceId = settings.lyricsAiTranslationMode,
                    enabled = !directProvider,
                    description = stringResource(Res.string.settings_translation_mode_summary),
                ) { settings.lyricsAiTranslationMode = it }
                if (targetLanguageChoices.isNotEmpty()) {
                    choice(
                        id = "targetLanguage",
                        title = stringResource(Res.string.ai_target_language),
                        valueLabel = targetLanguageChoices.firstOrNull { it.id == settings.lyricsAiTargetLanguage }?.label,
                        choices = targetLanguageChoices,
                        selectedChoiceId = settings.lyricsAiTargetLanguage,
                    ) { settings.lyricsAiTargetLanguage = it }
                }
            }
            group("provider", stringResource(Res.string.ai_provider)) {
                custom(
                    id = "provider",
                    title = stringResource(Res.string.ai_provider),
                    description = stringResource(Res.string.settings_translation_provider_summary),
                ) { onSettingValueChanged ->
                    AiProviderPicker(preset) { selected ->
                        settings.setLyricsAiApiKey(provider, settings.lyricsAiApiKeyFor(provider))
                        settings.lyricsAiProvider = selected.id
                        if (selected.id != "OpenRouter") settings.lyricsOpenRouterOAuthSession = ""
                        if (selected.endpoint.isNotBlank()) settings.lyricsAiBaseUrl = selected.endpoint
                        settings.lyricsAiModel = selected.defaultModel
                        if (isDirectLyricsTranslationProvider(selected.id)) settings.lyricsAiTranslationMode = "Literal"
                        onSettingValueChanged()
                    }
                }
            }
            if (!directProvider) {
                group("connection", stringResource(Res.string.ai_connection)) {
                    if (provider == "OpenRouter") {
                        custom(id = "openRouterSignIn", title = stringResource(Res.string.openrouter_sign_in_title)) {
                            OpenRouterAuthSetting()
                        }
                    }
                    val apiKey = if (provider == "DeepL") settings.lyricsDeepLApiKey else settings.lyricsAiApiKeyFor(provider)
                    text(
                        id = "apiKey",
                        title = stringResource(if (provider == "DeepL") Res.string.deepl_api_key else Res.string.ai_api_key_label),
                        description =
                            if (oauthConnected) {
                                stringResource(Res.string.ai_openrouter_oauth_active)
                            } else {
                                stringResource(
                                    when {
                                        apiKey.isNotBlank() -> Res.string.configured
                                        preset.keyless -> Res.string.ai_api_key_optional
                                        else -> Res.string.required
                                    },
                                )
                            },
                        value = apiKey,
                        enabled = !oauthConnected,
                        secret = true,
                    ) {
                        if (provider == "DeepL") {
                            settings.lyricsDeepLApiKey = it
                        } else {
                            settings.setLyricsAiApiKey(provider, it)
                        }
                    }
                    if (preset.editableEndpoint) {
                        text(
                            id = "baseUrl",
                            title = stringResource(Res.string.ai_base_url),
                            description = settings.lyricsAiBaseUrl,
                            value = settings.lyricsAiBaseUrl,
                            placeholder = preset.endpoint,
                        ) { settings.lyricsAiBaseUrl = it }
                    }
                    if (provider == "DeepL") {
                        choice(
                            id = "deepLFormality",
                            title = stringResource(Res.string.ai_deepl_formality),
                            valueLabel = formalityChoices.firstOrNull { it.id == settings.lyricsDeepLFormality }?.label,
                            choices = formalityChoices,
                            selectedChoiceId = settings.lyricsDeepLFormality,
                            description = stringResource(Res.string.settings_translation_formality_summary),
                        ) { settings.lyricsDeepLFormality = it }
                    }
                }
            }
            if (preset.isAi && !directProvider) {
                val apiKey = settings.lyricsAiApiKeyFor(provider)
                val modelsReady = oauthConnected || apiKey.isNotBlank() || preset.publicModelList || preset.keyless
                val (modelKey, modelUrl) = settings.lyricsAiCredentials(provider)
                val freeOnly = preset.keyless && modelKey.isBlank()
                group("models", stringResource(Res.string.ai_models)) {
                    custom(
                        id = "translationModel",
                        title = stringResource(Res.string.ai_translation_model),
                        enabled = modelsReady,
                        description = stringResource(Res.string.settings_translation_model_summary),
                    ) {
                        AiModelPicker(
                            title = stringResource(Res.string.ai_translation_model),
                            description = stringResource(Res.string.settings_translation_model_summary),
                            preset = preset,
                            model = settings.lyricsAiModel,
                            apiKey = modelKey,
                            baseUrl = modelUrl,
                            allowBlank = false,
                            freeOnly = freeOnly,
                            enabled = modelsReady,
                        ) { settings.lyricsAiModel = it }
                    }
                }
            }
            group(
                id = "prompt",
                title = stringResource(Res.string.ai_prompt),
                description = stringResource(Res.string.ai_prompt_line_count_description),
            ) {
                text(
                    id = "systemPrompt",
                    title = stringResource(Res.string.ai_system_prompt_label),
                    description =
                        stringResource(
                            if (settings.lyricsAiSystemPrompt.isBlank()) Res.string.ai_default_json_array_prompt else Res.string.configured,
                        ),
                    value = settings.lyricsAiSystemPrompt,
                    enabled =
                        preset.isAi && !directProvider &&
                            (
                                oauthConnected ||
                                    settings.lyricsAiApiKeyFor(provider).isNotBlank() ||
                                    preset.publicModelList ||
                                    preset.keyless
                            ),
                    multiline = true,
                ) { settings.lyricsAiSystemPrompt = it }
            }
            if (!directProvider) {
                group("connectionTest", stringResource(Res.string.ai_test_connection)) {
                    custom(id = "aiConnectionTest", title = stringResource(Res.string.ai_test_connection)) {
                        AiLyricsConnectionTestSetting(provider, oauthConnected, connectionTestState)
                    }
                }
            }
        }
    }

    if (SettingsPageId.LYRICS_ROMANIZATION in host.availablePages) {
        val romanizationLanguages = parseRomanizationLanguages(settings.lyricsRomanizeLanguages)
        page(
            id = SettingsPageId.LYRICS_ROMANIZATION,
            title = stringResource(Res.string.lyrics_romanize_title),
            subtitle = stringResource(Res.string.settings_lyrics_romanization_overview),
            icon = MetrolistIcons.Outlined.Translate,
            tone = SettingsTone.ROSE,
        ) {
            group("display", stringResource(Res.string.lyrics_romanization_display)) {
                val largerTextChoices =
                    listOf(
                        SettingsChoice("lyrics", stringResource(Res.string.lyrics)),
                        SettingsChoice("romanization", stringResource(Res.string.lyrics_romanize_title)),
                    )
                val romanizeAsMain = settings.isLyricsRomanizationActive && settings.lyricsRomanizeAsMain
                val largerTextChoiceId = if (romanizeAsMain) "romanization" else "lyrics"
                choice(
                    id = "romanizationLargerText",
                    title = stringResource(Res.string.lyrics_romanization_larger_text),
                    description = stringResource(Res.string.lyrics_romanization_larger_text_description),
                    valueLabel = largerTextChoices.first { it.id == largerTextChoiceId }.label,
                    choices = largerTextChoices,
                    selectedChoiceId = largerTextChoiceId,
                ) { selected ->
                    val useRomanization = selected == "romanization"
                    settings.lyricsRomanizeAsMain = useRomanization
                    if (useRomanization) {
                        settings.lyricsRomanizationEnabled = true
                    }
                }
                if (romanizeAsMain) {
                    switch(
                        id = "showSecondaryLyrics",
                        title = stringResource(Res.string.lyrics_romanization_show_original),
                        description = stringResource(Res.string.lyrics_romanization_show_original_description),
                        checked = settings.lyricsShowOriginalLyrics,
                    ) { settings.lyricsShowOriginalLyrics = it }
                } else {
                    switch(
                        id = "showSecondaryLyrics",
                        title = stringResource(Res.string.lyrics_romanization_show_romanization),
                        description = stringResource(Res.string.lyrics_romanization_show_romanization_description),
                        checked = settings.lyricsRomanizationEnabled,
                    ) { settings.lyricsRomanizationEnabled = it }
                }
                switch(
                    id = "syllableRomanization",
                    title = stringResource(Res.string.lyrics_romanization_syllable_title),
                    description = stringResource(Res.string.lyrics_romanization_syllable_description),
                    checked = settings.lyricsSyllableRomanizationEnabled,
                ) { settings.lyricsSyllableRomanizationEnabled = it }
                switch(
                    id = "cyrillicPerLine",
                    title = stringResource(Res.string.lyrics_romanization_detect_cyrillic_per_line),
                    description = stringResource(Res.string.lyrics_romanization_detect_cyrillic_per_line_description),
                    checked = settings.lyricsRomanizeCyrillicByLine,
                ) { settings.lyricsRomanizeCyrillicByLine = it }
            }
            group(
                id = "languages",
                title = stringResource(Res.string.languages),
                description = stringResource(Res.string.lyrics_romanization_languages_description),
            ) {
                romanizationLanguages.forEach { (language, checked) ->
                    switch(
                        id = "romanize:$language",
                        title = romanizationLanguageLabel(language),
                        checked = checked,
                    ) { enabled ->
                        settings.lyricsRomanizeLanguages =
                            romanizationLanguages
                                .toMutableMap()
                                .apply { this[language] = enabled }
                                .entries
                                .joinToString(",") { (name, selected) -> "$name:$selected" }
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsPageRegistryBuilder.registerMateopControls(lyricsPositionChoices: List<SettingsChoice>) {
    val settings = Settings.shared
    group("mateopStyle", stringResource(Res.string.mateop_style_group)) {
        switch(
            id = "mateopLiquidGlass",
            title = stringResource(Res.string.mateop_liquid_glass),
            description = stringResource(Res.string.mateop_liquid_glass_description),
            checked = settings.mateopLiquidGlass,
        ) { settings.mateopLiquidGlass = it }
        slider(
            id = "mateopLiquidGlassIntensity",
            title = stringResource(Res.string.mateop_liquid_glass_intensity),
            value = settings.mateopLiquidGlassIntensity,
            valueLabel = mateopPercent(settings.mateopLiquidGlassIntensity.roundToInt()),
            valueFormatter = { mateopPercent(it.roundToInt()) },
            range = 0f..100f,
            steps = 99,
            enabled = settings.mateopLiquidGlass,
        ) { settings.mateopLiquidGlassIntensity = it.roundToInt().toFloat() }
    }
    group("mateopMainLyrics", stringResource(Res.string.mateop_main_player)) {
        switch(
            id = "mateopPlayerLyrics",
            title = stringResource(Res.string.mateop_automatic_lyrics),
            checked = settings.mateopPlayerLyrics,
        ) { settings.mateopPlayerLyrics = it }
        choice(
            id = "mateopLyricsStyle",
            title = stringResource(Res.string.mateop_central_style),
            choices =
                listOf(
                    SettingsChoice("INSTAGRAM", stringResource(Res.string.mateop_instagram_style)),
                    SettingsChoice("APPLE", stringResource(Res.string.apple_music_style)),
                    SettingsChoice("HYBRID", stringResource(Res.string.mateop_hybrid_style)),
                ),
            selectedChoiceId = settings.mateopLyricsStyle,
        ) { settings.mateopLyricsStyle = it }
        choice(
            id = "mateopLyricsColor",
            title = stringResource(Res.string.mateop_color),
            choices =
                listOf(
                    SettingsChoice("AUTO", stringResource(Res.string.mateop_color_auto)),
                    SettingsChoice("WHITE", stringResource(Res.string.mateop_color_white)),
                    SettingsChoice("WARM", stringResource(Res.string.mateop_color_warm)),
                    SettingsChoice("ACCENT", stringResource(Res.string.mateop_color_accent)),
                ),
            selectedChoiceId = settings.mateopLyricsColor,
        ) { settings.mateopLyricsColor = it }
        slider(
            id = "mateopLyricsBrightness",
            title = stringResource(Res.string.mateop_brightness),
            value = settings.mateopLyricsBrightness,
            valueLabel = mateopPercent(settings.mateopLyricsBrightness.roundToInt()),
            valueFormatter = { mateopPercent(it.roundToInt()) },
            range = 0f..100f,
            steps = 19,
            enabled = settings.mateopLyricsStyle != "INSTAGRAM",
        ) { settings.mateopLyricsBrightness = it }
        slider(
            id = "mateopLyricsGlow",
            title = stringResource(Res.string.mateop_glow),
            value = settings.mateopLyricsGlow,
            valueLabel = mateopPercent(settings.mateopLyricsGlow.roundToInt()),
            valueFormatter = { mateopPercent(it.roundToInt()) },
            range = 0f..100f,
            steps = 19,
            enabled = settings.mateopLyricsStyle != "INSTAGRAM",
        ) { settings.mateopLyricsGlow = it }
        slider(
            id = "mateopLyricsMotion",
            title = stringResource(Res.string.mateop_motion),
            value = settings.mateopLyricsMotion,
            valueLabel = mateopPercent(settings.mateopLyricsMotion.roundToInt()),
            valueFormatter = { mateopPercent(it.roundToInt()) },
            range = 0f..100f,
            steps = 19,
            enabled = settings.mateopLyricsStyle != "INSTAGRAM",
        ) { settings.mateopLyricsMotion = it }
        choice(
            id = "lyricsPosition",
            title = stringResource(Res.string.lyrics_alignment),
            valueLabel = lyricsPositionChoices.firstOrNull { it.id == settings.lyricsTextPosition.uppercase() }?.label,
            choices = lyricsPositionChoices,
            selectedChoiceId = settings.lyricsTextPosition.uppercase(),
        ) { settings.lyricsTextPosition = it }
        inlineSlider(
            id = "lyricsTextSize",
            title = stringResource(Res.string.lyrics_text_size),
            valueLabel = stringResource(Res.string.settings_number_sp, settings.lyricsTextSize.roundToInt()),
            value = settings.lyricsTextSize,
            defaultValue = settings.defaultValue(settings::lyricsTextSize),
            range = LyricsTextSizeRange,
            steps = 29,
        ) { settings.lyricsTextSize = it.roundToInt().toFloat() }
        val verticalChoices =
            listOf(
                SettingsChoice("TOP", stringResource(Res.string.mateop_position_top)),
                SettingsChoice("CENTER", stringResource(Res.string.mateop_position_center)),
                SettingsChoice("BOTTOM", stringResource(Res.string.mateop_position_bottom)),
            )
        choice(
            id = "instagramLyricsVerticalPosition",
            title = stringResource(Res.string.mateop_vertical_placement),
            choices = verticalChoices,
            selectedChoiceId = settings.instagramLyricsVerticalPosition,
        ) { settings.instagramLyricsVerticalPosition = it }
        slider(
            id = "instagramLyricsFontWeight",
            title = stringResource(Res.string.mateop_font_weight),
            value = settings.instagramLyricsFontWeight,
            range = 100f..900f,
            steps = 7,
        ) { settings.instagramLyricsFontWeight = it }
        switch(
            id = "instagramLyricsAnimations",
            title = stringResource(Res.string.mateop_lyrics_animations),
            checked = settings.instagramLyricsAnimations,
        ) { settings.instagramLyricsAnimations = it }
        slider(
            id = "instagramLyricsAnimationSpeed",
            title = stringResource(Res.string.mateop_animation_speed),
            value = settings.instagramLyricsAnimationSpeed,
            valueLabel = stringResource(Res.string.playback_speed_value, settings.instagramLyricsAnimationSpeed),
            valueFormatter = { stringResource(Res.string.playback_speed_value, it) },
            range = 0.5f..2f,
            steps = 5,
            enabled = settings.instagramLyricsAnimations,
        ) { settings.instagramLyricsAnimationSpeed = it }
    }
    group("mateopBackdrop", stringResource(Res.string.mateop_background_group)) {
        val backdropChoices =
            listOf(
                SettingsChoice("ORIGINAL", stringResource(Res.string.mateop_backdrop_original)),
                SettingsChoice("ARTWORK", stringResource(Res.string.mateop_backdrop_artwork)),
                SettingsChoice("VIDEO", stringResource(Res.string.mateop_backdrop_video)),
                SettingsChoice("AUTO", stringResource(Res.string.mateop_backdrop_auto)),
            )
        choice(
            id = "lyricsBackdropMode",
            title = stringResource(Res.string.mateop_backdrop_type),
            choices = backdropChoices,
            selectedChoiceId = settings.lyricsBackdropMode,
        ) { settings.lyricsBackdropMode = it }
    }
    group("mateopArtworkBackdrop", stringResource(Res.string.mateop_artwork_background_group)) {
        switch(
            id = "lyricsBackdropBlurEnabled",
            title = stringResource(Res.string.mateop_blur_enabled),
            checked = settings.lyricsBackdropBlurEnabled,
        ) { settings.lyricsBackdropBlurEnabled = it }
        slider(
            id = "lyricsBackdropBlur",
            title = stringResource(Res.string.mateop_backdrop_blur),
            value = settings.lyricsBackdropBlur,
            valueLabel = mateopPercent(settings.lyricsBackdropBlur.roundToInt()),
            valueFormatter = { mateopPercent(it.roundToInt()) },
            range = 0f..100f,
            steps = 99,
            enabled = settings.lyricsBackdropBlurEnabled,
        ) { settings.lyricsBackdropBlur = it.roundToInt().toFloat() }
        slider(
            id = "lyricsBackdropSaturation",
            title = stringResource(Res.string.mateop_backdrop_saturation),
            value = settings.lyricsBackdropSaturation,
            valueLabel = mateopPercent(settings.lyricsBackdropSaturation.roundToInt()),
            valueFormatter = { mateopPercent(it.roundToInt()) },
            range = 0f..150f,
            steps = 29,
        ) { settings.lyricsBackdropSaturation = it }
        slider(
            id = "lyricsBackdropBrightness",
            title = stringResource(Res.string.mateop_backdrop_brightness),
            value = settings.lyricsBackdropBrightness,
            valueLabel = mateopPercent(settings.lyricsBackdropBrightness.roundToInt()),
            valueFormatter = { mateopPercent(it.roundToInt()) },
            range = 0f..150f,
            steps = 29,
        ) { settings.lyricsBackdropBrightness = it }
        slider(
            id = "lyricsBackdropDarkness",
            title = stringResource(Res.string.mateop_backdrop_darkness),
            value = settings.lyricsBackdropDarkness,
            valueLabel = mateopPercent(settings.lyricsBackdropDarkness.roundToInt()),
            valueFormatter = { mateopPercent(it.roundToInt()) },
            range = 0f..100f,
            steps = 19,
        ) { settings.lyricsBackdropDarkness = it }
        slider(
            id = "lyricsBackdropOpacity",
            title = stringResource(Res.string.mateop_backdrop_opacity),
            value = settings.lyricsBackdropOpacity,
            valueLabel = mateopPercent(settings.lyricsBackdropOpacity.roundToInt()),
            valueFormatter = { mateopPercent(it.roundToInt()) },
            range = 0f..100f,
            steps = 19,
        ) { settings.lyricsBackdropOpacity = it }
    }
    group("mateopVideoBackdrop", stringResource(Res.string.mateop_video_background_group)) {
        switch(
            id = "lyricsBackdropVideoBlurEnabled",
            title = stringResource(Res.string.mateop_video_blur_enabled),
            checked = settings.lyricsBackdropVideoBlurEnabled,
        ) { settings.lyricsBackdropVideoBlurEnabled = it }
        slider(
            id = "lyricsBackdropVideoBlur",
            title = stringResource(Res.string.mateop_video_blur),
            value = settings.lyricsBackdropVideoBlur,
            valueLabel = mateopPercent(settings.lyricsBackdropVideoBlur.roundToInt()),
            valueFormatter = { mateopPercent(it.roundToInt()) },
            range = 0f..100f,
            steps = 99,
            enabled = settings.lyricsBackdropVideoBlurEnabled,
        ) { settings.lyricsBackdropVideoBlur = it.roundToInt().toFloat() }
        slider(
            id = "lyricsBackdropVideoSaturation",
            title = stringResource(Res.string.mateop_video_saturation),
            value = settings.lyricsBackdropVideoSaturation,
            valueLabel = mateopPercent(settings.lyricsBackdropVideoSaturation.roundToInt()),
            valueFormatter = { mateopPercent(it.roundToInt()) },
            range = 0f..150f,
            steps = 29,
        ) { settings.lyricsBackdropVideoSaturation = it }
        slider(
            id = "lyricsBackdropVideoBrightness",
            title = stringResource(Res.string.mateop_video_brightness),
            value = settings.lyricsBackdropVideoBrightness,
            valueLabel = mateopPercent(settings.lyricsBackdropVideoBrightness.roundToInt()),
            valueFormatter = { mateopPercent(it.roundToInt()) },
            range = 0f..150f,
            steps = 29,
        ) { settings.lyricsBackdropVideoBrightness = it }
        slider(
            id = "lyricsBackdropVideoDarkness",
            title = stringResource(Res.string.mateop_video_darkness),
            value = settings.lyricsBackdropVideoDarkness,
            valueLabel = mateopPercent(settings.lyricsBackdropVideoDarkness.roundToInt()),
            valueFormatter = { mateopPercent(it.roundToInt()) },
            range = 0f..100f,
            steps = 19,
        ) { settings.lyricsBackdropVideoDarkness = it }
        slider(
            id = "lyricsBackdropVideoOpacity",
            title = stringResource(Res.string.mateop_video_opacity),
            value = settings.lyricsBackdropVideoOpacity,
            valueLabel = mateopPercent(settings.lyricsBackdropVideoOpacity.roundToInt()),
            valueFormatter = { mateopPercent(it.roundToInt()) },
            range = 0f..100f,
            steps = 19,
        ) { settings.lyricsBackdropVideoOpacity = it }
    }
    group("mateopMini", stringResource(Res.string.mateop_mini_group)) {
        switch(
            id = "mateopMiniLyrics",
            title = stringResource(Res.string.mateop_mini_lyrics),
            checked = settings.mateopMiniLyrics,
        ) { settings.mateopMiniLyrics = it }
        slider(
            id = "mateopMiniLyricsSize",
            title = stringResource(Res.string.mateop_mini_lyrics_size),
            value = settings.mateopMiniLyricsSize,
            valueLabel = stringResource(Res.string.settings_number_sp, settings.mateopMiniLyricsSize.roundToInt()),
            valueFormatter = { stringResource(Res.string.settings_number_sp, it.roundToInt()) },
            range = 10f..17f,
            steps = 6,
            enabled = settings.mateopMiniLyrics,
        ) { settings.mateopMiniLyricsSize = it }
        slider(
            id = "mateopMiniLyricsBrightness",
            title = stringResource(Res.string.mateop_mini_lyrics_brightness),
            value = settings.mateopMiniLyricsBrightness,
            valueLabel = mateopPercent(settings.mateopMiniLyricsBrightness.roundToInt()),
            valueFormatter = { mateopPercent(it.roundToInt()) },
            range = 0f..100f,
            steps = 19,
            enabled = settings.mateopMiniLyrics,
        ) { settings.mateopMiniLyricsBrightness = it }
        slider(
            id = "mateopMiniLyricsMotion",
            title = stringResource(Res.string.mateop_mini_lyrics_motion),
            value = settings.mateopMiniLyricsMotion,
            valueLabel = mateopPercent(settings.mateopMiniLyricsMotion.roundToInt()),
            valueFormatter = { mateopPercent(it.roundToInt()) },
            range = 0f..100f,
            steps = 19,
            enabled = settings.mateopMiniLyrics,
        ) { settings.mateopMiniLyricsMotion = it }
        slider(
            id = "mateopMiniLyricsSpeed",
            title = stringResource(Res.string.mateop_mini_lyrics_speed),
            value = settings.mateopMiniLyricsSpeed,
            valueLabel = stringResource(Res.string.playback_speed_value, settings.mateopMiniLyricsSpeed),
            valueFormatter = { stringResource(Res.string.playback_speed_value, it) },
            range = 0.5f..2f,
            steps = 5,
            enabled = settings.mateopMiniLyrics,
        ) { settings.mateopMiniLyricsSpeed = it }
    }
    group("mateopReset", stringResource(Res.string.mateop_reset_group)) {
        action(id = "resetMateopLyrics", title = stringResource(Res.string.reset)) {
            settings.mateopMiniLyrics = settings.defaultValue(settings::mateopMiniLyrics)
            settings.mateopMiniLyricsSize = settings.defaultValue(settings::mateopMiniLyricsSize)
            settings.mateopMiniLyricsBrightness = settings.defaultValue(settings::mateopMiniLyricsBrightness)
            settings.mateopMiniLyricsMotion = settings.defaultValue(settings::mateopMiniLyricsMotion)
            settings.mateopMiniLyricsSpeed = settings.defaultValue(settings::mateopMiniLyricsSpeed)
            settings.mateopPlayerLyrics = settings.defaultValue(settings::mateopPlayerLyrics)
            settings.mateopLiquidGlass = settings.defaultValue(settings::mateopLiquidGlass)
            settings.mateopLiquidGlassIntensity = settings.defaultValue(settings::mateopLiquidGlassIntensity)
            settings.mateopLyricsStyle = settings.defaultValue(settings::mateopLyricsStyle)
            settings.mateopLyricsColor = settings.defaultValue(settings::mateopLyricsColor)
            settings.mateopLyricsBrightness = settings.defaultValue(settings::mateopLyricsBrightness)
            settings.mateopLyricsGlow = settings.defaultValue(settings::mateopLyricsGlow)
            settings.mateopLyricsMotion = settings.defaultValue(settings::mateopLyricsMotion)
            settings.instagramLyricsAnimations = settings.defaultValue(settings::instagramLyricsAnimations)
            settings.instagramLyricsAnimationSpeed = settings.defaultValue(settings::instagramLyricsAnimationSpeed)
            settings.instagramLyricsVerticalPosition = settings.defaultValue(settings::instagramLyricsVerticalPosition)
            settings.instagramLyricsFontWeight = settings.defaultValue(settings::instagramLyricsFontWeight)
            settings.lyricsBackdropMode = settings.defaultValue(settings::lyricsBackdropMode)
            settings.lyricsBackdropBlurEnabled = settings.defaultValue(settings::lyricsBackdropBlurEnabled)
            settings.lyricsBackdropBlur = settings.defaultValue(settings::lyricsBackdropBlur)
            settings.lyricsBackdropSaturation = settings.defaultValue(settings::lyricsBackdropSaturation)
            settings.lyricsBackdropBrightness = settings.defaultValue(settings::lyricsBackdropBrightness)
            settings.lyricsBackdropDarkness = settings.defaultValue(settings::lyricsBackdropDarkness)
            settings.lyricsBackdropOpacity = settings.defaultValue(settings::lyricsBackdropOpacity)
            settings.lyricsBackdropVideoBlurEnabled = settings.defaultValue(settings::lyricsBackdropVideoBlurEnabled)
            settings.lyricsBackdropVideoBlur = settings.defaultValue(settings::lyricsBackdropVideoBlur)
            settings.lyricsBackdropVideoSaturation = settings.defaultValue(settings::lyricsBackdropVideoSaturation)
            settings.lyricsBackdropVideoBrightness = settings.defaultValue(settings::lyricsBackdropVideoBrightness)
            settings.lyricsBackdropVideoDarkness = settings.defaultValue(settings::lyricsBackdropVideoDarkness)
            settings.lyricsBackdropVideoOpacity = settings.defaultValue(settings::lyricsBackdropVideoOpacity)
            settings.lyricsTextSize = settings.defaultValue(settings::lyricsTextSize)
            settings.lyricsTextPosition = settings.defaultValue(settings::lyricsTextPosition)
        }
    }
}

@Composable
private fun mateopPercent(value: Int): String = "$value${stringResource(Res.string.percent_symbol)}"
