package com.example.alldoccompose.data.repoImpl

import android.content.ContentResolver
import com.example.alldoccompose.data.local.LargeFilesDataSource
import com.example.alldoccompose.domain.models.LargeFileEntity
import com.example.alldoccompose.domain.repo.LargeFilesRepository
import kotlinx.coroutines.flow.Flow

class LargeFilesRepositoryImpl(
    private val contentResolver: ContentResolver,
    private val largeFilesDataSource: LargeFilesDataSource,
) : LargeFilesRepository {
    override fun getLargeFiles(): Flow<LargeFileEntity> =
        largeFilesDataSource.getLargeFiles(contentResolver)
}
