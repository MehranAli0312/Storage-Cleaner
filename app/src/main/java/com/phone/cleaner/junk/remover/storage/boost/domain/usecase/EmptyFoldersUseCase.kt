package com.phone.cleaner.junk.remover.storage.boost.domain.usecase

import com.phone.cleaner.junk.remover.storage.boost.domain.repo.EmptyFoldersRepository

class EmptyFoldersUseCase(
    private val emptyFoldersRepository: EmptyFoldersRepository,
) {
    fun scanEmptyFolders() = emptyFoldersRepository.scanEmptyFolders()
}
