package com.phone.cleaner.junk.remover.storage.boost.data.local.whatsAppMedia

import com.phone.cleaner.junk.remover.storage.boost.domain.models.WhatsAppMediaEntity
import kotlinx.coroutines.flow.Flow

interface WhatsAppMediaDataSource {
    fun getImages(): Flow<WhatsAppMediaEntity>
    fun getAudios(): Flow<WhatsAppMediaEntity>
    fun getVideos(): Flow<WhatsAppMediaEntity>
    fun getDocuments(): Flow<WhatsAppMediaEntity>
}