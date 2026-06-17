package com.example.alldoccompose.domain.repo

import com.example.alldoccompose.domain.models.MediaFilesEntity
import kotlinx.coroutines.flow.Flow

interface MediaFilesRepository {

    fun getVideosFromStorage(): Flow<MediaFilesEntity>
    fun getImagesFromStorage(): Flow<MediaFilesEntity>
}
