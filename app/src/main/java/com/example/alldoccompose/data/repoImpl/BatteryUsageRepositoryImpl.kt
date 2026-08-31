package com.example.alldoccompose.data.repoImpl

import com.example.alldoccompose.data.local.BatteryUsageDataSource
import com.example.alldoccompose.data.local.BatteryUsageStatusSource
import com.example.alldoccompose.domain.models.DailyUsage
import com.example.alldoccompose.domain.repo.BatteryUsageRepository
import com.example.alldoccompose.ui.screens.states.BatteryUsageStatus
import com.example.alldoccompose.util.usage.UsageDay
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
