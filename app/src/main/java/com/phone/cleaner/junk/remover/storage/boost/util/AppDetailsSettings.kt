package com.phone.cleaner.junk.remover.storage.boost.util

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings

/** Opens the system App info screen for [packageName]; no-op when the device has no such screen. */
fun Context.openAppDetailsSettings(packageName: String) {
    val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
        data = Uri.fromParts("package", packageName, null)
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    try {
        startActivity(intent)
    } catch (_: ActivityNotFoundException) {
        // Some devices hide the app details screen; nothing else to fall back to.
    }
}
