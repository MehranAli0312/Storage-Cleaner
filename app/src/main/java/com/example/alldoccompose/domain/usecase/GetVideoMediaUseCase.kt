package com.example.alldoccompose.domain.usecase

import com.example.alldoccompose.domain.repo.VideoMediaRepository
import kotlinx.coroutines.flow.Flow

class GetVideoMediaUseCase(
    private val repository: VideoMediaRepository
) {

    operator fun invoke(): Flow<List<String>> {
        return repository.getVideosFromStorage()
    }
}
