package com.phone.cleaner.junk.remover.storage.boost.domain.usecase

import com.phone.cleaner.junk.remover.storage.boost.domain.models.AppUsageBreakdown
import com.phone.cleaner.junk.remover.storage.boost.domain.models.AppUsageSeries
import com.phone.cleaner.junk.remover.storage.boost.domain.models.DayUsageReport
import com.phone.cleaner.junk.remover.storage.boost.domain.models.DayUsageTotals
import com.phone.cleaner.junk.remover.storage.boost.domain.repo.AppUsageRepository
import com.phone.cleaner.junk.remover.storage.boost.util.usage.UsageDay
import com.phone.cleaner.junk.remover.storage.boost.util.usage.UsageWeek
import com.phone.cleaner.junk.remover.storage.boost.util.usage.UsageWeekFactory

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
