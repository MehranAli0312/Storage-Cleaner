package com.phone.cleaner.junk.remover.storage.boost.domain.repo

interface RateUsRepository {
    suspend fun isSubmitted(): Boolean
    suspend fun setSubmitted(submitted: Boolean)
    suspend fun promptCount(): Int
    suspend fun incrementPromptCount()
}
