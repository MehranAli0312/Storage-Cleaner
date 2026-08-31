package com.phone.cleaner.junk.remover.storage.boost.permission

import androidx.compose.runtime.staticCompositionLocalOf

val LocalAppPermissionManager = staticCompositionLocalOf<AppPermissionManager> {
    error("AppPermissionManager is not provided")
}
