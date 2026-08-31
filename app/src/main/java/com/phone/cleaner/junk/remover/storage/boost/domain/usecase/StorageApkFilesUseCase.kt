package com.phone.cleaner.junk.remover.storage.boost.domain.usecase

import com.phone.cleaner.junk.remover.storage.boost.domain.repo.StorageApkFilesRepository

class StorageApkFilesUseCase(
    private val storageApkFilesRepository: StorageApkFilesRepository
) {
    fun scanStorageApkFiles() = storageApkFilesRepository.scanStorageApkFiles()
}
