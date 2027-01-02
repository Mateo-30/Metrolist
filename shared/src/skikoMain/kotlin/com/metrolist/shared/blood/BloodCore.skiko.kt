/*
 * Bloodlist Project (C) 2027
 * Non-Android KMP stub; Bloodlist ships on Android arm64-v8a backed by blood_core staticlib.
 */

package com.metrolist.shared.blood

actual object BloodCore {
    actual fun isNativeActive(): Boolean = false

    actual fun levenshteinDistance(
        a: String,
        b: String,
    ): Int = error("blood_core native library is Android arm64-v8a only")

    actual fun levenshteinSimilarity(
        a: String,
        b: String,
    ): Double = error("blood_core native library is Android arm64-v8a only")

    actual fun jaroWinkler(
        a: String,
        b: String,
    ): Double = error("blood_core native library is Android arm64-v8a only")

    actual fun fuzzyTokenScore(
        queryTokens: String,
        titleTokens: String,
        threshold: Double,
    ): Double = error("blood_core native library is Android arm64-v8a only")

    actual fun fuzzyRankIndices(
        query: String,
        candidates: List<String>,
        minScore: Double,
        maxResults: Int,
    ): IntArray = error("blood_core native library is Android arm64-v8a only")

    actual fun lrcOffsetMs(text: String): Long = error("blood_core native library is Android arm64-v8a only")

    actual fun parseTimestampMs(raw: String): Long = error("blood_core native library is Android arm64-v8a only")

    actual fun combinedLyricsOffsetMs(
        songOffsetMs: Int,
        globalOffsetMs: Int,
    ): Int = error("blood_core native library is Android arm64-v8a only")

    actual fun shiftTimestampMs(
        timeMs: Long,
        offsetMs: Long,
    ): Long = error("blood_core native library is Android arm64-v8a only")

    actual fun findCurrentLineIndex(
        lineTimesMs: LongArray,
        positionMs: Long,
        lookAheadMs: Long,
    ): Int = error("blood_core native library is Android arm64-v8a only")

    actual fun computeLineEndTime(
        lineTimeMs: Long,
        endTimeMs: Long?,
        wordsEndMs: Long?,
        nextLineTimeMs: Long?,
        finalLineDurationMs: Long?,
    ): Long = error("blood_core native library is Android arm64-v8a only")

    actual fun wordProgressRatio(
        startSec: Double,
        endSec: Double,
        positionMs: Long,
    ): Double = error("blood_core native library is Android arm64-v8a only")

    actual fun assignLineAlignments(
        agentCodes: IntArray,
        respectAgentPositioning: Boolean,
        baseAlign: Byte,
    ): ByteArray = error("blood_core native library is Android arm64-v8a only")

    actual fun playlistTotalDuration(
        durations: LongArray,
        hasMoreSongs: Boolean,
        loadedSongCount: Int,
    ): Long? = error("blood_core native library is Android arm64-v8a only")

    actual fun validateJson(raw: String): Boolean = error("blood_core native library is Android arm64-v8a only")

    actual fun stripJsonArrayItem(
        raw: String,
        key: String,
        dropIndex: Int,
    ): String? = error("blood_core native library is Android arm64-v8a only")

    actual fun extractJsonString(
        raw: String,
        key: String,
    ): String? = error("blood_core native library is Android arm64-v8a only")
}
