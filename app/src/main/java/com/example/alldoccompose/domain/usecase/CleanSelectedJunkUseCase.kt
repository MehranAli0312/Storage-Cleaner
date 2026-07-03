package com.example.alldoccompose.domain.usecase

import com.example.alldoccompose.domain.repo.CleanJunkFilesRepository

class CleanSelectedJunkUseCase(
    private val cleanJunkFilesRepository: CleanJunkFilesRepository,
) {
    fun deleteFiles(paths: List<String>) = cleanJunkFilesRepository.deleteFiles(paths)
}
