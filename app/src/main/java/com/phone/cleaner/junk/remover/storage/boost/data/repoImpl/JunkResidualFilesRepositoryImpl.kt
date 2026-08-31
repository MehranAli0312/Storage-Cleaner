package com.phone.cleaner.junk.remover.storage.boost.data.repoImpl

import com.phone.cleaner.junk.remover.storage.boost.data.local.JunkResidualFilesScanner
import com.phone.cleaner.junk.remover.storage.boost.domain.models.JunkFile
import com.phone.cleaner.junk.remover.storage.boost.domain.repo.JunkResidualFilesRepository

class JunkResidualFilesRepositoryImpl(
    private val junkResidualFilesScanner: JunkResidualFilesScanner
) : JunkResidualFilesRepository {
    override fun scanJunkResidualFiles(): List<JunkFile> {
        return junkResidualFilesScanner.scanJunkResidualFiles()
    }
}
