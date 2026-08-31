package com.phone.cleaner.junk.remover.storage.boost.domain.usecase

import com.phone.cleaner.junk.remover.storage.boost.domain.models.WhatsAppMediaEntity
import com.phone.cleaner.junk.remover.storage.boost.domain.repo.WhatsAppMediaRepository
import kotlinx.coroutines.flow.Flow

class WhatsAppMediaUseCase(
    private val repository: WhatsAppMediaRepository
) {
    fun getImages(): Flow<WhatsAppMediaEntity> {
        return repository.getImages()
    }

    fun getAudios(): Flow<WhatsAppMediaEntity> {
        return repository.getAudios()
    }

    fun getVideos(): Flow<WhatsAppMediaEntity> {
        return repository.getVideos()
    }

    fun getDocuments(): Flow<WhatsAppMediaEntity> {
        return repository.getDocuments()
    }
}