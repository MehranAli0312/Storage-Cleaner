package com.phone.cleaner.junk.remover.storage.boost.data.repoImpl

import com.phone.cleaner.junk.remover.storage.boost.data.local.AppDataStore
import com.phone.cleaner.junk.remover.storage.boost.domain.repo.RateUsRepository
import kotlinx.coroutines.flow.first

class RateUsRepositoryImpl(
    private val dataStore: AppDataStore,
) : RateUsRepository {

    override suspend fun isSubmitted(): Boolean = dataStore.getRateUsSubmitted().first()

    override suspend fun setSubmitted(submitted: Boolean) {
        dataStore.setRateUsSubmitted(submitted)
    }

    override suspend fun promptCount(): Int = dataStore.getRateUsPromptCount().first()

    override suspend fun incrementPromptCount() {
        dataStore.incrementRateUsPromptCount()
    }
}
