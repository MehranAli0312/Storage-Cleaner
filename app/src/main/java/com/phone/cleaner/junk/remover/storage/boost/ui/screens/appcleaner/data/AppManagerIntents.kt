package com.phone.cleaner.junk.remover.storage.boost.ui.screens.appcleaner.data

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings

private const val PACKAGE_SCHEME = "package"

internal fun uninstallIntent(packageName: String): Intent =
    Intent(Intent.ACTION_DELETE, Uri.fromParts(PACKAGE_SCHEME, packageName, null))

internal fun Context.openApp(packageName: String) {
    val launchIntent = packageManager.getLaunchIntentForPackage(packageName) ?: return
    runCatching { startActivity(launchIntent) }
}

internal fun Context.openAppDetails(packageName: String) {
    runCatching {
        startActivity(
            Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts(PACKAGE_SCHEME, packageName, null)),
        )
    }
}
