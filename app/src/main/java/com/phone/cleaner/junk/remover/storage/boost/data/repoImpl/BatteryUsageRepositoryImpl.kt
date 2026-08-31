package com.phone.cleaner.junk.remover.storage.boost.data.repoImpl

import com.phone.cleaner.junk.remover.storage.boost.data.local.BatteryUsageDataSource
import com.phone.cleaner.junk.remover.storage.boost.data.local.BatteryUsageStatusSource
import com.phone.cleaner.junk.remover.storage.boost.domain.models.DailyUsage
import com.phone.cleaner.junk.remover.storage.boost.domain.repo.BatteryUsageRepository
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.states.BatteryUsageStatus
import com.phone.cleaner.junk.remover.storage.boost.util.usage.UsageDay
import kotlinx.coroutines.flow.Flow

class BatteryUsageRepositoryImpl(
    private val batteryUsageDataSource: BatteryUsageDataSource,
    private val batteryUsageStatusSource: BatteryUsageStatusSource,
) : BatteryUsageRepository {

    override fun isUsageAccessGranted(): Boolean =
        batteryUsageDataSource.isUsageAccessGranted()

    override suspend fun getDailyUsage(day: UsageDay): DailyUsage =
        batteryUsageDataSource.loadDailyUsage(day)

    override fun observeBatteryStatus(): Flow<BatteryUsageStatus> =
        batteryUsageStatusSource.observeStatus()
}
