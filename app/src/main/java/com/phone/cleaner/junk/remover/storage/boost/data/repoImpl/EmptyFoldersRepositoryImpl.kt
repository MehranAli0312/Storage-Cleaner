package com.phone.cleaner.junk.remover.storage.boost.data.repoImpl

import com.phone.cleaner.junk.remover.storage.boost.data.local.EmptyFoldersScanner
import com.phone.cleaner.junk.remover.storage.boost.domain.models.JunkFile
import com.phone.cleaner.junk.remover.storage.boost.domain.repo.EmptyFoldersRepository

class EmptyFoldersRepositoryImpl(
    private val emptyFoldersScanner: EmptyFoldersScanner,
) : EmptyFoldersRepository {
    override fun scanEmptyFolders(): List<JunkFile> = emptyFoldersScanner.scanEmptyFolders()
}
