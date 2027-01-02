/*
 * Metrolist Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.metrolist.shared.api.lyrics

import com.metrolist.shared.blood.BloodCore
import com.metrolist.shared.model.MlxDocument
import com.metrolist.shared.model.WordTimestamp

internal fun lrcOffsetMs(text: String): Long = BloodCore.lrcOffsetMs(text)

internal fun MlxDocument.withLrcOffset(offsetMs: Long): MlxDocument {
    if (offsetMs == 0L) return this

    fun WordTimestamp.shifted(): WordTimestamp =
        copy(
            startTime = (startTime + offsetMs / 1000.0).coerceAtLeast(0.0),
            endTime = (endTime + offsetMs / 1000.0).coerceAtLeast(0.0),
        )
    return copy(
        lines =
            lines.map { line ->
                if (line.endTime == null && line.words.isNullOrEmpty() && line.time == 0L) {
                    line
                } else {
                    line.copy(
                        time = BloodCore.shiftTimestampMs(line.time, offsetMs),
                        endTime = line.endTime?.let { BloodCore.shiftTimestampMs(it, offsetMs) },
                        words = line.words?.map { it.shifted() },
                        romanizedWords = line.romanizedWords?.map { it.shifted() },
                    )
                }
            },
        songParts =
            songParts.map {
                it.copy(
                    startMs = BloodCore.shiftTimestampMs(it.startMs, offsetMs),
                    endMs = it.endMs?.let { end -> BloodCore.shiftTimestampMs(end, offsetMs) },
                )
            },
    )
}
