/*
 * Bloodlist Project (C) 2027
 * Powered by Blood 0.0.30 native core (android-arm64 staticlib via C/JNI).
 */

package com.metrolist.shared.blood

expect object BloodCore {
    fun isNativeActive(): Boolean

    fun levenshteinDistance(
        a: String,
        b: String,
    ): Int

    fun levenshteinSimilarity(
        a: String,
        b: String,
    ): Double

    fun jaroWinkler(
        a: String,
        b: String,
    ): Double

    fun fuzzyTokenScore(
        queryTokens: String,
        titleTokens: String,
        threshold: Double = 0.85,
    ): Double

    fun fuzzyRankIndices(
        query: String,
        candidates: List<String>,
        minScore: Double = 0.5,
        maxResults: Int = 20,
    ): IntArray

    fun lrcOffsetMs(text: String): Long

    fun parseTimestampMs(raw: String): Long

    fun combinedLyricsOffsetMs(
        songOffsetMs: Int,
        globalOffsetMs: Int,
    ): Int

    fun shiftTimestampMs(
        timeMs: Long,
        offsetMs: Long,
    ): Long

    fun findCurrentLineIndex(
        lineTimesMs: LongArray,
        positionMs: Long,
        lookAheadMs: Long = 100L,
    ): Int

    fun computeLineEndTime(
        lineTimeMs: Long,
        endTimeMs: Long?,
        wordsEndMs: Long?,
        nextLineTimeMs: Long?,
        finalLineDurationMs: Long?,
    ): Long

    fun wordProgressRatio(
        startSec: Double,
        endSec: Double,
        positionMs: Long,
    ): Double

    fun assignLineAlignments(
        agentCodes: IntArray,
        respectAgentPositioning: Boolean,
        baseAlign: Byte,
    ): ByteArray

    fun playlistTotalDuration(
        durations: LongArray,
        hasMoreSongs: Boolean,
        loadedSongCount: Int,
    ): Long?

    fun validateJson(raw: String): Boolean

    fun stripJsonArrayItem(
        raw: String,
        key: String,
        dropIndex: Int,
    ): String?

    fun extractJsonString(
        raw: String,
        key: String,
    ): String?
}
