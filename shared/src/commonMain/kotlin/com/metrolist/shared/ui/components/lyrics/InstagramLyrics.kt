package com.metrolist.shared.ui.components.lyrics

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.metrolist.shared.api.lyrics.LyricsUtils
import com.metrolist.shared.model.LyricsEntry
import com.metrolist.shared.model.WordTimestamp
import com.metrolist.shared.settings.Settings
import com.metrolist.shared.ui.components.lyrics.words.AppleWordAnimation
import com.metrolist.shared.ui.components.lyrics.words.ExpressiveWordAnimation

private val instagramWordSeparator = Regex("\\s+")

internal class InstagramFragment(
    val startMs: Long,
    val endMs: Long,
    val text: String,
    val words: List<WordTimestamp>,
)

internal fun instagramFragments(entries: List<LyricsEntry>): List<InstagramFragment> {
    val lines = entries.filterNot { it.isBackground }.sortedBy { it.time }.distinctBy { it.time }
    return lines.mapIndexedNotNull { index, line ->
        if (line.text.isBlank()) return@mapIndexedNotNull null
        val nextStart = lines.getOrNull(index + 1)?.time
        val timedWords =
            line.words.orEmpty().filter {
                it.text.isNotBlank() && !it.isLineTimed && it.startTime.isFinite() &&
                    it.endTime.isFinite() && it.endTime > it.startTime
            }
        val start = line.time
        val end =
            listOfNotNull(nextStart, line.endTime?.takeIf { it > start }).minOrNull()
                ?: timedWords.lastOrNull()?.let { (it.endTime * 1000).toLong() }?.takeIf { it > start }
                ?: (start + 4000)
        if (end <= start) return@mapIndexedNotNull null
        val words =
            timedWords.ifEmpty {
                val tokens = line.text.trim().split(instagramWordSeparator)
                val total = tokens.sumOf { it.length }
                val revealDuration = (end - start) * 0.86
                var consumed = 0
                tokens.map { token ->
                    val wordStart = start + revealDuration * consumed / total
                    consumed += token.length
                    val wordEnd = start + revealDuration * consumed / total
                    WordTimestamp(token, wordStart / 1000, wordEnd / 1000)
                }
            }
        val text =
            buildString {
                words.forEach { word ->
                    append(word.text)
                    if (word.hasTrailingSpace) append(' ')
                }
            }.trimEnd()
        InstagramFragment(start, end, text, words)
    }
}

internal fun instagramFragmentIndex(
    fragments: List<InstagramFragment>,
    positionMs: Long,
): Int {
    val result = fragments.binarySearchBy(positionMs) { it.startMs }
    val index = if (result >= 0) result else -result - 2
    return index.takeIf { fragments.getOrNull(it)?.let { fragment -> positionMs < fragment.endMs } == true } ?: -1
}

val LocalMateopLyricsClock = staticCompositionLocalOf<State<Long>?> { null }

@Composable
fun CompactMateopLyrics(
    entries: List<LyricsEntry>,
    timingOffsetMs: Int,
    textColor: Color,
    isPlaying: Boolean,
    modifier: Modifier = Modifier,
) {
    val clock = LocalMateopLyricsClock.current ?: return
    if (!remember(entries) { LyricsUtils.hasPlaybackTiming(entries) }) return
    val offset = LyricsUtils.combinedLyricsOffsetMs(timingOffsetMs, Settings.shared.globalLyricsOffsetMs)
    val position =
        remember(clock, offset) {
            derivedStateOf { LyricsUtils.lyricsPositionForOffset(clock.value, offset) }
        }
    InstagramLyrics(entries, position, textColor, 1f, isPlaying, modifier, compact = true)
}

internal fun compactFragments(entries: List<InstagramFragment>): List<InstagramFragment> =
    entries.flatMap { fragment ->
        val groups = fragment.words.chunked(3)
        groups
            .mapIndexed { index, words ->
                val start = if (index == 0) fragment.startMs else (words.first().startTime * 1000).toLong()
                val nextGroup = groups.getOrNull(index + 1)?.first()?.let { (it.startTime * 1000).toLong() }
                val end = minOf(nextGroup ?: fragment.endMs, fragment.endMs)
                InstagramFragment(
                    start,
                    end,
                    buildString {
                        words.forEach { word ->
                            append(word.text)
                            if (word.hasTrailingSpace) append(' ')
                        }
                    }.trimEnd(),
                    words,
                )
            }.filter { it.startMs < it.endMs }
    }

@Composable
internal fun InstagramLyrics(
    entries: List<LyricsEntry>,
    position: State<Long>,
    textColor: Color,
    textSizeMultiplier: Float,
    isPlaying: Boolean,
    modifier: Modifier = Modifier,
    compact: Boolean = false,
) {
    val fragments =
        remember(entries, compact) {
            val full = instagramFragments(entries)
            if (compact) compactFragments(full) else full
        }
    val fragmentIndex by remember(fragments, position) {
        derivedStateOf { instagramFragmentIndex(fragments, position.value) }
    }
    val settings = Settings.shared
    val animated = settings.instagramLyricsAnimations
    val apple = compact || settings.mateopLyricsStyle != "INSTAGRAM"
    val revealWords = compact || settings.mateopLyricsStyle != "APPLE"
    val brightness = (if (compact) settings.mateopMiniLyricsBrightness else settings.mateopLyricsBrightness).coerceIn(0f, 100f) / 100f
    val glow = settings.mateopLyricsGlow.coerceIn(0f, 100f) / 100f
    val motion = (if (compact) settings.mateopMiniLyricsMotion else settings.mateopLyricsMotion).coerceIn(0f, 100f) / 100f
    val lyricColor =
        if (compact) {
            textColor
        } else {
            when (settings.mateopLyricsColor) {
                "WHITE" -> Color.White
                "WARM" -> Color(0xFFFFD38A)
                "ACCENT" -> MaterialTheme.colorScheme.primary
                else -> textColor
            }
        }
    val duration =
        (
            220 /
                (if (compact) settings.mateopMiniLyricsSpeed else settings.instagramLyricsAnimationSpeed).coerceIn(
                    0.5f,
                    2f,
                )
        ).toInt()
    val alignment =
        if (compact) {
            TextAlign.Center
        } else {
            when (settings.lyricsTextPosition.uppercase()) {
                "LEFT" -> TextAlign.Start
                "RIGHT" -> TextAlign.End
                else -> TextAlign.Center
            }
        }
    val placement =
        if (compact) {
            Alignment.Center
        } else {
            when (settings.instagramLyricsVerticalPosition) {
                "TOP" -> Alignment.TopCenter
                "BOTTOM" -> Alignment.BottomCenter
                else -> Alignment.Center
            }
        }
    val baseStyle =
        MaterialTheme.typography.headlineLarge.copy(
            fontWeight = FontWeight(settings.instagramLyricsFontWeight.toInt().coerceIn(100, 900)),
            textAlign = alignment,
            color = lyricColor,
        )
    val textMeasurer = rememberTextMeasurer()
    BoxWithConstraints(
        modifier.fillMaxSize().padding(horizontal = if (compact) 2.dp else 24.dp, vertical = if (compact) 2.dp else 12.dp),
        contentAlignment = placement,
    ) {
        val width = constraints.maxWidth
        val height = constraints.maxHeight
        val maximumSize = if (compact) settings.mateopMiniLyricsSize else (settings.lyricsTextSize * textSizeMultiplier).coerceAtLeast(1f)

        AnimatedContent(
            targetState = fragmentIndex,
            transitionSpec = {
                fadeIn(tween(if (animated) duration else 0)) togetherWith
                    if (animated) fadeOut(tween(duration / 2)) else ExitTransition.None
            },
            label = "instagramLyricsFragment",
            contentAlignment = Alignment.Center,
        ) { index ->
            val fragment = fragments.getOrNull(index)
            if (fragment != null && width > 0 && height > 0) {
                val current = index == fragmentIndex
                val lastPosition = remember(fragment, position) { longArrayOf(fragment.startMs) }
                val positionProvider =
                    remember(position, fragment, current) {
                        {
                            if (current) lastPosition[0] = position.value.coerceIn(fragment.startMs, fragment.endMs - 1)
                            lastPosition[0]
                        }
                    }
                val style =
                    remember(fragment, width, height, maximumSize, baseStyle, textMeasurer) {
                        var low = 1f
                        var high = maximumSize
                        repeat(8) {
                            val size = (low + high) / 2
                            val layout =
                                textMeasurer.measure(
                                    text = fragment.text,
                                    style = baseStyle.copy(fontSize = size.sp, lineHeight = (size * 1.16f).sp),
                                    constraints = Constraints(maxWidth = width, maxHeight = height),
                                )
                            if (layout.hasVisualOverflow) high = size else low = size
                        }
                        baseStyle.copy(fontSize = low.sp, lineHeight = (low * 1.16f).sp)
                    }
                Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    if (animated && apple) {
                        AppleWordAnimation(
                            mainText = fragment.text,
                            words = fragment.words,
                            isActiveLine = true,
                            positionProvider = positionProvider,
                            adjustedEndTimeMs = fragment.endMs,
                            lyricStyle = style,
                            lineColor = { lyricColor },
                            expressiveAccent = lyricColor,
                            isBackground = false,
                            focusedAlpha = { 1f - brightness * 0.55f },
                            alignment = alignment,
                            textMeasurer = textMeasurer,
                            isPlaying = isPlaying && current,
                            prewarmMasks = current && glow > 0f,
                            revealWords = revealWords,
                            motionStrength = motion,
                            glowStrength = glow,
                        )
                    } else if (animated) {
                        ExpressiveWordAnimation(
                            mainText = fragment.text,
                            words = fragment.words,
                            isActiveLine = true,
                            positionProvider = positionProvider,
                            adjustedEndTimeMs = fragment.endMs,
                            lyricStyle = style,
                            lineColor = { lyricColor },
                            expressiveAccent = lyricColor,
                            focusedAlpha = { 1f - brightness * 0.55f },
                            alignment = alignment,
                            textMeasurer = textMeasurer,
                            isPlaying = isPlaying && current,
                            revealWords = true,
                        )
                    } else {
                        val visibleCount by remember(fragment, positionProvider, revealWords) {
                            derivedStateOf {
                                (if (revealWords) fragment.words.indexOfFirst { it.startTime * 1000 > positionProvider() } else -1)
                                    .let { if (it < 0) fragment.words.size else it }
                            }
                        }
                        val visibleText =
                            remember(fragment, visibleCount) {
                                buildString {
                                    fragment.words.take(visibleCount).forEach {
                                        append(it.text)
                                        if (it.hasTrailingSpace) append(' ')
                                    }
                                }.trimEnd()
                            }
                        Text(visibleText, modifier = Modifier.fillMaxWidth(), style = style)
                    }
                }
            }
        }
    }
}
