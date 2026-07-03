package com.example.alldoccompose.data.repoImpl

import com.example.alldoccompose.data.local.JunkResidualFilesScanner
import com.example.alldoccompose.domain.models.JunkFile
import com.example.alldoccompose.domain.repo.JunkResidualFilesRepository

class JunkResidualFilesRepositoryImpl(
    private val junkResidualFilesScanner: JunkResidualFilesScanner
) : JunkResidualFilesRepository {
    override fun scanJunkResidualFiles(): List<JunkFile> {
        return junkResidualFilesScanner.scanJunkResidualFiles()
    }
}
