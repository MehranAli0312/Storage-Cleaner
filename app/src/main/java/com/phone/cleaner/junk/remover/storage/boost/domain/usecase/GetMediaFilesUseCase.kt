package com.phone.cleaner.junk.remover.storage.boost.domain.usecase

import com.phone.cleaner.junk.remover.storage.boost.domain.models.DuplicateGroup
import com.phone.cleaner.junk.remover.storage.boost.domain.models.MediaFile
import com.phone.cleaner.junk.remover.storage.boost.domain.repo.MediaFilesRepository
import com.phone.cleaner.junk.remover.storage.boost.util.PerceptualImageHash
import com.phone.cleaner.junk.remover.storage.boost.util.SpecialMediaFilters.isScreenshot
import com.phone.cleaner.junk.remover.storage.boost.util.contentHash
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.withContext
import java.io.File

class GetMediaFilesUseCase(
    private val repository: MediaFilesRepository
)
{

    fun getVideos(): Flow<MediaFile> {
        return repository.getVideosFromStorage()
    }

    fun getImages(): Flow<MediaFile> {
        return repository.getImagesFromStorage()
    }

    fun getAudios(): Flow<MediaFile> {
        return repository.getAudiosFromStorage()
    }

    suspend fun getDuplicateImages(): List<DuplicateGroup> = withContext(Dispatchers.IO) {
        val allImages = repository.getImagesFromStorage().toList()
        findDuplicateGroups(allImages)
    }

    suspend fun getSimilarImages(): List<DuplicateGroup> = withContext(Dispatchers.IO) {
        val allImages = repository.getImagesFromStorage().toList()
        val context = coroutineContext
        PerceptualImageHash.findSimilarGroups(allImages) {
            context.ensureActive()
        }
    }

    suspend fun getDuplicateVideos(): List<DuplicateGroup> = withContext(Dispatchers.IO) {
        val allVideos = repository.getVideosFromStorage().toList()
        findDuplicateGroups(allVideos)
    }

    suspend fun getAllVideosSorted(): List<MediaFile> = withContext(Dispatchers.IO) {
        repository.getVideosFromStorage()
            .toList()
            .sortedByDescending { it.sizeInBytes }
    }

    suspend fun getScreenshotPhotos(): List<MediaFile> = withContext(Dispatchers.IO) {
        repository.getImagesFromStorage()
            .toList()
            .filter { it.isScreenshot() }
            .sortedByDescending { it.dateModified }
    }

    suspend fun getTrashPhotos(): List<MediaFile> = withContext(Dispatchers.IO) {
        repository.getTrashedImagesFromStorage().toList()
    }

    suspend fun getDuplicateAudios(): List<DuplicateGroup> = withContext(Dispatchers.IO) {
        val allAudios = repository.getAudiosFromStorage().toList()
        findDuplicateGroups(allAudios)
    }

    private suspend fun findDuplicateGroups(files: List<MediaFile>): List<DuplicateGroup> {
        val result = mutableListOf<DuplicateGroup>()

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
                .forEach { duplicates -> result += DuplicateGroup(duplicates) }
        }

        return result.sortedByDescending { it.totalSizeInBytes }
    }
}
