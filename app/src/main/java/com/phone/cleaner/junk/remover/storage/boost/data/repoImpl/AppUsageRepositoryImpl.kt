package com.phone.cleaner.junk.remover.storage.boost.data.repoImpl

import android.content.Context
import com.phone.cleaner.junk.remover.storage.boost.data.local.appUsage.AppUsageDataSource
import com.phone.cleaner.junk.remover.storage.boost.domain.models.AppUsageBreakdown
import com.phone.cleaner.junk.remover.storage.boost.domain.models.AppUsageSeries
import com.phone.cleaner.junk.remover.storage.boost.domain.models.DayUsageReport
import com.phone.cleaner.junk.remover.storage.boost.domain.models.DayUsageTotals
import com.phone.cleaner.junk.remover.storage.boost.domain.repo.AppUsageRepository
import com.phone.cleaner.junk.remover.storage.boost.permission.AppPermission
import com.phone.cleaner.junk.remover.storage.boost.permission.AppPermissionChecker
import com.phone.cleaner.junk.remover.storage.boost.util.usage.UsageDay
import com.phone.cleaner.junk.remover.storage.boost.util.usage.UsageWeek

class AppUsageRepositoryImpl(
    private val context: Context,
    private val appUsageDataSource: AppUsageDataSource,
) : AppUsageRepository {

    override fun isUsageAccessGranted(): Boolean = appUsageDataSource.isUsageAccessGranted()

    override fun isNotificationAccessGranted(): Boolean =
        AppPermissionChecker.isGranted(context, AppPermission.NotificationAccess)

    override suspend fun getDayReport(day: UsageDay): DayUsageReport =
        appUsageDataSource.loadDayReport(day)

    override suspend fun getWeekTotals(week: UsageWeek): List<DayUsageTotals> =
        appUsageDataSource.loadWeekTotals(week)

    override suspend fun getAppSeries(
        packageName: String,
        day: UsageDay,
        breakdown: AppUsageBreakdown,
    ): AppUsageSeries = appUsageDataSource.loadAppSeries(packageName, day, breakdown)
}
