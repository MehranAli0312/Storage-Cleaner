package com.phone.cleaner.junk.remover.storage.boost.util

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings

private const val ACTION_APP_DATA_USAGE = "android.settings.APP_DATA_USAGE"

private const val ACTION_DATA_USAGE_SETTINGS = "android.settings.DATA_USAGE_SETTINGS"

private const val SETTINGS_PACKAGE = "com.android.settings"
private const val APP_DATA_USAGE_ACTIVITY = "com.android.settings.Settings\$AppDataUsageActivity"

private const val EXTRA_PACKAGE_UID = "uid"
private const val EXTRA_PACKAGE_NAME = "package"

fun Context.openAppDataUsageSettings(packageName: String) {
    val uri = Uri.fromParts("package", packageName, null)
    val uid = runCatching { packageManager.getApplicationInfo(packageName, 0).uid }.getOrNull()

    fun perAppIntent(action: String) = Intent(action).apply {
        data = uri
        putExtra(EXTRA_PACKAGE_NAME, packageName)
        if (uid != null) putExtra(EXTRA_PACKAGE_UID, uid)
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }

    val candidates = listOf(
        perAppIntent(ACTION_APP_DATA_USAGE),
        perAppIntent(Settings.ACTION_IGNORE_BACKGROUND_DATA_RESTRICTIONS_SETTINGS),
        perAppIntent(ACTION_APP_DATA_USAGE).setComponent(
            ComponentName(SETTINGS_PACKAGE, APP_DATA_USAGE_ACTIVITY),
        ),
        Intent(ACTION_DATA_USAGE_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
    )

    val opened = candidates.any { runCatching { startActivity(it) }.isSuccess }
    if (!opened) openAppDetailsSettings(packageName)
}
