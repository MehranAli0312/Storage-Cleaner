package com.example.alldoccompose.domain.usecase

import com.example.alldoccompose.domain.models.AppUsageBreakdown
import com.example.alldoccompose.domain.models.AppUsageSeries
import com.example.alldoccompose.domain.models.DayUsageReport
import com.example.alldoccompose.domain.models.DayUsageTotals
import com.example.alldoccompose.domain.repo.AppUsageRepository
import com.example.alldoccompose.util.usage.UsageDay
import com.example.alldoccompose.util.usage.UsageWeek
import com.example.alldoccompose.util.usage.UsageWeekFactory

class GetAppUsageUseCase(
    private val repository: AppUsageRepository,
) {

    fun isUsageAccessGranted(): Boolean = repository.isUsageAccessGranted()

    fun isNotificationAccessGranted(): Boolean = repository.isNotificationAccessGranted()

    suspend fun dayReport(day: UsageDay): DayUsageReport = repository.getDayReport(day)

    /** The Sunday-to-Saturday totals the weekly chart is drawn from. */
    suspend fun weekTotals(day: UsageDay): List<DayUsageTotals> =
        repository.getWeekTotals(weekFor(day))

    suspend fun appSeries(
        packageName: String,
        day: UsageDay,
        breakdown: AppUsageBreakdown,
    ): AppUsageSeries = repository.getAppSeries(packageName, day, breakdown)

    fun weekFor(day: UsageDay): UsageWeek = UsageWeekFactory.weekContaining(day)
}
