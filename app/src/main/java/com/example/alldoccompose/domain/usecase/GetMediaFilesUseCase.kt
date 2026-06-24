package com.example.alldoccompose.domain.usecase

import com.example.alldoccompose.domain.models.MediaFilesEntity
import com.example.alldoccompose.domain.repo.MediaFilesRepository
import kotlinx.coroutines.flow.Flow

class GetMediaFilesUseCase(
    private val repository: MediaFilesRepository
) {

    fun getVideos(): Flow<MediaFilesEntity> {
        return repository.getVideosFromStorage()
    }

    fun getImages(): Flow<MediaFilesEntity> {
        return repository.getImagesFromStorage()
    }
}
