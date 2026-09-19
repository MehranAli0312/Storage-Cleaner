package com.phone.cleaner.junk.remover.storage.boost.domain.mapper

import com.phone.cleaner.junk.remover.storage.boost.domain.models.AppCache
import com.phone.cleaner.junk.remover.storage.boost.domain.models.AppInfo
import com.phone.cleaner.junk.remover.storage.boost.domain.models.BrowserApp
import com.phone.cleaner.junk.remover.storage.boost.domain.models.CleanableItem
import com.phone.cleaner.junk.remover.storage.boost.domain.models.JunkFile

fun AppInfo.toCleanableItem(): CleanableItem = CleanableItem(
    id = path,
    title = appName,
    sizeBytes = sizeKb.toLong() * 1024L,
    icon = icon,
    isInstalledApk = installed,
)

fun JunkFile.toCleanableItem(): CleanableItem = CleanableItem(
    id = path,
    title = name,
    sizeBytes = sizeBytes,
    cleanEmptyDescendantsOnly = cleanEmptyDescendantsOnly,
)

fun AppCache.toCleanableItem(): CleanableItem = CleanableItem(
    id = packageName,
    title = appName,
    sizeBytes = cacheBytes,
    icon = icon,
)

fun BrowserApp.toCleanableItem(): CleanableItem = CleanableItem(
    id = packageName,
    title = appName,
    sizeBytes = 0L,
    icon = icon,
)

fun List<CleanableItem>.totalSizeBytes(): Long = sumOf { it.sizeBytes }
