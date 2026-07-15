package com.example.alldoccompose.domain.usecase

import com.example.alldoccompose.domain.models.SpeedTestProgress
import com.example.alldoccompose.domain.repo.InternetSpeedRepository

class RunSpeedTestUseCase(
    private val internetSpeedRepository: InternetSpeedRepository,
) {
    suspend operator fun invoke(
        onProgress: (SpeedTestProgress) -> Unit,
    ) {
        internetSpeedRepository.runSpeedTest(onProgress)
    }
}
