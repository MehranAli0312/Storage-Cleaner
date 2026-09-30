package com.phone.cleaner.junk.remover.storage.boost.permission

import android.content.Intent

data class PermissionSettingsRequest(
    val intent: Intent,
    val guide: PermissionGuide? = null,
)
