package com.phone.cleaner.junk.remover.storage.boost.domain.repo

import com.phone.cleaner.junk.remover.storage.boost.domain.models.MediaFile
import kotlinx.coroutines.flow.Flow

interface MediaFilesRepository {

    fun getVideosFromStorage(): Flow<MediaFile>
    fun getImagesFromStorage(): Flow<MediaFile>
    fun getAudiosFromStorage(): Flow<MediaFile>
    fun getTrashedImagesFromStorage(): Flow<MediaFile>
}
