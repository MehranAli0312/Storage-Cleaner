package com.example.alldoccompose.data.repoImpl

import android.content.Context
import com.example.alldoccompose.data.local.appUsage.AppUsageDataSource
import com.example.alldoccompose.domain.models.AppUsageBreakdown
import com.example.alldoccompose.domain.models.AppUsageSeries
import com.example.alldoccompose.domain.models.DayUsageReport
import com.example.alldoccompose.domain.models.DayUsageTotals
import com.example.alldoccompose.domain.repo.AppUsageRepository
import com.example.alldoccompose.permission.AppPermission
import com.example.alldoccompose.permission.AppPermissionChecker
import com.example.alldoccompose.util.usage.UsageDay
import com.example.alldoccompose.util.usage.UsageWeek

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
