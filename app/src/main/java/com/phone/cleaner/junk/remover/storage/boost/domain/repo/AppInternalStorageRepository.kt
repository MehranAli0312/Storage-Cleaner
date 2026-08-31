package com.phone.cleaner.junk.remover.storage.boost.domain.repo

import com.phone.cleaner.junk.remover.storage.boost.domain.models.JunkFile

interface AppInternalStorageRepository {
    fun scanAppInternalStorage(): List<JunkFile>
}
