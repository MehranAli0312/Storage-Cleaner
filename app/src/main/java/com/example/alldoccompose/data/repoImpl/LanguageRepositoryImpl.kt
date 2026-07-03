package com.example.alldoccompose.data.repoImpl

import com.example.alldoccompose.data.local.AppDataStore
import com.example.alldoccompose.domain.repo.LanguageRepository
import kotlinx.coroutines.flow.Flow

class LanguageRepositoryImpl(
    private val dataStore: AppDataStore
) : LanguageRepository {

    override suspend fun getLanguageCode(): Flow<String> {
        return dataStore.getLanguageCode()
    }

    override suspend fun setLanguageCode(languageCode: String) {
        dataStore.setLanguageCode(languageCode)
    }
}
