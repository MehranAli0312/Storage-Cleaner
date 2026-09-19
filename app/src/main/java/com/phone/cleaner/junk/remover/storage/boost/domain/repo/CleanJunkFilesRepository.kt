package com.phone.cleaner.junk.remover.storage.boost.domain.repo

import com.phone.cleaner.junk.remover.storage.boost.domain.models.CleanJunkResult

interface CleanJunkFilesRepository {
    fun deleteFiles(
        paths: List<String>,
        emptyContentOnlyPaths: Set<String> = emptySet(),
    ): CleanJunkResult
}
