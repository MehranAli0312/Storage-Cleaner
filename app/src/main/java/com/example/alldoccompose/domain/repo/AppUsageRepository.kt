package com.example.alldoccompose.domain.repo

import com.example.alldoccompose.domain.models.AppUsageBreakdown
import com.example.alldoccompose.domain.models.AppUsageSeries
import com.example.alldoccompose.domain.models.DayUsageReport
import com.example.alldoccompose.domain.models.DayUsageTotals
import com.example.alldoccompose.util.usage.UsageDay
import com.example.alldoccompose.util.usage.UsageWeek

interface AppUsageRepository {

    /** Whether the platform will answer usage queries at all. */
    fun isUsageAccessGranted(): Boolean

    /**
     * Whether the notification tally is being kept. Screen time and times opened are
     * measured without it; notification counts simply do not exist while it is false.
     */
    fun isNotificationAccessGranted(): Boolean

    suspend fun getDayReport(day: UsageDay): DayUsageReport

    suspend fun getWeekTotals(week: UsageWeek): List<DayUsageTotals>

    suspend fun getAppSeries(
        packageName: String,
        day: UsageDay,
        breakdown: AppUsageBreakdown,
    ): AppUsageSeries
}
