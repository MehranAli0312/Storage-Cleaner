package com.example.alldoccompose.domain.usecase

import com.example.alldoccompose.domain.repo.LanguageRepository
import kotlinx.coroutines.flow.Flow

class LanguageUseCase(private val languageRepository: LanguageRepository) {

    suspend fun getLanguageCode(): Flow<String> {
        return languageRepository.getLanguageCode()
    }

    suspend fun setLanguageCode(languageCode: String) {
        languageRepository.setLanguageCode(languageCode)
    }

}