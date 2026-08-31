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

/**
 * Everything App Usage reports comes from one data source; this only decides what the
 * screens are allowed to ask for.
 *
 * The two permissions are kept apart on purpose. Usage Access gates the whole feature —
 * without it the platform throws rather than returning zero. Notification access gates
 * one metric of three, so the other two stay usable while it is missing instead of the
 * screen refusing to show anything.
 */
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
