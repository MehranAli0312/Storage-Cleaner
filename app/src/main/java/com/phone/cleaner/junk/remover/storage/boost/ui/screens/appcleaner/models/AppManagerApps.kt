package com.phone.cleaner.junk.remover.storage.boost.ui.screens.appcleaner.models

import com.phone.cleaner.junk.remover.storage.boost.domain.models.AppInfo
import java.text.Collator
import java.util.concurrent.TimeUnit

private const val BYTES_PER_KB = 1024L
private val RARE_AFTER_MS = TimeUnit.DAYS.toMillis(7)
private val UNUSED_AFTER_MS = TimeUnit.DAYS.toMillis(30)

val AppInfo.sizeBytes: Long
    get() = sizeKb.toLong() * BYTES_PER_KB

fun AppInfo.usageBucket(nowMs: Long): AppUsageBucket {
    val installedLongAgo = firstInstallTimeMs <= 0L || nowMs - firstInstallTimeMs >= UNUSED_AFTER_MS
    val idleMs = if (lastUsedTimeMs > 0L) nowMs - lastUsedTimeMs else Long.MAX_VALUE
    return when {
        idleMs >= UNUSED_AFTER_MS && installedLongAgo -> AppUsageBucket.UNUSED
        idleMs >= RARE_AFTER_MS -> AppUsageBucket.RARE
        else -> AppUsageBucket.ACTIVE
    }
}

fun List<AppInfo>.unusedApps(nowMs: Long): List<AppInfo> =
    filter { it.usageBucket(nowMs) == AppUsageBucket.UNUSED }

fun List<AppInfo>.forTab(tab: AppManagerTab, nowMs: Long): List<AppInfo> = when (tab) {
    AppManagerTab.LARGEST -> sortedByDescending { it.sizeBytes }
    AppManagerTab.UNUSED -> unusedApps(nowMs).sortedByDescending { it.sizeBytes }
    AppManagerTab.RECENT -> sortedByDescending { it.lastUsedTimeMs }
    AppManagerTab.NAME -> {
        val collator = Collator.getInstance()
        sortedWith { first, second -> collator.compare(first.appName, second.appName) }
    }
}
