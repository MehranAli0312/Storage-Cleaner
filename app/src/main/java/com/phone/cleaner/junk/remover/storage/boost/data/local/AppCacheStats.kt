package com.phone.cleaner.junk.remover.storage.boost.data.local

import android.app.usage.StorageStats
import android.app.usage.StorageStatsManager
import android.content.Context
import android.os.Build
import android.os.Process
import android.os.storage.StorageManager
import com.phone.cleaner.junk.remover.storage.boost.permission.UsageAccessHelper

object AppCacheStats {

    fun cacheBytes(context: Context, packageName: String): Long? =
        queryStats(context, packageName)?.cacheBytes

    fun appDataBytes(context: Context, packageName: String): Long? =
        queryStats(context, packageName)?.dataBytes

    private fun queryStats(context: Context, packageName: String): StorageStats? {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return null
        if (!UsageAccessHelper.isGranted(context)) return null

        val statsManager = context.getSystemService(Context.STORAGE_STATS_SERVICE)
            as? StorageStatsManager ?: return null

        return runCatching {
            statsManager.queryStatsForPackage(
                StorageManager.UUID_DEFAULT,
                packageName,
                Process.myUserHandle(),
            )
        }.getOrNull()
    }
}
