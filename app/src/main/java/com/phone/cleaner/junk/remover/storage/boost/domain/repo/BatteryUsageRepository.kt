package com.phone.cleaner.junk.remover.storage.boost.domain.repo

import com.phone.cleaner.junk.remover.storage.boost.domain.models.DailyUsage
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.states.BatteryUsageStatus
import com.phone.cleaner.junk.remover.storage.boost.util.usage.UsageDay
import kotlinx.coroutines.flow.Flow

interface BatteryUsageRepository {

    fun isUsageAccessGranted(): Boolean

    /** Throws when the platform does not expose usage statistics on this device. */
    suspend fun getDailyUsage(day: UsageDay): DailyUsage

    fun observeBatteryStatus(): Flow<BatteryUsageStatus>
}
