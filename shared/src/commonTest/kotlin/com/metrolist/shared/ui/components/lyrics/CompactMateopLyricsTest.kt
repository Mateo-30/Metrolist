package com.metrolist.shared.ui.components.lyrics

import com.metrolist.shared.model.LyricsEntry
import com.metrolist.shared.model.WordTimestamp
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class CompactMateopLyricsTest {
    @Test
    fun compactFragmentsRetainOriginalWordTimingAndSwitchAtGroupBoundary() {
        val words =
            List(5) { index ->
                WordTimestamp("word${index + 1}", 1.0 + index * 0.5, 1.4 + index * 0.5)
            }
        val entries = listOf(LyricsEntry(1_000, "word1 word2 word3 word4 word5", words, endTime = 3_500))

        val fragments = compactFragments(instagramFragments(entries))

        assertEquals(listOf("word1 word2 word3", "word4 word5"), fragments.map { it.text })
        assertEquals(words, fragments.flatMap { it.words })
        assertEquals(0, instagramFragmentIndex(fragments, 2_499))
        assertEquals(1, instagramFragmentIndex(fragments, 2_500))
        assertEquals(-1, instagramFragmentIndex(fragments, 3_500))
    }

    @Test
    fun lineTimingFallbackKeepsInterpolatedWordsInTheOriginalLine() {
        val entries = listOf(LyricsEntry(2_000, "one two three four five six", endTime = 5_000))

        val fragments = compactFragments(instagramFragments(entries))

        assertEquals(listOf(3, 3), fragments.map { it.words.size })
        assertEquals(2_000L, fragments.first().startMs)
        assertEquals(5_000L, fragments.last().endMs)
        assertEquals(fragments.first().endMs, fragments.last().startMs)
        assertTrue(fragments.flatMap { it.words }.all { it.startTime >= 2.0 && it.endTime <= 5.0 })
    }
}
