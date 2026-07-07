package com.example.alldoccompose.domain.repo

import com.example.alldoccompose.domain.models.LargeFileEntity
import kotlinx.coroutines.flow.Flow

interface LargeFilesRepository {
    fun getLargeFiles(): Flow<LargeFileEntity>
}
