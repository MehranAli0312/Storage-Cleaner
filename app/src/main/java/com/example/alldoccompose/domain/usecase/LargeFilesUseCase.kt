package com.example.alldoccompose.domain.usecase

import com.example.alldoccompose.domain.repo.LargeFilesRepository

class LargeFilesUseCase(
    private val largeFilesRepository: LargeFilesRepository
) {
    fun getLargeFiles() = largeFilesRepository.getLargeFiles()
}
