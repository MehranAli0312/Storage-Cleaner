package com.phone.cleaner.junk.remover.storage.boost.domain.usecase

import com.phone.cleaner.junk.remover.storage.boost.domain.repo.JunkResidualFilesRepository

class JunkResidualFilesUseCase(
    private val junkResidualFilesRepository: JunkResidualFilesRepository
) {

    fun scanJunkResidualFiles() = junkResidualFilesRepository.scanJunkResidualFiles()
}
