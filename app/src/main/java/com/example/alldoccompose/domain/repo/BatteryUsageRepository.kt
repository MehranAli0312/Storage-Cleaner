package com.example.alldoccompose.domain.repo

import com.example.alldoccompose.domain.models.DailyUsage
import com.example.alldoccompose.ui.screens.states.BatteryUsageStatus
import com.example.alldoccompose.util.usage.UsageDay
import kotlinx.coroutines.flow.Flow

interface BatteryUsageRepository {

    fun isUsageAccessGranted(): Boolean

    /** Throws when the platform does not expose usage statistics on this device. */
    suspend fun getDailyUsage(day: UsageDay): DailyUsage

    fun observeBatteryStatus(): Flow<BatteryUsageStatus>
}
