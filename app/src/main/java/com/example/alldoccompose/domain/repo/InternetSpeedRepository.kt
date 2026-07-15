package com.example.alldoccompose.domain.repo

import com.example.alldoccompose.domain.models.SpeedTestProgress

interface InternetSpeedRepository {
    suspend fun runSpeedTest(
        onProgress: (SpeedTestProgress) -> Unit,
    )
}
