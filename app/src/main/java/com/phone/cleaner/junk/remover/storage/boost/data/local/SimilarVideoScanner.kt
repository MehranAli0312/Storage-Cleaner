package com.phone.cleaner.junk.remover.storage.boost.data.local

import com.phone.cleaner.junk.remover.storage.boost.domain.models.DuplicateGroup
import com.phone.cleaner.junk.remover.storage.boost.domain.models.MediaFile
import com.phone.cleaner.junk.remover.storage.boost.util.VideoFingerprint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.withContext

class SimilarVideoScanner(
    private val fingerprintStore: KeyValueTextStore,
) {

    @OptIn(ExperimentalCoroutinesApi::class)
    private val decodeDispatcher = Dispatchers.IO.limitedParallelism(DECODE_PARALLELISM)

    fun scan(files: List<MediaFile>): Flow<List<DuplicateGroup>> = flow {
        val cachedFingerprints = fingerprintStore.load().mapNotNull { (key, value) ->
            value.toFingerprint()?.let { fingerprint -> key to fingerprint }
        }.toMap()
        val entries = ArrayList<Pair<MediaFile, LongArray>>(files.size)
        val freshFingerprints = HashMap<String, LongArray>(files.size)

        var lastEmittedAt = 0L
        var emittedCount = 0
        var scannedEveryFile = false

        try {
            files.chunked(DECODE_CHUNK_SIZE).forEach { chunk ->
                currentCoroutineContext().ensureActive()

                val fingerprinted = coroutineScope {
                    chunk.map { file ->
                        async(decodeDispatcher) { file to fingerprintOf(file, cachedFingerprints) }
                    }.awaitAll()
                }

                fingerprinted.forEach { (file, fingerprint) ->
                    if (fingerprint == null) return@forEach
                    entries += file to fingerprint
                    freshFingerprints[cacheKey(file)] = fingerprint
                }

                val now = System.currentTimeMillis()
                if (entries.size > emittedCount && now - lastEmittedAt >= EMIT_INTERVAL_MS) {
                    lastEmittedAt = now
                    emittedCount = entries.size
                    emit(groupSimilar(entries))
                }
            }

            scannedEveryFile = true
            emit(groupSimilar(entries))
        } finally {
            withContext(NonCancellable) {
                val toStore = if (scannedEveryFile) {
                    freshFingerprints
                } else {
                    cachedFingerprints + freshFingerprints
                }
                if (toStore.keys != cachedFingerprints.keys) {
                    fingerprintStore.save(toStore.mapValues { (_, value) -> value.toStoredValue() })
                }
            }
        }
    }.flowOn(Dispatchers.IO)

    private suspend fun groupSimilar(
        entries: List<Pair<MediaFile, LongArray>>,
    ): List<DuplicateGroup> {
        val context = currentCoroutineContext()
        return VideoFingerprint.groupSimilar(entries.toList()) { context.ensureActive() }
    }

    private fun fingerprintOf(
        file: MediaFile,
        cachedFingerprints: Map<String, LongArray>,
    ): LongArray? = cachedFingerprints[cacheKey(file)]
        ?: VideoFingerprint.fingerprintOf(file.path, file.durationMs)

    private fun cacheKey(file: MediaFile): String =
        "${file.sizeInBytes}|${file.dateModified}|${file.path}"

    private fun String.toFingerprint(): LongArray? {
        val values = split(VALUE_SEPARATOR).mapNotNull { it.toLongOrNull() }
        return values.toLongArray().takeIf { values.size == VideoFingerprint.KEYFRAME_COUNT }
    }

    private fun LongArray.toStoredValue(): String = joinToString(VALUE_SEPARATOR)

    private companion object {

        const val DECODE_PARALLELISM = 2

        const val DECODE_CHUNK_SIZE = 12

        const val EMIT_INTERVAL_MS = 3_000L

        const val VALUE_SEPARATOR = ","
    }
}
