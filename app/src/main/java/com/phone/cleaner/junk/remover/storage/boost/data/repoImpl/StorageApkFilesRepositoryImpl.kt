package com.phone.cleaner.junk.remover.storage.boost.data.repoImpl

import com.phone.cleaner.junk.remover.storage.boost.data.local.StorageApkFilesScanner
import com.phone.cleaner.junk.remover.storage.boost.domain.models.AppInfo
import com.phone.cleaner.junk.remover.storage.boost.domain.repo.StorageApkFilesRepository

class StorageApkFilesRepositoryImpl(
    private val storageApkFilesScanner: StorageApkFilesScanner
) : StorageApkFilesRepository {
    override fun scanStorageApkFiles(): List<AppInfo> {
        return storageApkFilesScanner.scanStorageApkFiles()
    }
}
