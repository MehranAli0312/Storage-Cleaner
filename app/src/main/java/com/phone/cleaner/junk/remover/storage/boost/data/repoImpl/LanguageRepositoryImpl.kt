package com.phone.cleaner.junk.remover.storage.boost.data.repoImpl

import com.phone.cleaner.junk.remover.storage.boost.data.local.AppDataStore
import com.phone.cleaner.junk.remover.storage.boost.domain.repo.LanguageRepository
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
