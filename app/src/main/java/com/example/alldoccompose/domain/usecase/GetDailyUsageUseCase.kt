package com.example.alldoccompose.domain.usecase

import com.example.alldoccompose.domain.models.DailyUsage
import com.example.alldoccompose.domain.repo.BatteryUsageRepository
import com.example.alldoccompose.ui.screens.states.BatteryUsageStatus
import com.example.alldoccompose.util.usage.UsageDay
import kotlinx.coroutines.flow.Flow

class GetDailyUsageUseCase(
    private val batteryUsageRepository: BatteryUsageRepository,
) {

    fun isUsageAccessGranted(): Boolean = batteryUsageRepository.isUsageAccessGranted()

    fun observeBatteryStatus(): Flow<BatteryUsageStatus> =
        batteryUsageRepository.observeBatteryStatus()

    suspend operator fun invoke(day: UsageDay): DailyUsage =
        batteryUsageRepository.getDailyUsage(day)
}
