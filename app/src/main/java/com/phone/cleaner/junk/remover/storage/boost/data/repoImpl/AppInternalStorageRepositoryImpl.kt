package com.phone.cleaner.junk.remover.storage.boost.data.repoImpl

import com.phone.cleaner.junk.remover.storage.boost.data.local.AppInternalStorageScanner
import com.phone.cleaner.junk.remover.storage.boost.domain.models.JunkFile
import com.phone.cleaner.junk.remover.storage.boost.domain.repo.AppInternalStorageRepository

class AppInternalStorageRepositoryImpl(
    private val appInternalStorageScanner: AppInternalStorageScanner
) : AppInternalStorageRepository {
    override fun scanAppInternalStorage(): List<JunkFile> {
        return appInternalStorageScanner.scanAppInternalStorage()
    }
}
