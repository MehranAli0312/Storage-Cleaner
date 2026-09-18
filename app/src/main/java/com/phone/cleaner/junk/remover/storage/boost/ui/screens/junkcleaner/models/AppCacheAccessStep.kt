package com.phone.cleaner.junk.remover.storage.boost.ui.screens.junkcleaner.models

import android.content.Context
import com.phone.cleaner.junk.remover.storage.boost.accessibility.CleanerAccessibilityStatus
import com.phone.cleaner.junk.remover.storage.boost.permission.UsageAccessHelper

enum class AppCacheAccessStep {
    UsageAccess,
    Accessibility;

    companion object {
        fun next(context: Context): AppCacheAccessStep? = when {
            !UsageAccessHelper.isGranted(context) -> UsageAccess
            !CleanerAccessibilityStatus.isEnabled(context) -> Accessibility
            else -> null
        }
    }
}
