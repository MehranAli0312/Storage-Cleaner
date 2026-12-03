package com.phone.cleaner.junk.remover.storage.boost.permission

class PendingPermissionRequest(
    val permission: AppPermission,
    val route: String,
    val onGranted: () -> Unit,
    val onBlocked: (AppPermission) -> Unit,
    val isOptional: Boolean = false,
    val skippedOptional: Set<AppPermission> = emptySet(),
)
