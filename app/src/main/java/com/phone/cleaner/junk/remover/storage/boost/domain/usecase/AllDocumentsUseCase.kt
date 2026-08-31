package com.phone.cleaner.junk.remover.storage.boost.domain.usecase

import android.content.Context
import com.phone.cleaner.junk.remover.storage.boost.domain.models.AllDocumentEntity
import com.phone.cleaner.junk.remover.storage.boost.domain.models.DuplicateDocumentGroup
import com.phone.cleaner.junk.remover.storage.boost.domain.repo.AllDocumentRepository
import com.phone.cleaner.junk.remover.storage.boost.util.contentHash
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.withContext
import java.io.File

class AllDocumentsUseCase(private val repository: AllDocumentRepository) {

    suspend operator fun invoke(context: Context) = repository.getAllDocuments(context)

    /**
     * Fetches all documents from storage (same source as [invoke]) and returns only the ones
     * that have exact duplicates, grouped together.
     *
     * Detection: group by file size first (cheap), then confirm true duplicates within each
     * size-group using a full content hash. Only groups with more than one file are returned.
     */
    suspend fun getDuplicateDocuments(context: Context): List<DuplicateDocumentGroup> =
        withContext(Dispatchers.IO) {
            val allDocuments = repository.getAllDocuments(context).toList().filterNotNull()
            findDuplicateGroups(allDocuments)
        }

    private suspend fun findDuplicateGroups(
        files: List<AllDocumentEntity>,
    ): List<DuplicateDocumentGroup> {
        val result = mutableListOf<DuplicateDocumentGroup>()

        val bySize = files
            .filter { it.sizeInBytes > 0 }
            .groupBy { it.sizeInBytes }
            .filterValues { it.size > 1 }

        for (sameSize in bySize.values) {
            currentCoroutineContext().ensureActive()

            sameSize
                .groupBy { File(it.path).contentHash() }
                .filterKeys { it != null }
                .filterValues { it.size > 1 }
                .values
                .forEach { duplicates -> result += DuplicateDocumentGroup(duplicates) }
        }

        return result.sortedByDescending { it.totalSizeInBytes }
    }
}