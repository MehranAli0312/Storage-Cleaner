package com.example.alldoccompose.domain.repo

import com.example.alldoccompose.domain.models.CleanJunkResult
import com.example.alldoccompose.domain.models.JunkFile

interface TempFilesRepository {
    fun scanTempFiles(): List<JunkFile>
}
