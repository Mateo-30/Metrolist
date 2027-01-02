/*
 * Bloodlist Project (C) 2027
 * Powered by Blood 0.0.30 native core (android-arm64 staticlib via C/JNI).
 */

package com.metrolist.shared.blood

internal object BloodCoreNative {
    val loaded: Boolean =
        runCatching {
            System.loadLibrary("bloodlist_core")
            version() > 0
        }.getOrDefault(false)

    external fun version(): Int

    external fun levenshteinDistance(
        a: ByteArray,
        b: ByteArray,
    ): Int

    external fun levenshteinSimilarity(
        a: ByteArray,
        b: ByteArray,
    ): Double

    external fun jaroWinkler(
        a: ByteArray,
        b: ByteArray,
    ): Double

    external fun fuzzyTokenScore(
        queryTokens: ByteArray,
        titleTokens: ByteArray,
        threshold: Double,
    ): Double

    external fun fuzzyRankIndices(
        query: ByteArray,
        candidatesNl: ByteArray,
        minScore: Double,
        maxResults: Int,
    ): IntArray

    external fun lrcOffsetMs(text: ByteArray): Long

    external fun parseTimestampMs(raw: ByteArray): Long

    external fun combinedLyricsOffsetMs(
        songOffsetMs: Int,
        globalOffsetMs: Int,
    ): Int

    external fun shiftTimestampMs(
        timeMs: Long,
        offsetMs: Long,
    ): Long

    external fun findCurrentLineIndex(
        lineTimesMs: LongArray,
        positionMs: Long,
        lookAheadMs: Long,
    ): Int

    external fun computeLineEndTime(
        lineTimeMs: Long,
        hasEnd: Boolean,
        endTimeMs: Long,
        hasWordsEnd: Boolean,
        wordsEndMs: Long,
        hasNext: Boolean,
        nextTimeMs: Long,
        hasFinalDur: Boolean,
        finalDurMs: Long,
    ): Long

    external fun wordProgressRatio(
        startSec: Double,
        endSec: Double,
        positionMs: Long,
    ): Double

    external fun assignLineAlignments(
        agentCodes: IntArray,
        respectAgentPositioning: Boolean,
        baseAlign: Byte,
    ): ByteArray

    external fun playlistTotalDuration(
        durations: LongArray,
        hasMore: Boolean,
        loadedCount: Long,
    ): Long

    external fun validateJson(raw: ByteArray): Boolean

    external fun stripJsonArrayItem(
        raw: ByteArray,
        key: ByteArray,
        dropIndex: Int,
    ): ByteArray?

    external fun extractJsonString(
        raw: ByteArray,
        key: ByteArray,
    ): ByteArray?
}

actual object BloodCore {
    actual fun isNativeActive(): Boolean = BloodCoreNative.loaded

    actual fun levenshteinDistance(
        a: String,
        b: String,
    ): Int =
        BloodCoreNative.levenshteinDistance(
            a.encodeToByteArray(),
            b.encodeToByteArray(),
        )

    actual fun levenshteinSimilarity(
        a: String,
        b: String,
    ): Double =
        BloodCoreNative.levenshteinSimilarity(
            a.encodeToByteArray(),
            b.encodeToByteArray(),
        )

    actual fun jaroWinkler(
        a: String,
        b: String,
    ): Double =
        BloodCoreNative.jaroWinkler(
            a.encodeToByteArray(),
            b.encodeToByteArray(),
        )

    actual fun fuzzyTokenScore(
        queryTokens: String,
        titleTokens: String,
        threshold: Double,
    ): Double =
        BloodCoreNative.fuzzyTokenScore(
            queryTokens.encodeToByteArray(),
            titleTokens.encodeToByteArray(),
            threshold,
        )

    actual fun fuzzyRankIndices(
        query: String,
        candidates: List<String>,
        minScore: Double,
        maxResults: Int,
    ): IntArray =
        BloodCoreNative.fuzzyRankIndices(
            query.encodeToByteArray(),
            candidates.joinToString("\n").encodeToByteArray(),
            minScore,
            maxResults,
        )

    actual fun lrcOffsetMs(text: String): Long = BloodCoreNative.lrcOffsetMs(text.encodeToByteArray())

    actual fun parseTimestampMs(raw: String): Long = BloodCoreNative.parseTimestampMs(raw.encodeToByteArray())

    actual fun combinedLyricsOffsetMs(
        songOffsetMs: Int,
        globalOffsetMs: Int,
    ): Int = BloodCoreNative.combinedLyricsOffsetMs(songOffsetMs, globalOffsetMs)

    actual fun shiftTimestampMs(
        timeMs: Long,
        offsetMs: Long,
    ): Long = BloodCoreNative.shiftTimestampMs(timeMs, offsetMs)

    actual fun findCurrentLineIndex(
        lineTimesMs: LongArray,
        positionMs: Long,
        lookAheadMs: Long,
    ): Int = BloodCoreNative.findCurrentLineIndex(lineTimesMs, positionMs, lookAheadMs)

    actual fun computeLineEndTime(
        lineTimeMs: Long,
        endTimeMs: Long?,
        wordsEndMs: Long?,
        nextLineTimeMs: Long?,
        finalLineDurationMs: Long?,
    ): Long =
        BloodCoreNative.computeLineEndTime(
            lineTimeMs = lineTimeMs,
            hasEnd = endTimeMs != null,
            endTimeMs = endTimeMs ?: 0L,
            hasWordsEnd = wordsEndMs != null,
            wordsEndMs = wordsEndMs ?: 0L,
            hasNext = nextLineTimeMs != null,
            nextTimeMs = nextLineTimeMs ?: 0L,
            hasFinalDur = finalLineDurationMs != null,
            finalDurMs = finalLineDurationMs ?: 0L,
        )

    actual fun wordProgressRatio(
        startSec: Double,
        endSec: Double,
        positionMs: Long,
    ): Double = BloodCoreNative.wordProgressRatio(startSec, endSec, positionMs)

    actual fun assignLineAlignments(
        agentCodes: IntArray,
        respectAgentPositioning: Boolean,
        baseAlign: Byte,
    ): ByteArray = BloodCoreNative.assignLineAlignments(agentCodes, respectAgentPositioning, baseAlign)

    actual fun playlistTotalDuration(
        durations: LongArray,
        hasMoreSongs: Boolean,
        loadedSongCount: Int,
    ): Long? =
        BloodCoreNative
            .playlistTotalDuration(durations, hasMoreSongs, loadedSongCount.toLong())
            .takeIf { it >= 0L }

    actual fun validateJson(raw: String): Boolean = BloodCoreNative.validateJson(raw.encodeToByteArray())

    actual fun stripJsonArrayItem(
        raw: String,
        key: String,
        dropIndex: Int,
    ): String? =
        BloodCoreNative
            .stripJsonArrayItem(raw.encodeToByteArray(), key.encodeToByteArray(), dropIndex)
            ?.decodeToString()

    actual fun extractJsonString(
        raw: String,
        key: String,
    ): String? =
        BloodCoreNative
            .extractJsonString(raw.encodeToByteArray(), key.encodeToByteArray())
            ?.decodeToString()
}
