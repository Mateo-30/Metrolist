package com.metrolist.shared.api.lyrics

import com.metrolist.shared.model.LyricsEntry
import com.metrolist.shared.ui.components.lyrics.instagramFragmentIndex
import com.metrolist.shared.ui.components.lyrics.instagramFragments
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull

class LrcConversionTest {
    @Test
    fun enhancedLrcRetainsWordTimingThroughMlxConversion() {
        val mlx = assertNotNull(lrcToMlx("[00:01.000]<00:01.000>Hello <00:01.500>world<00:02.000>", null, null))
        val line = LyricsUtils.parseLyrics(mlx).single()
        assertEquals("Hello world", line.text)
        assertEquals(listOf(1.0, 1.5), line.words?.map { it.startTime })
        assertEquals(listOf(1.5, 2.0), line.words?.map { it.endTime })
    }

    @Test
    fun instagramUsesWordTimingAndClearsExplicitGaps() {
        val lyrics = assertNotNull(lrcToMlx("[00:01.000]<00:01.000>Hello <00:01.500>world<00:02.000>", null, null))
        val timed = LyricsUtils.parseLyrics(lyrics).single().copy(endTime = 2000)
        val fragments = instagramFragments(listOf(timed, LyricsEntry(time = 3000, text = "Next line", endTime = 5000)))

        assertEquals(listOf(1.0, 1.5), fragments.first().words.map { it.startTime })
        assertEquals(-1, instagramFragmentIndex(fragments, 999))
        assertEquals(0, instagramFragmentIndex(fragments, 1500))
        assertEquals(-1, instagramFragmentIndex(fragments, 2000))
        assertEquals(1, instagramFragmentIndex(fragments, 3000))
        assertEquals(-1, instagramFragmentIndex(fragments, 5000))
    }

    @Test
    fun instagramInterpolatesLineTimingWithoutRevealingTheWholeLineAtOnce() {
        val fragments =
            instagramFragments(
                listOf(
                    LyricsEntry(time = 1000, text = "One two three"),
                    LyricsEntry(time = 4000, text = "Instrumental", isBackground = true),
                    LyricsEntry(time = 5000, text = "Next"),
                ),
            )

        assertEquals(listOf("One", "two", "three"), fragments.first().words.map { it.text })
        assertEquals(listOf(1000L, 5000L), fragments.map { it.startMs })
        assertEquals(
            1.0,
            fragments
                .first()
                .words
                .first()
                .startTime,
        )
        assertEquals(
            3,
            fragments
                .first()
                .words
                .map { it.startTime }
                .distinct()
                .size,
        )
        assertEquals(
            true,
            fragments
                .first()
                .words
                .last()
                .endTime < 5.0,
        )
        assertEquals(0, instagramFragmentIndex(fragments, 4999))
        assertEquals(1, instagramFragmentIndex(fragments, 5000))
    }

    @Test
    fun expandsWholeSecondAndRepeatedTimestampsInTimeOrder() {
        val mlx = assertNotNull(lrcToMlx("[ar:Artist]\n[00:12][00:03.5]Repeat\n[00:04.25]Next\n[01:00.123]Last", null, null))
        val lines = LyricsUtils.parseLyrics(mlx)
        assertEquals(listOf(3500L, 4250L, 12000L, 60123L), lines.map { it.time })
        assertEquals(listOf("Repeat", "Next", "Repeat", "Last"), lines.map { it.text })
    }
}
