package com.example.alldoccompose.domain.repo

import com.example.alldoccompose.domain.models.JunkFile

interface EmptyFoldersRepository {
    fun scanEmptyFolders(): List<JunkFile>
}
