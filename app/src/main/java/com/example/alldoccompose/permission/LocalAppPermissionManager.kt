package com.example.alldoccompose.permission

import androidx.compose.runtime.staticCompositionLocalOf

val LocalAppPermissionManager = staticCompositionLocalOf<AppPermissionManager> {
    error("AppPermissionManager is not provided")
}
