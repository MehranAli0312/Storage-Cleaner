package com.phone.cleaner.junk.remover.storage.boost.data.local

import com.phone.cleaner.junk.remover.storage.boost.domain.models.DuplicateGroup
import com.phone.cleaner.junk.remover.storage.boost.domain.models.MediaFile
import com.phone.cleaner.junk.remover.storage.boost.util.PerceptualImageHash
import com.phone.cleaner.junk.remover.storage.boost.util.PerceptualImageHash.perceptualHash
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
import java.io.File

class SimilarImageScanner(
    private val perceptualHashStore: KeyValueTextStore,
) {

    @OptIn(ExperimentalCoroutinesApi::class)
    private val decodeDispatcher = Dispatchers.IO.limitedParallelism(DECODE_PARALLELISM)

    fun scan(files: List<MediaFile>): Flow<List<DuplicateGroup>> = flow {
        val cachedHashes = perceptualHashStore.load().mapNotNull { (key, value) ->
            value.toLongOrNull()?.let { hash -> key to hash }
        }.toMap()
        val entries = ArrayList<Pair<MediaFile, Long>>(files.size)
        val freshHashes = HashMap<String, Long>(files.size)

        var lastEmittedAt = 0L
        var emittedCount = 0
        var scannedEveryFile = false

        try {
            files.chunked(DECODE_CHUNK_SIZE).forEach { chunk ->
                currentCoroutineContext().ensureActive()

                val hashed = coroutineScope {
                    chunk.map { file ->
                        async(decodeDispatcher) { file to hashOf(file, cachedHashes) }
                    }.awaitAll()
                }

                hashed.forEach { (file, hash) ->
                    if (hash == null) return@forEach
                    entries += file to hash
                    freshHashes[cacheKey(file)] = hash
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
                val toStore = if (scannedEveryFile) freshHashes else cachedHashes + freshHashes
                if (toStore != cachedHashes) {
                    perceptualHashStore.save(toStore.mapValues { (_, hash) -> hash.toString() })
                }
            }
        }
    }.flowOn(Dispatchers.IO)

    private suspend fun groupSimilar(
        entries: List<Pair<MediaFile, Long>>,
    ): List<DuplicateGroup> {
        val context = currentCoroutineContext()
        return PerceptualImageHash.groupSimilar(entries.toList()) { context.ensureActive() }
    }

    private fun hashOf(file: MediaFile, cachedHashes: Map<String, Long>): Long? =
        cachedHashes[cacheKey(file)] ?: File(file.path).perceptualHash()

    private fun cacheKey(file: MediaFile): String =
        "${file.sizeInBytes}|${file.dateModified}|${file.path}"

    private companion object {

        const val DECODE_PARALLELISM = 3

        const val DECODE_CHUNK_SIZE = 64

        const val EMIT_INTERVAL_MS = 1_500L
    }
}
