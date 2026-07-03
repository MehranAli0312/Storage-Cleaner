package com.example.alldoccompose.data.repoImpl

import com.example.alldoccompose.data.local.StorageApkFilesScanner
import com.example.alldoccompose.domain.models.AppInfo
import com.example.alldoccompose.domain.repo.StorageApkFilesRepository

class StorageApkFilesRepositoryImpl(
    private val storageApkFilesScanner: StorageApkFilesScanner
) : StorageApkFilesRepository {
    override fun scanStorageApkFiles(): List<AppInfo> {
        return storageApkFilesScanner.scanStorageApkFiles()
    }
}
