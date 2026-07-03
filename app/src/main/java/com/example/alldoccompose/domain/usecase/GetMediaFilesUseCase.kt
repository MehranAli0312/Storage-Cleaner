package com.example.alldoccompose.domain.usecase

import com.example.alldoccompose.domain.models.MediaFile
import com.example.alldoccompose.domain.repo.MediaFilesRepository
import com.example.alldoccompose.util.MediaType
import kotlinx.coroutines.flow.Flow

class GetMediaFilesUseCase(
    private val repository: MediaFilesRepository
) {

    operator fun invoke(mediaType: MediaType): Flow<MediaFile> {
        return when (mediaType) {
            MediaType.VIDEO -> repository.getVideosFromStorage()
            MediaType.IMAGE -> repository.getImagesFromStorage()
        }
    }
}
