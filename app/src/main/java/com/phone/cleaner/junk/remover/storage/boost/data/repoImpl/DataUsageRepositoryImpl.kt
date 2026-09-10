package com.phone.cleaner.junk.remover.storage.boost.data.repoImpl

import android.content.Context
import com.phone.cleaner.junk.remover.storage.boost.data.local.InstalledAppsScanner
import com.phone.cleaner.junk.remover.storage.boost.data.local.dataUsage.NetworkUsageDataSource
import com.phone.cleaner.junk.remover.storage.boost.domain.models.AppDataUsage
import com.phone.cleaner.junk.remover.storage.boost.domain.models.AppInfo
import com.phone.cleaner.junk.remover.storage.boost.domain.models.DataUsageReport
import com.phone.cleaner.junk.remover.storage.boost.domain.models.NetworkType
import com.phone.cleaner.junk.remover.storage.boost.domain.models.UsagePeriod
import com.phone.cleaner.junk.remover.storage.boost.domain.models.UsageRangeFactory
import com.phone.cleaner.junk.remover.storage.boost.domain.repo.DataUsageRepository
import com.phone.cleaner.junk.remover.storage.boost.permission.UsageAccessHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext

class DataUsageRepositoryImpl(
    private val context: Context,
    private val networkUsageDataSource: NetworkUsageDataSource,
    private val installedAppsScanner: InstalledAppsScanner,
    private val nowProvider: () -> Long = System::currentTimeMillis,
) : DataUsageRepository {

    override fun isUsageAccessGranted(): Boolean =
        UsageAccessHelper.isGranted(context)

    override suspend fun getReport(
        networkType: NetworkType,
        period: UsagePeriod,
    ): DataUsageReport = withContext(Dispatchers.IO) {
        val range = UsageRangeFactory.rangeFor(period, nowProvider())

        coroutineScope {
            val totalBytes = async { networkUsageDataSource.totalBytes(networkType, range) }
            val dailyBytes = async { networkUsageDataSource.dailyBytes(networkType, range) }
            val bytesByUid = async { networkUsageDataSource.bytesByUid(networkType, range) }
            val installedApps = async { installedAppsScanner.getAllApps() }

            DataUsageReport(
                totalBytes = totalBytes.await(),
                dailyBytes = dailyBytes.await(),
                apps = attributeToApps(bytesByUid.await(), installedApps.await()),
            )
        }
    }

    private fun attributeToApps(
        bytesByUid: Map<Int, Long>,
        installedApps: List<AppInfo>,
    ): List<AppDataUsage> {
        if (bytesByUid.isEmpty() || installedApps.isEmpty()) return emptyList()

        val packageManager = context.packageManager
        val appsByPackage = installedApps.associateBy { it.packageName }

        return bytesByUid
            .asSequence()
            .filter { (_, bytes) -> bytes > 0L }
            .mapNotNull { (uid, bytes) ->
                val app = runCatching { packageManager.getPackagesForUid(uid) }
                    .getOrNull()
                    .orEmpty()
                    .firstNotNullOfOrNull { packageName -> appsByPackage[packageName] }
                    ?: return@mapNotNull null

                AppDataUsage(app = app, bytes = bytes)
            }
            .sortedByDescending { it.bytes }
            .toList()
    }
}
