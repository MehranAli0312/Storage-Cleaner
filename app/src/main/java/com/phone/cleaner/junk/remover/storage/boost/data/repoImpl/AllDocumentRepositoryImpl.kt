package com.phone.cleaner.junk.remover.storage.boost.data.repoImpl

import com.phone.cleaner.junk.remover.storage.boost.domain.models.AllDocumentEntity
import com.phone.cleaner.junk.remover.storage.boost.domain.repo.AllDocumentRepository
import com.phone.cleaner.junk.remover.storage.boost.domain.repo.DeviceFilesRepository
import com.phone.cleaner.junk.remover.storage.boost.util.resolveDocumentType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import java.io.File

class AllDocumentRepositoryImpl(
    private val deviceFilesRepository: DeviceFilesRepository,
) : AllDocumentRepository {

    override suspend fun getAllDocuments(): List<AllDocumentEntity> = withContext(Dispatchers.IO) {
        deviceFilesRepository.snapshot()
            .mapNotNull { entry ->
                currentCoroutineContext().ensureActive()

                val documentType = resolveDocumentType(entry.name, entry.mimeType)
                    ?: return@mapNotNull null

                val file = File(entry.path)
                if (file.length() <= 0L) return@mapNotNull null

                AllDocumentEntity(
                    path = entry.path,
                    name = entry.name,
                    sizeInBytes = entry.sizeInBytes,
                    dateModifiedRaw = entry.dateModified,
                    documentType = documentType,
                    fileExtension = file.extension,
                )
            }
            .sortedByDescending { it.sizeInBytes }
    }
}
