package com.phone.cleaner.junk.remover.storage.boost.domain.usecase

import com.phone.cleaner.junk.remover.storage.boost.domain.models.DailyUsage
import com.phone.cleaner.junk.remover.storage.boost.domain.repo.BatteryUsageRepository
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.states.BatteryUsageStatus
import com.phone.cleaner.junk.remover.storage.boost.util.usage.UsageDay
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
