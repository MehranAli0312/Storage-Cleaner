package com.phone.cleaner.junk.remover.storage.boost.data.local

import com.phone.cleaner.junk.remover.storage.boost.domain.models.DuplicateGroup
import com.phone.cleaner.junk.remover.storage.boost.domain.models.MediaFile
import com.phone.cleaner.junk.remover.storage.boost.util.BlurImageDetector
import com.phone.cleaner.junk.remover.storage.boost.util.BlurImageDetector.sharpnessScore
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

class BlurImageScanner(
    private val sharpnessStore: KeyValueTextStore,
) {

    @OptIn(ExperimentalCoroutinesApi::class)
    private val decodeDispatcher = Dispatchers.IO.limitedParallelism(DECODE_PARALLELISM)

    fun scan(files: List<MediaFile>): Flow<List<DuplicateGroup>> = flow {
        val cachedScores = sharpnessStore.load().mapNotNull { (key, value) ->
            value.toDoubleOrNull()?.let { score -> key to score }
        }.toMap()
        val blurred = ArrayList<MediaFile>()
        val freshScores = HashMap<String, Double>(files.size)

        var lastEmittedAt = 0L
        var emittedCount = 0
        var scannedEveryFile = false

        try {
            files.chunked(DECODE_CHUNK_SIZE).forEach { chunk ->
                currentCoroutineContext().ensureActive()

                val scored = coroutineScope {
                    chunk.map { file ->
                        async(decodeDispatcher) { file to scoreOf(file, cachedScores) }
                    }.awaitAll()
                }

                scored.forEach { (file, score) ->
                    if (score == null) return@forEach
                    freshScores[cacheKey(file)] = score
                    if (BlurImageDetector.isBlurry(score)) blurred += file
                }

                val now = System.currentTimeMillis()
                if (blurred.size > emittedCount && now - lastEmittedAt >= EMIT_INTERVAL_MS) {
                    lastEmittedAt = now
                    emittedCount = blurred.size
                    emit(asSingleGroup(blurred))
                }
            }

            scannedEveryFile = true
            emit(asSingleGroup(blurred))
        } finally {
            withContext(NonCancellable) {
                val toStore = if (scannedEveryFile) freshScores else cachedScores + freshScores
                if (toStore != cachedScores) {
                    sharpnessStore.save(toStore.mapValues { (_, score) -> score.toString() })
                }
            }
        }
    }.flowOn(Dispatchers.IO)

    private fun asSingleGroup(blurred: List<MediaFile>): List<DuplicateGroup> =
        if (blurred.isEmpty()) {
            emptyList()
        } else {
            listOf(DuplicateGroup(blurred.sortedByDescending { it.sizeInBytes }))
        }

    private fun scoreOf(file: MediaFile, cachedScores: Map<String, Double>): Double? =
        cachedScores[cacheKey(file)] ?: File(file.path).sharpnessScore()

    private fun cacheKey(file: MediaFile): String =
        "${file.sizeInBytes}|${file.dateModified}|${file.path}"

    private companion object {

        const val DECODE_PARALLELISM = 3

        const val DECODE_CHUNK_SIZE = 64

        const val EMIT_INTERVAL_MS = 1_500L
    }
}
