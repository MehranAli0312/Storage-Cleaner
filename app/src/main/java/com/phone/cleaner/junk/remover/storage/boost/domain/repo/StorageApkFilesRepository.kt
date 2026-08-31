package com.phone.cleaner.junk.remover.storage.boost.domain.repo

import com.phone.cleaner.junk.remover.storage.boost.domain.models.AppInfo

interface StorageApkFilesRepository {
    fun scanStorageApkFiles(): List<AppInfo>
}
