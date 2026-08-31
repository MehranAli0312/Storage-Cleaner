package com.phone.cleaner.junk.remover.storage.boost.domain.models

import android.graphics.drawable.Drawable

data class AppInfo(
    val appName: String = "",
    val path: String = "",
    val packageName: String = "",
    val icon: Drawable? = null,
    val sizeKb: Int = 0,
    val installed: Boolean = true,
    val lastUsedLabel: String = "",
    val lastUsedTimeMs: Long = 0L,
    val readableDate: String = "",
    val dateModifiedRaw: Long = 0L,
    val isSystemApp: Boolean = false,
    /** False for persistent/device-admin packages the system refuses to force stop. */
    val canForceStop: Boolean = true,
    val versionName: String = "",
    val versionCode: Long = 0L,
    val lastUpdateTimeMs: Long = 0L,
    val isForceStopped: Boolean = false,
    val isRecentlyActive: Boolean = true,
)
