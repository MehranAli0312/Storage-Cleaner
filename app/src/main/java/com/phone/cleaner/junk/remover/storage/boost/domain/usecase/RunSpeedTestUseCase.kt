package com.phone.cleaner.junk.remover.storage.boost.domain.usecase

import com.phone.cleaner.junk.remover.storage.boost.domain.models.SpeedTestProgress
import com.phone.cleaner.junk.remover.storage.boost.domain.repo.InternetSpeedRepository

class RunSpeedTestUseCase(
    private val internetSpeedRepository: InternetSpeedRepository,
) {
    suspend operator fun invoke(
        onProgress: (SpeedTestProgress) -> Unit,
    ) {
        internetSpeedRepository.runSpeedTest(onProgress)
    }
}
