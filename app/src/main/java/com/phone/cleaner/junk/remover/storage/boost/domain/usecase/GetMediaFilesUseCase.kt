package com.phone.cleaner.junk.remover.storage.boost.domain.usecase

import com.phone.cleaner.junk.remover.storage.boost.domain.models.DuplicateGroup
import com.phone.cleaner.junk.remover.storage.boost.domain.models.MediaFile
import com.phone.cleaner.junk.remover.storage.boost.domain.repo.MediaFilesRepository
import com.phone.cleaner.junk.remover.storage.boost.util.PARTIAL_HASH_WINDOW_BYTES
import com.phone.cleaner.junk.remover.storage.boost.util.SpecialMediaFilters.isScreenRecording
import com.phone.cleaner.junk.remover.storage.boost.util.SpecialMediaFilters.isScreenshot
import com.phone.cleaner.junk.remover.storage.boost.util.contentHash
import com.phone.cleaner.junk.remover.storage.boost.util.partialContentHash
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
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
        findDuplicateGroups(repository.imagesSnapshot())
    }

    fun similarImages(): Flow<List<DuplicateGroup>> = repository.similarImageGroups()

    fun similarVideos(): Flow<List<DuplicateGroup>> = repository.similarVideoGroups()

    fun blurImages(): Flow<List<DuplicateGroup>> = repository.blurImageGroups()

    suspend fun getImagesSnapshot(): List<MediaFile> = repository.imagesSnapshot()

    suspend fun getDuplicateVideos(): List<DuplicateGroup> = withContext(Dispatchers.IO) {
        findDuplicateGroups(repository.videosSnapshot())
    }

    suspend fun getAllVideosSorted(): List<MediaFile> = withContext(Dispatchers.IO) {
        repository.videosSnapshot().sortedByDescending { it.sizeInBytes }
    }

    suspend fun getAllImagesSorted(): List<MediaFile> = withContext(Dispatchers.IO) {
        repository.imagesSnapshot().sortedByDescending { it.sizeInBytes }
    }

    suspend fun getScreenshotPhotos(): List<MediaFile> = withContext(Dispatchers.IO) {
        repository.imagesSnapshot()
            .filter { it.isScreenshot() }
            .sortedByDescending { it.dateModified }
    }

    suspend fun getScreenRecordings(): List<MediaFile> = withContext(Dispatchers.IO) {
        repository.videosSnapshot()
            .filter { it.isScreenRecording() }
            .sortedByDescending { it.dateModified }
    }

    suspend fun getTrashPhotos(): List<MediaFile> = repository.trashedMediaSnapshot()

    suspend fun getDuplicateAudios(): List<DuplicateGroup> = withContext(Dispatchers.IO) {
        findDuplicateGroups(repository.audiosSnapshot())
    }

    private suspend fun findDuplicateGroups(files: List<MediaFile>): List<DuplicateGroup> {
        val result = mutableListOf<DuplicateGroup>()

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
                    result += DuplicateGroup(candidates)
                    continue
                }

                candidates
                    .groupBy { File(it.path).contentHash() }
                    .filterKeys { it != null }
                    .filterValues { it.size > 1 }
                    .values
                    .forEach { duplicates -> result += DuplicateGroup(duplicates) }
            }
        }

        return result.sortedByDescending { it.totalSizeInBytes }
    }
}
