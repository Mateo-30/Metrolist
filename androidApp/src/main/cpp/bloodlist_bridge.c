#include <jni.h>
#include <stdint.h>
#include <stdlib.h>
#include <string.h>
#include "blood_core.h"

static void release_ro(JNIEnv *env, jbyteArray arr, jbyte *ptr) {
    if (ptr != NULL) {
        (*env)->ReleaseByteArrayElements(env, arr, ptr, JNI_ABORT);
    }
}

JNIEXPORT jint JNICALL
Java_com_metrolist_shared_blood_BloodCoreNative_version(JNIEnv *env, jobject self) {
    (void)env;
    (void)self;
    return (jint)bl_version();
}

JNIEXPORT jint JNICALL
Java_com_metrolist_shared_blood_BloodCoreNative_levenshteinDistance(
    JNIEnv *env, jobject self, jbyteArray a, jbyteArray b
) {
    (void)self;
    jsize al = (*env)->GetArrayLength(env, a);
    jsize bl = (*env)->GetArrayLength(env, b);
    jbyte *ap = al > 0 ? (*env)->GetByteArrayElements(env, a, NULL) : NULL;
    jbyte *bp = bl > 0 ? (*env)->GetByteArrayElements(env, b, NULL) : NULL;
    uint32_t res = bl_levenshtein_distance(
        (const uint8_t *)(al > 0 ? ap : NULL), (size_t)(al > 0 ? al : 0),
        (const uint8_t *)(bl > 0 ? bp : NULL), (size_t)(bl > 0 ? bl : 0)
    );
    release_ro(env, a, ap);
    release_ro(env, b, bp);
    return (jint)res;
}

JNIEXPORT jdouble JNICALL
Java_com_metrolist_shared_blood_BloodCoreNative_levenshteinSimilarity(
    JNIEnv *env, jobject self, jbyteArray a, jbyteArray b
) {
    (void)self;
    jsize al = (*env)->GetArrayLength(env, a);
    jsize bl = (*env)->GetArrayLength(env, b);
    jbyte *ap = al > 0 ? (*env)->GetByteArrayElements(env, a, NULL) : NULL;
    jbyte *bp = bl > 0 ? (*env)->GetByteArrayElements(env, b, NULL) : NULL;
    double res = bl_levenshtein_similarity(
        (const uint8_t *)(al > 0 ? ap : NULL), (size_t)(al > 0 ? al : 0),
        (const uint8_t *)(bl > 0 ? bp : NULL), (size_t)(bl > 0 ? bl : 0)
    );
    release_ro(env, a, ap);
    release_ro(env, b, bp);
    return (jdouble)res;
}

JNIEXPORT jdouble JNICALL
Java_com_metrolist_shared_blood_BloodCoreNative_jaroWinkler(
    JNIEnv *env, jobject self, jbyteArray a, jbyteArray b
) {
    (void)self;
    jsize al = (*env)->GetArrayLength(env, a);
    jsize bl = (*env)->GetArrayLength(env, b);
    jbyte *ap = al > 0 ? (*env)->GetByteArrayElements(env, a, NULL) : NULL;
    jbyte *bp = bl > 0 ? (*env)->GetByteArrayElements(env, b, NULL) : NULL;
    double res = bl_jaro_winkler(
        (const uint8_t *)(al > 0 ? ap : NULL), (size_t)(al > 0 ? al : 0),
        (const uint8_t *)(bl > 0 ? bp : NULL), (size_t)(bl > 0 ? bl : 0)
    );
    release_ro(env, a, ap);
    release_ro(env, b, bp);
    return (jdouble)res;
}

JNIEXPORT jdouble JNICALL
Java_com_metrolist_shared_blood_BloodCoreNative_fuzzyTokenScore(
    JNIEnv *env, jobject self, jbyteArray queryTokens, jbyteArray titleTokens, jdouble threshold
) {
    (void)self;
    jsize ql = (*env)->GetArrayLength(env, queryTokens);
    jsize tl = (*env)->GetArrayLength(env, titleTokens);
    jbyte *qp = ql > 0 ? (*env)->GetByteArrayElements(env, queryTokens, NULL) : NULL;
    jbyte *tp = tl > 0 ? (*env)->GetByteArrayElements(env, titleTokens, NULL) : NULL;
    double res = bl_fuzzy_token_score(
        (const uint8_t *)(ql > 0 ? qp : NULL), (size_t)(ql > 0 ? ql : 0),
        (const uint8_t *)(tl > 0 ? tp : NULL), (size_t)(tl > 0 ? tl : 0),
        (double)threshold
    );
    release_ro(env, queryTokens, qp);
    release_ro(env, titleTokens, tp);
    return (jdouble)res;
}

JNIEXPORT jintArray JNICALL
Java_com_metrolist_shared_blood_BloodCoreNative_fuzzyRankIndices(
    JNIEnv *env, jobject self, jbyteArray query, jbyteArray candidatesNl, jdouble minScore, jint maxResults
) {
    (void)self;
    if (maxResults <= 0) return (*env)->NewIntArray(env, 0);
    jsize ql = (*env)->GetArrayLength(env, query);
    jsize cl = (*env)->GetArrayLength(env, candidatesNl);
    jbyte *qp = ql > 0 ? (*env)->GetByteArrayElements(env, query, NULL) : NULL;
    jbyte *cp = cl > 0 ? (*env)->GetByteArrayElements(env, candidatesNl, NULL) : NULL;
    size_t capBytes = (size_t)maxResults * 4u;
    uint8_t *out = (uint8_t *)malloc(capBytes);
    jintArray result = NULL;
    if (out != NULL) {
        uint32_t count = bl_fuzzy_rank_indices(
            (const uint8_t *)(ql > 0 ? qp : NULL), (size_t)(ql > 0 ? ql : 0),
            (const uint8_t *)(cl > 0 ? cp : NULL), (size_t)(cl > 0 ? cl : 0),
            (double)minScore,
            (uint32_t)maxResults,
            out,
            capBytes
        );
        if ((size_t)count > (size_t)maxResults) count = (uint32_t)maxResults;
        result = (*env)->NewIntArray(env, (jsize)count);
        if (result != NULL && count > 0) {
            (*env)->SetIntArrayRegion(env, result, 0, (jsize)count, (const jint *)out);
        }
        free(out);
    }
    release_ro(env, query, qp);
    release_ro(env, candidatesNl, cp);
    return result != NULL ? result : (*env)->NewIntArray(env, 0);
}

JNIEXPORT jlong JNICALL
Java_com_metrolist_shared_blood_BloodCoreNative_lrcOffsetMs(
    JNIEnv *env, jobject self, jbyteArray text
) {
    (void)self;
    jsize tl = (*env)->GetArrayLength(env, text);
    if (tl <= 0) return 0;
    jbyte *tp = (*env)->GetByteArrayElements(env, text, NULL);
    int64_t res = bl_lrc_offset_ms((const uint8_t *)tp, (size_t)tl);
    release_ro(env, text, tp);
    return (jlong)res;
}

JNIEXPORT jlong JNICALL
Java_com_metrolist_shared_blood_BloodCoreNative_parseTimestampMs(
    JNIEnv *env, jobject self, jbyteArray raw
) {
    (void)self;
    jsize rl = (*env)->GetArrayLength(env, raw);
    if (rl <= 0) return -1;
    jbyte *rp = (*env)->GetByteArrayElements(env, raw, NULL);
    int64_t res = bl_parse_timestamp_ms((const uint8_t *)rp, (size_t)rl);
    release_ro(env, raw, rp);
    return (jlong)res;
}

JNIEXPORT jint JNICALL
Java_com_metrolist_shared_blood_BloodCoreNative_combinedLyricsOffsetMs(
    JNIEnv *env, jobject self, jint songOffsetMs, jint globalOffsetMs
) {
    (void)env;
    (void)self;
    return (jint)bl_combined_lyrics_offset_ms((int32_t)songOffsetMs, (int32_t)globalOffsetMs);
}

JNIEXPORT jlong JNICALL
Java_com_metrolist_shared_blood_BloodCoreNative_shiftTimestampMs(
    JNIEnv *env, jobject self, jlong timeMs, jlong offsetMs
) {
    (void)env;
    (void)self;
    return (jlong)bl_shift_timestamp_ms((int64_t)timeMs, (int64_t)offsetMs);
}

JNIEXPORT jint JNICALL
Java_com_metrolist_shared_blood_BloodCoreNative_findCurrentLineIndex(
    JNIEnv *env, jobject self, jlongArray lineTimesMs, jlong positionMs, jlong lookAheadMs
) {
    (void)self;
    jsize n = (*env)->GetArrayLength(env, lineTimesMs);
    if (n <= 0) return -1;
    jlong *tp = (*env)->GetLongArrayElements(env, lineTimesMs, NULL);
    int32_t res = bl_find_current_line_index(
        (const uint8_t *)tp,
        (size_t)n * 8u,
        (int64_t)positionMs,
        (int64_t)lookAheadMs
    );
    if (tp != NULL) (*env)->ReleaseLongArrayElements(env, lineTimesMs, tp, JNI_ABORT);
    return (jint)res;
}

JNIEXPORT jlong JNICALL
Java_com_metrolist_shared_blood_BloodCoreNative_computeLineEndTime(
    JNIEnv *env, jobject self,
    jlong lineTimeMs,
    jboolean hasEnd, jlong endTimeMs,
    jboolean hasWordsEnd, jlong wordsEndMs,
    jboolean hasNext, jlong nextTimeMs,
    jboolean hasFinalDur, jlong finalDurMs
) {
    (void)env;
    (void)self;
    return (jlong)bl_compute_line_end_time(
        (int64_t)lineTimeMs,
        hasEnd ? 1u : 0u, (int64_t)endTimeMs,
        hasWordsEnd ? 1u : 0u, (int64_t)wordsEndMs,
        hasNext ? 1u : 0u, (int64_t)nextTimeMs,
        hasFinalDur ? 1u : 0u, (int64_t)finalDurMs
    );
}

JNIEXPORT jdouble JNICALL
Java_com_metrolist_shared_blood_BloodCoreNative_wordProgressRatio(
    JNIEnv *env, jobject self, jdouble startSec, jdouble endSec, jlong positionMs
) {
    (void)env;
    (void)self;
    return (jdouble)bl_word_progress_ratio((double)startSec, (double)endSec, (int64_t)positionMs);
}

JNIEXPORT jbyteArray JNICALL
Java_com_metrolist_shared_blood_BloodCoreNative_assignLineAlignments(
    JNIEnv *env, jobject self, jintArray agentCodes, jboolean respectAgentPositioning, jbyte baseAlign
) {
    (void)self;
    jsize n = (*env)->GetArrayLength(env, agentCodes);
    if (n <= 0) return (*env)->NewByteArray(env, 0);
    jint *cp = (*env)->GetIntArrayElements(env, agentCodes, NULL);
    uint8_t *out = (uint8_t *)malloc((size_t)n);
    jbyteArray result = NULL;
    if (cp != NULL && out != NULL) {
        uint32_t written = bl_assign_line_alignments(
            (const uint8_t *)cp,
            (size_t)n * 4u,
            respectAgentPositioning ? 1u : 0u,
            (uint8_t)baseAlign,
            out,
            (size_t)n
        );
        if ((jsize)written > n) written = (uint32_t)n;
        result = (*env)->NewByteArray(env, (jsize)written);
        if (result != NULL && written > 0) {
            (*env)->SetByteArrayRegion(env, result, 0, (jsize)written, (const jbyte *)out);
        }
    }
    free(out);
    if (cp != NULL) (*env)->ReleaseIntArrayElements(env, agentCodes, cp, JNI_ABORT);
    return result != NULL ? result : (*env)->NewByteArray(env, 0);
}

JNIEXPORT jlong JNICALL
Java_com_metrolist_shared_blood_BloodCoreNative_playlistTotalDuration(
    JNIEnv *env, jobject self, jlongArray durations, jboolean hasMore, jlong loadedCount
) {
    (void)self;
    jsize n = (*env)->GetArrayLength(env, durations);
    jlong *dp = n > 0 ? (*env)->GetLongArrayElements(env, durations, NULL) : NULL;
    int64_t res = bl_playlist_total_duration(
        (const uint8_t *)(n > 0 ? dp : NULL),
        (size_t)(n > 0 ? (size_t)n * 8u : 0u),
        hasMore ? 1u : 0u,
        (int64_t)loadedCount
    );
    if (dp != NULL) (*env)->ReleaseLongArrayElements(env, durations, dp, JNI_ABORT);
    return (jlong)res;
}

JNIEXPORT jboolean JNICALL
Java_com_metrolist_shared_blood_BloodCoreNative_validateJson(
    JNIEnv *env, jobject self, jbyteArray raw
) {
    (void)self;
    jsize rl = (*env)->GetArrayLength(env, raw);
    if (rl <= 0) return JNI_FALSE;
    jbyte *rp = (*env)->GetByteArrayElements(env, raw, NULL);
    uint8_t ok = bl_validate_json((const uint8_t *)rp, (size_t)rl);
    release_ro(env, raw, rp);
    return ok != 0 ? JNI_TRUE : JNI_FALSE;
}

JNIEXPORT jbyteArray JNICALL
Java_com_metrolist_shared_blood_BloodCoreNative_stripJsonArrayItem(
    JNIEnv *env, jobject self, jbyteArray raw, jbyteArray key, jint dropIndex
) {
    (void)self;
    if (dropIndex < 0) return NULL;
    jsize rl = (*env)->GetArrayLength(env, raw);
    jsize kl = (*env)->GetArrayLength(env, key);
    if (rl <= 0 || kl <= 0) return NULL;
    jbyte *rp = (*env)->GetByteArrayElements(env, raw, NULL);
    jbyte *kp = (*env)->GetByteArrayElements(env, key, NULL);
    size_t cap = (size_t)rl + 16u;
    uint8_t *out = (uint8_t *)malloc(cap);
    jbyteArray result = NULL;
    if (rp != NULL && kp != NULL && out != NULL) {
        uint32_t made = bl_strip_json_array_item(
            (const uint8_t *)rp, (size_t)rl,
            (const uint8_t *)kp, (size_t)kl,
            (uint32_t)dropIndex,
            out, cap
        );
        if (made > 0 && made <= cap) {
            result = (*env)->NewByteArray(env, (jsize)made);
            if (result != NULL) {
                (*env)->SetByteArrayRegion(env, result, 0, (jsize)made, (const jbyte *)out);
            }
        }
    }
    free(out);
    release_ro(env, raw, rp);
    release_ro(env, key, kp);
    return result;
}

JNIEXPORT jbyteArray JNICALL
Java_com_metrolist_shared_blood_BloodCoreNative_extractJsonString(
    JNIEnv *env, jobject self, jbyteArray raw, jbyteArray key
) {
    (void)self;
    jsize rl = (*env)->GetArrayLength(env, raw);
    jsize kl = (*env)->GetArrayLength(env, key);
    if (rl <= 0 || kl <= 0) return NULL;
    jbyte *rp = (*env)->GetByteArrayElements(env, raw, NULL);
    jbyte *kp = (*env)->GetByteArrayElements(env, key, NULL);
    size_t cap = (size_t)rl + 16u;
    uint8_t *out = (uint8_t *)malloc(cap);
    jbyteArray result = NULL;
    if (rp != NULL && kp != NULL && out != NULL) {
        uint32_t made = bl_extract_json_string(
            (const uint8_t *)rp, (size_t)rl,
            (const uint8_t *)kp, (size_t)kl,
            out, cap
        );
        if (made > 0 && made <= cap) {
            result = (*env)->NewByteArray(env, (jsize)made);
            if (result != NULL) {
                (*env)->SetByteArrayRegion(env, result, 0, (jsize)made, (const jbyte *)out);
            }
        }
    }
    free(out);
    release_ro(env, raw, rp);
    release_ro(env, key, kp);
    return result;
}
