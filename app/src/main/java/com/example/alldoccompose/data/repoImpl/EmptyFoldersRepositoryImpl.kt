package com.example.alldoccompose.data.repoImpl

import com.example.alldoccompose.data.local.EmptyFoldersScanner
import com.example.alldoccompose.domain.models.JunkFile
import com.example.alldoccompose.domain.repo.EmptyFoldersRepository

class EmptyFoldersRepositoryImpl(
    private val emptyFoldersScanner: EmptyFoldersScanner,
) : EmptyFoldersRepository {
    override fun scanEmptyFolders(): List<JunkFile> = emptyFoldersScanner.scanEmptyFolders()
}
