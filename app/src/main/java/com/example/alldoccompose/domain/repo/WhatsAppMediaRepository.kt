package com.example.alldoccompose.domain.repo

import com.example.alldoccompose.domain.models.WhatsAppMediaEntity
import kotlinx.coroutines.flow.Flow

interface WhatsAppMediaRepository {
    fun getImages(): Flow<WhatsAppMediaEntity>
    fun getAudios(): Flow<WhatsAppMediaEntity>
    fun getVideos(): Flow<WhatsAppMediaEntity>
    fun getDocuments(): Flow<WhatsAppMediaEntity>
}