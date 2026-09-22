package com.phone.cleaner.junk.remover.storage.boost.data.repoImpl

import android.content.ContentResolver
import com.phone.cleaner.junk.remover.storage.boost.data.local.DeviceFilesDataSource
import com.phone.cleaner.junk.remover.storage.boost.data.local.MediaLibraryVersionTracker
import com.phone.cleaner.junk.remover.storage.boost.data.local.SnapshotCache
import com.phone.cleaner.junk.remover.storage.boost.domain.models.DeviceFileEntry
import com.phone.cleaner.junk.remover.storage.boost.domain.models.MediaLibraryKind
import com.phone.cleaner.junk.remover.storage.boost.domain.repo.DeviceFilesRepository

class DeviceFilesRepositoryImpl(
    private val contentResolver: ContentResolver,
    private val deviceFilesDataSource: DeviceFilesDataSource,
    private val mediaLibraryVersionTracker: MediaLibraryVersionTracker,
) : DeviceFilesRepository {

    private val files = SnapshotCache<List<DeviceFileEntry>>()

    override suspend fun snapshot(): List<DeviceFileEntry> =
        files.get(mediaLibraryVersionTracker.version(MediaLibraryKind.FILES)) {
            deviceFilesDataSource.scan(contentResolver)
        }
}
