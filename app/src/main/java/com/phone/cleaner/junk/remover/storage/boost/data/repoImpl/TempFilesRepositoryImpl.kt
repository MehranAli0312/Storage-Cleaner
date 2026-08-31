package com.phone.cleaner.junk.remover.storage.boost.data.repoImpl

import com.phone.cleaner.junk.remover.storage.boost.data.local.TempFilesScanner
import com.phone.cleaner.junk.remover.storage.boost.domain.models.JunkFile
import com.phone.cleaner.junk.remover.storage.boost.domain.repo.TempFilesRepository

class TempFilesRepositoryImpl(
    private val tempFilesScanner: TempFilesScanner,
) : TempFilesRepository {
    override fun scanTempFiles(): List<JunkFile> = tempFilesScanner.scanTempFiles()
}
