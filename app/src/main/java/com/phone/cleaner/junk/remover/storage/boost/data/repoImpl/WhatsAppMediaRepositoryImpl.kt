package com.phone.cleaner.junk.remover.storage.boost.data.repoImpl

import com.phone.cleaner.junk.remover.storage.boost.data.local.MediaLibraryVersionTracker
import com.phone.cleaner.junk.remover.storage.boost.data.local.SnapshotCache
import com.phone.cleaner.junk.remover.storage.boost.data.local.whatsAppMedia.WhatsAppMediaDataSource
import com.phone.cleaner.junk.remover.storage.boost.domain.models.WhatsAppMediaEntity
import com.phone.cleaner.junk.remover.storage.boost.domain.repo.WhatsAppMediaRepository
import com.phone.cleaner.junk.remover.storage.boost.util.WhatsAppMediaType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

class WhatsAppMediaRepositoryImpl(
    private val whatsAppMediaDataSource: WhatsAppMediaDataSource,
    private val mediaLibraryVersionTracker: MediaLibraryVersionTracker,
) : WhatsAppMediaRepository {

    private val media = SnapshotCache<List<WhatsAppMediaEntity>>(
        timeToLiveMs = SnapshotCache.FOLDER_SCAN_TTL_MS,
    )

    override fun getImages(): Flow<WhatsAppMediaEntity> = mediaOf(WhatsAppMediaType.IMAGE)

    override fun getAudios(): Flow<WhatsAppMediaEntity> = mediaOf(WhatsAppMediaType.AUDIO)

    override fun getVideos(): Flow<WhatsAppMediaEntity> = mediaOf(WhatsAppMediaType.VIDEO)

    override fun getDocuments(): Flow<WhatsAppMediaEntity> = mediaOf(WhatsAppMediaType.DOCUMENT)

    private fun mediaOf(mediaType: WhatsAppMediaType): Flow<WhatsAppMediaEntity> = flow {
        snapshot()
            .filter { it.mediaType == mediaType }
            .forEach { entity -> emit(entity) }
    }

    private suspend fun snapshot(): List<WhatsAppMediaEntity> =
        media.get(mediaLibraryVersionTracker.version) {
            whatsAppMediaDataSource.scanAll()
        }
}
