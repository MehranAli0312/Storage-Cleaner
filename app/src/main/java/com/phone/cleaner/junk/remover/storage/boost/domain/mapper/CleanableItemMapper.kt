package com.phone.cleaner.junk.remover.storage.boost.domain.mapper

import com.phone.cleaner.junk.remover.storage.boost.domain.models.AppInfo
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
)

fun List<CleanableItem>.totalSizeBytes(): Long = sumOf { it.sizeBytes }
