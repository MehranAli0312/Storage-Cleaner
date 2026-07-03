package com.example.alldoccompose.domain.mapper

import com.example.alldoccompose.domain.models.AppInfo
import com.example.alldoccompose.domain.models.CleanableItem
import com.example.alldoccompose.domain.models.JunkFile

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
