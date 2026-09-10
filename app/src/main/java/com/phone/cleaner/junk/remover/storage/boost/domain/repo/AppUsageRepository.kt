package com.phone.cleaner.junk.remover.storage.boost.domain.repo

import com.phone.cleaner.junk.remover.storage.boost.domain.models.AppUsageBreakdown
import com.phone.cleaner.junk.remover.storage.boost.domain.models.AppUsageSeries
import com.phone.cleaner.junk.remover.storage.boost.domain.models.DayUsageReport
import com.phone.cleaner.junk.remover.storage.boost.domain.models.DayUsageTotals
import com.phone.cleaner.junk.remover.storage.boost.util.usage.UsageDay
import com.phone.cleaner.junk.remover.storage.boost.util.usage.UsageWeek

interface AppUsageRepository {

    fun isUsageAccessGranted(): Boolean

    fun isNotificationAccessGranted(): Boolean

    suspend fun getDayReport(day: UsageDay): DayUsageReport

    suspend fun getWeekTotals(week: UsageWeek): List<DayUsageTotals>

    suspend fun getAppSeries(
        packageName: String,
        day: UsageDay,
        breakdown: AppUsageBreakdown,
    ): AppUsageSeries
}
