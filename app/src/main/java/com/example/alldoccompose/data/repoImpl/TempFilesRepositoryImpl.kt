package com.example.alldoccompose.data.repoImpl

import com.example.alldoccompose.data.local.TempFilesScanner
import com.example.alldoccompose.domain.models.JunkFile
import com.example.alldoccompose.domain.repo.TempFilesRepository

class TempFilesRepositoryImpl(
    private val tempFilesScanner: TempFilesScanner,
) : TempFilesRepository {
    override fun scanTempFiles(): List<JunkFile> = tempFilesScanner.scanTempFiles()
}
