package com.phone.cleaner.junk.remover.storage.boost.data.repoImpl

import com.phone.cleaner.junk.remover.storage.boost.data.local.CleanJunkFilesDeleter
import com.phone.cleaner.junk.remover.storage.boost.domain.models.CleanJunkResult
import com.phone.cleaner.junk.remover.storage.boost.domain.repo.CleanJunkFilesRepository

class CleanJunkFilesRepositoryImpl(
    private val cleanJunkFilesDeleter: CleanJunkFilesDeleter,
) : CleanJunkFilesRepository {
    override fun deleteFiles(
        paths: List<String>,
        emptyContentOnlyPaths: Set<String>,
    ): CleanJunkResult =
        cleanJunkFilesDeleter.deleteFiles(paths, emptyContentOnlyPaths)
}
