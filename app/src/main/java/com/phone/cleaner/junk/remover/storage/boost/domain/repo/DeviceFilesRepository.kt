package com.phone.cleaner.junk.remover.storage.boost.domain.repo

import com.phone.cleaner.junk.remover.storage.boost.domain.models.DeviceFileEntry

interface DeviceFilesRepository {
    suspend fun snapshot(): List<DeviceFileEntry>
}
