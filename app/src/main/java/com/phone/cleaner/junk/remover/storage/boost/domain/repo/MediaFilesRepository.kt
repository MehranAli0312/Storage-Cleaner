package com.phone.cleaner.junk.remover.storage.boost.domain.repo

import com.phone.cleaner.junk.remover.storage.boost.domain.models.DuplicateGroup
import com.phone.cleaner.junk.remover.storage.boost.domain.models.MediaFile
import com.phone.cleaner.junk.remover.storage.boost.util.DeleteResult
import kotlinx.coroutines.flow.Flow

interface MediaFilesRepository {

    fun getVideosFromStorage(): Flow<MediaFile>
    fun getImagesFromStorage(): Flow<MediaFile>
    fun getAudiosFromStorage(): Flow<MediaFile>
    fun similarImageGroups(): Flow<List<DuplicateGroup>>
    fun similarVideoGroups(): Flow<List<DuplicateGroup>>
    fun blurImageGroups(): Flow<List<DuplicateGroup>>

    suspend fun imagesSnapshot(): List<MediaFile>
    suspend fun videosSnapshot(): List<MediaFile>
    suspend fun audiosSnapshot(): List<MediaFile>
    suspend fun trashedMediaSnapshot(): List<MediaFile>

    suspend fun deleteFiles(paths: List<String>, onProgress: (processed: Int) -> Unit): DeleteResult
}
