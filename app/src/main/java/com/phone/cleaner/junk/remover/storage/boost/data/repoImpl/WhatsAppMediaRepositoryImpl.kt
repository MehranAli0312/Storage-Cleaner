package com.phone.cleaner.junk.remover.storage.boost.data.repoImpl

import com.phone.cleaner.junk.remover.storage.boost.data.local.whatsAppMedia.WhatsAppMediaDataSource
import com.phone.cleaner.junk.remover.storage.boost.domain.models.WhatsAppMediaEntity
import com.phone.cleaner.junk.remover.storage.boost.domain.repo.WhatsAppMediaRepository
import kotlinx.coroutines.flow.Flow

class WhatsAppMediaRepositoryImpl(private val whatsAppMediaDataSource: WhatsAppMediaDataSource) : WhatsAppMediaRepository {
    override fun getImages(): Flow<WhatsAppMediaEntity> {
        return whatsAppMediaDataSource.getImages()
    }

    override fun getAudios(): Flow<WhatsAppMediaEntity> {
        return whatsAppMediaDataSource.getAudios()
    }

    override fun getVideos(): Flow<WhatsAppMediaEntity> {
        return whatsAppMediaDataSource.getVideos()
    }

    override fun getDocuments(): Flow<WhatsAppMediaEntity> {
        return whatsAppMediaDataSource.getDocuments()
    }
}