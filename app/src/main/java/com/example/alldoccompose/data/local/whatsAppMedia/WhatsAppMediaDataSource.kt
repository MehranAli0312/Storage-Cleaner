package com.example.alldoccompose.data.local.whatsAppMedia

import com.example.alldoccompose.domain.models.WhatsAppMediaEntity
import kotlinx.coroutines.flow.Flow

interface WhatsAppMediaDataSource {
    fun getImages(): Flow<WhatsAppMediaEntity>
    fun getAudios(): Flow<WhatsAppMediaEntity>
    fun getVideos(): Flow<WhatsAppMediaEntity>
    fun getDocuments(): Flow<WhatsAppMediaEntity>
}