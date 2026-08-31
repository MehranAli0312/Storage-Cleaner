package com.phone.cleaner.junk.remover.storage.boost.domain.repo

import com.phone.cleaner.junk.remover.storage.boost.domain.models.SpeedTestProgress

interface InternetSpeedRepository {
    suspend fun runSpeedTest(
        onProgress: (SpeedTestProgress) -> Unit,
    )
}
