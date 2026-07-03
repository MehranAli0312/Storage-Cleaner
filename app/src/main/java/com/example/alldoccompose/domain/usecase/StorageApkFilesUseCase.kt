package com.example.alldoccompose.domain.usecase

import com.example.alldoccompose.domain.repo.StorageApkFilesRepository

class StorageApkFilesUseCase(
    private val storageApkFilesRepository: StorageApkFilesRepository
) {
    fun scanStorageApkFiles() = storageApkFilesRepository.scanStorageApkFiles()
}
