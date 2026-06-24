package com.example.alldoccompose.data.repoImpl

import com.example.alldoccompose.data.local.whatsAppMedia.WhatsAppMediaDataSource
import com.example.alldoccompose.domain.models.WhatsAppMediaEntity
import com.example.alldoccompose.domain.repo.WhatsAppMediaRepository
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