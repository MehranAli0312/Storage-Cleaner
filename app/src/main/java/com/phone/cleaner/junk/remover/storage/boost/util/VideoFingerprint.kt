package com.phone.cleaner.junk.remover.storage.boost.util

import android.graphics.Bitmap
import android.media.MediaMetadataRetriever
import android.os.Build
import com.phone.cleaner.junk.remover.storage.boost.domain.models.DuplicateGroup
import com.phone.cleaner.junk.remover.storage.boost.domain.models.MediaFile
import kotlin.math.abs
import kotlin.math.max

object VideoFingerprint {

    const val KEYFRAME_COUNT = 8

    private const val FRAME_HAMMING_THRESHOLD = 10
    private const val MATCHED_FRAME_RATIO = 0.7
    private const val DURATION_TOLERANCE_RATIO = 0.15
    private const val MIN_DURATION_TOLERANCE_MS = 700L
    private const val MIN_DURATION_MS = 1_500L
    private const val FIRST_KEYFRAME_POSITION = 0.06
    private const val LAST_KEYFRAME_POSITION = 0.94

    fun fingerprintOf(path: String, durationMs: Long): LongArray? {
        val retriever = MediaMetadataRetriever()
        return try {
            retriever.setDataSource(path)
            val duration = retriever.resolveDuration(durationMs) ?: return null
            if (duration < MIN_DURATION_MS) return null

            LongArray(KEYFRAME_COUNT) { index ->
                val frame = retriever.frameAt(keyframeTimeUs(duration, index)) ?: return null
                try {
                    PerceptualImageHash.hashOf(frame)
                } finally {
                    frame.recycle()
                }
            }
        } catch (_: Exception) {
            null
        } finally {
            runCatching { retriever.release() }
        }
    }

    fun isSimilar(first: LongArray, second: LongArray): Boolean {
        if (first.isEmpty() || first.size != second.size) return false

        var matched = 0
        for (index in first.indices) {
            val distance = PerceptualImageHash.hammingDistance(first[index], second[index])
            if (distance <= FRAME_HAMMING_THRESHOLD) matched++
        }
        return matched.toDouble() / first.size >= MATCHED_FRAME_RATIO
    }

    fun groupSimilar(
        entries: List<Pair<MediaFile, LongArray>>,
        ensureActive: () -> Unit,
    ): List<DuplicateGroup> {
        if (entries.size < 2) return emptyList()

        val sets = DisjointSet(entries.size)
        val byDuration = entries.indices.sortedBy { entries[it].first.durationMs }

        for (position in byDuration.indices) {
            ensureActive()
            val current = byDuration[position]
            val currentDuration = entries[current].first.durationMs

            for (nextPosition in position + 1 until byDuration.size) {
                val other = byDuration[nextPosition]
                val otherDuration = entries[other].first.durationMs
                if (!durationsComparable(currentDuration, otherDuration)) break
                if (sets.find(current) == sets.find(other)) continue
                if (isSimilar(entries[current].second, entries[other].second)) {
                    sets.union(current, other)
                }
            }
        }

        return sets.toDuplicateGroups(entries.map { (file, _) -> file })
    }

    private fun durationsComparable(first: Long, second: Long): Boolean {
        val allowed = max(
            (max(first, second) * DURATION_TOLERANCE_RATIO).toLong(),
            MIN_DURATION_TOLERANCE_MS,
        )
        return abs(first - second) <= allowed
    }

    private fun keyframeTimeUs(durationMs: Long, index: Int): Long {
        val span = LAST_KEYFRAME_POSITION - FIRST_KEYFRAME_POSITION
        val position = FIRST_KEYFRAME_POSITION + span * index / (KEYFRAME_COUNT - 1)
        return (durationMs * position * MICROS_PER_MILLI).toLong()
    }

    private fun MediaMetadataRetriever.resolveDuration(knownDurationMs: Long): Long? {
        if (knownDurationMs > 0L) return knownDurationMs
        return extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLongOrNull()
    }

    private fun MediaMetadataRetriever.frameAt(timeUs: Long): Bitmap? {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            getScaledFrameAtTime(
                timeUs,
                MediaMetadataRetriever.OPTION_CLOSEST_SYNC,
                PerceptualImageHash.DCT_SIZE,
                PerceptualImageHash.DCT_SIZE,
            )
        } else {
            getFrameAtTime(timeUs, MediaMetadataRetriever.OPTION_CLOSEST_SYNC)
        }
    }

    private const val MICROS_PER_MILLI = 1_000L
}
