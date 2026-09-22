package com.phone.cleaner.junk.remover.storage.boost.domain.usecase

import com.phone.cleaner.junk.remover.storage.boost.domain.models.AllDocumentEntity
import com.phone.cleaner.junk.remover.storage.boost.domain.models.DuplicateDocumentGroup
import com.phone.cleaner.junk.remover.storage.boost.domain.repo.AllDocumentRepository
import com.phone.cleaner.junk.remover.storage.boost.util.PARTIAL_HASH_WINDOW_BYTES
import com.phone.cleaner.junk.remover.storage.boost.util.contentHash
import com.phone.cleaner.junk.remover.storage.boost.util.partialContentHash
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import java.io.File

class AllDocumentsUseCase(private val repository: AllDocumentRepository) {

    suspend operator fun invoke(): List<AllDocumentEntity> = repository.getAllDocuments()

    suspend fun getDuplicateDocuments(): List<DuplicateDocumentGroup> =
        withContext(Dispatchers.IO) {
            findDuplicateGroups(repository.getAllDocuments())
        }

    private suspend fun findDuplicateGroups(
        files: List<AllDocumentEntity>,
    ): List<DuplicateDocumentGroup> {
        val result = mutableListOf<DuplicateDocumentGroup>()

        val bySize = files
            .filter { it.sizeInBytes > 0 }
            .groupBy { it.sizeInBytes }
            .filterValues { it.size > 1 }

        for ((sizeInBytes, sameSize) in bySize) {
            currentCoroutineContext().ensureActive()

            val partialHashCoversWholeFile = sizeInBytes <= PARTIAL_HASH_WINDOW_BYTES * 2L

            val byPartialHash = sameSize
                .groupBy { File(it.path).partialContentHash() }
                .filterKeys { it != null }
                .filterValues { it.size > 1 }

            for (candidates in byPartialHash.values) {
                currentCoroutineContext().ensureActive()

                if (partialHashCoversWholeFile) {
                    result += DuplicateDocumentGroup(candidates)
                    continue
                }

                candidates
                    .groupBy { File(it.path).contentHash() }
                    .filterKeys { it != null }
                    .filterValues { it.size > 1 }
                    .values
                    .forEach { duplicates -> result += DuplicateDocumentGroup(duplicates) }
            }
        }

        return result.sortedByDescending { it.totalSizeInBytes }
    }
}
