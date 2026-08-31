package com.phone.cleaner.junk.remover.storage.boost.util

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings

/** The action AOSP's per-app data usage screen declares. Not in the public SDK. */
private const val ACTION_APP_DATA_USAGE = "android.settings.APP_DATA_USAGE"

/** The device-wide data usage list. Public only from API 28, so it stays a literal. */
private const val ACTION_DATA_USAGE_SETTINGS = "android.settings.DATA_USAGE_SETTINGS"

/** The activity behind those actions, for builds that keep it but drop the intent filter. */
private const val SETTINGS_PACKAGE = "com.android.settings"
private const val APP_DATA_USAGE_ACTIVITY = "com.android.settings.Settings\$AppDataUsageActivity"

/** How Settings' own fragment arguments name the app: `AppInfoBase.ARG_PACKAGE_UID` / `_NAME`. */
private const val EXTRA_PACKAGE_UID = "uid"
private const val EXTRA_PACKAGE_NAME = "package"

/**
 * Opens the system's per-app network usage screen for [packageName] — "Mobile data & Wi-Fi",
 * "App data usage" or whatever the build calls it.
 *
 * No single action reaches that screen on every Android version and OEM skin, so the
 * candidates are tried most specific first and the first one that starts wins:
 *
 * 1. the AOSP per-app action, which is what recent stock builds answer;
 * 2. the public background-data action, which AOSP routes to the same activity and which
 *    covers builds that never declared the action above;
 * 3. that activity by name, for skins that kept the screen but not its intent filter;
 * 4. the device-wide data usage list — still data usage, one tap from the app.
 *
 * App info is used only when the build exposes no data usage screen at all.
 *
 * Settings needs the app's uid as well as its name: the screen keys off the uid and closes
 * itself when it cannot work one out, so both are passed along with the `package:` uri.
 */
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

    // A missing activity throws ActivityNotFoundException, an unexported one SecurityException.
    val opened = candidates.any { runCatching { startActivity(it) }.isSuccess }
    if (!opened) openAppDetailsSettings(packageName)
}
