package com.example.alldoccompose.domain.usecase

import com.example.alldoccompose.domain.repo.JunkResidualFilesRepository

class JunkResidualFilesUseCase(
    private val junkResidualFilesRepository: JunkResidualFilesRepository
) {

    fun scanJunkResidualFiles() = junkResidualFilesRepository.scanJunkResidualFiles()
}
