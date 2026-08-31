package com.phone.cleaner.junk.remover.storage.boost.domain.repo

import com.phone.cleaner.junk.remover.storage.boost.domain.models.WhatsAppMediaEntity
import kotlinx.coroutines.flow.Flow

interface WhatsAppMediaRepository {
    fun getImages(): Flow<WhatsAppMediaEntity>
    fun getAudios(): Flow<WhatsAppMediaEntity>
    fun getVideos(): Flow<WhatsAppMediaEntity>
    fun getDocuments(): Flow<WhatsAppMediaEntity>
}