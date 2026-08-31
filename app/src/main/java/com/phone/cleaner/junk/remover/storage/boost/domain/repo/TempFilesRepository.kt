package com.phone.cleaner.junk.remover.storage.boost.domain.repo

import com.phone.cleaner.junk.remover.storage.boost.domain.models.CleanJunkResult
import com.phone.cleaner.junk.remover.storage.boost.domain.models.JunkFile

interface TempFilesRepository {
    fun scanTempFiles(): List<JunkFile>
}
