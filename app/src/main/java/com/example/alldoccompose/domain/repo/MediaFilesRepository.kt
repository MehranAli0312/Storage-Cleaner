package com.example.alldoccompose.domain.repo

import com.example.alldoccompose.domain.models.MediaFile
import kotlinx.coroutines.flow.Flow

interface MediaFilesRepository {

    fun getVideosFromStorage(): Flow<MediaFile>
    fun getImagesFromStorage(): Flow<MediaFile>
    fun getAudiosFromStorage(): Flow<MediaFile>
    fun getTrashedImagesFromStorage(): Flow<MediaFile>
}
