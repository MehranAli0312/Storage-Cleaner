package com.phone.cleaner.junk.remover.storage.boost.domain.repo

import kotlinx.coroutines.flow.Flow

interface LanguageRepository {

    suspend fun getLanguageCode(): Flow<String>
    suspend fun setLanguageCode(languageCode: String)

}