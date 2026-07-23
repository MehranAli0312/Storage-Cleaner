package com.example.alldoccompose.domain.usecase

import com.example.alldoccompose.domain.repo.EmptyFoldersRepository

class EmptyFoldersUseCase(
    private val emptyFoldersRepository: EmptyFoldersRepository,
) {
    fun scanEmptyFolders() = emptyFoldersRepository.scanEmptyFolders()
}
