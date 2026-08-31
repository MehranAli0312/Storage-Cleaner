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

/**
 * Joins the platform's traffic accounting to the apps already known to the rest of the app.
 *
 * The kernel counts bytes against a UID, not a package, so the installed-app list is what
 * turns a UID back into something with a name and an icon. Nothing is scanned twice: this
 * reuses [InstalledAppsScanner] rather than enumerating packages again.
 */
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

        // The three reads are independent, and the daily one is a query per day, so they
        // are worth running together rather than in sequence.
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

    /**
     * Resolves UID totals onto installed apps, largest first.
     *
     * Packages sharing a UID are credited with that UID's traffic once, to the first of
     * them that is installed — the platform cannot split it any finer, and counting it
     * against each of them would inflate the total. Apps with nothing to show are dropped
     * rather than listed at zero.
     */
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
