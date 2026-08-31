package com.phone.cleaner.junk.remover.storage.boost.data.repoImpl

import android.content.ContentResolver
import com.phone.cleaner.junk.remover.storage.boost.data.local.LargeFilesDataSource
import com.phone.cleaner.junk.remover.storage.boost.domain.models.LargeFileEntity
import com.phone.cleaner.junk.remover.storage.boost.domain.repo.LargeFilesRepository
import kotlinx.coroutines.flow.Flow

class LargeFilesRepositoryImpl(
    private val contentResolver: ContentResolver,
    private val largeFilesDataSource: LargeFilesDataSource,
) : LargeFilesRepository {
    override fun getLargeFiles(): Flow<LargeFileEntity> =
        largeFilesDataSource.getLargeFiles(contentResolver)
}
