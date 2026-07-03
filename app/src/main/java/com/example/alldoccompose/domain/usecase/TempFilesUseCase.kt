package com.example.alldoccompose.domain.usecase

import com.example.alldoccompose.domain.repo.TempFilesRepository

class TempFilesUseCase(
    private val tempFilesRepository: TempFilesRepository,
) {
    fun scanTempFiles() = tempFilesRepository.scanTempFiles()
}
