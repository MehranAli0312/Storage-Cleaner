package com.example.alldoccompose.domain.usecase

import com.example.alldoccompose.domain.models.MediaFile
import com.example.alldoccompose.domain.repo.MediaFilesRepository
import kotlinx.coroutines.flow.Flow

class GetMediaFilesUseCase(
    private val repository: MediaFilesRepository
) {

    fun getVideos(): Flow<MediaFile> {
        return repository.getVideosFromStorage()
    }

    fun getImages(): Flow<MediaFile> {
        return repository.getImagesFromStorage()
    }
}
