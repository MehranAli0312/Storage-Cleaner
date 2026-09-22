package com.phone.cleaner.junk.remover.storage.boost.permission

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class AppPermissionUiState(
    val activePermission: AppPermission = AppPermission.AllFilesAccess,
    val grantedPermissions: Map<AppPermission, Boolean> = emptyMap(),
    val pulseTrigger: Int = 0,
) {
    fun isGranted(permission: AppPermission): Boolean = grantedPermissions[permission] == true

    val showNotice: Boolean get() = !isGranted(activePermission)
}

class AppPermissionManager(
    private val appContext: Context,
) {
    private val _uiState = MutableStateFlow(
        AppPermissionUiState(grantedPermissions = currentGrantedMap()),
    )
    val uiState: StateFlow<AppPermissionUiState> = _uiState.asStateFlow()

    fun refresh() {
        _uiState.update { state ->
            state.copy(grantedPermissions = currentGrantedMap())
        }
    }

    private fun currentGrantedMap(): Map<AppPermission, Boolean> =
        AppPermission.allPermissions.associateWith { permission ->
            AppPermissionChecker.isGranted(appContext, permission)
        }

    fun runWithPermissions(permissions: List<AppPermission>, onGranted: () -> Unit) {
        val missing = permissions.firstOrNull { !AppPermissionChecker.isGranted(appContext, it) }
        if (missing == null) {
            onGranted()
        } else {
            requestAttention(missing)
        }
    }

    fun runWithRoute(route: String, onGranted: () -> Unit) {
        runWithPermissions(AppPermissionRoutes.permissionsForRoute(route), onGranted)
    }

    fun requestAttention(permission: AppPermission) {
        setActivePermission(permission, pulse = true)
    }

    fun syncNoticeForTab() {
        setActivePermission(AppPermission.AllFilesAccess, pulse = false)
    }

    fun openPermissionSettings(
        context: Context,
        permission: AppPermission = _uiState.value.activePermission,
    ) {
        PermissionSettingsLauncher.open(
            context = context,
            requests = listOf(AppPermissionLauncher.createSettingsRequest(context, permission)),
        )
    }

    private fun setActivePermission(permission: AppPermission, pulse: Boolean) {
        _uiState.update { state ->
            state.copy(
                activePermission = permission,
                pulseTrigger = if (pulse) state.pulseTrigger + 1 else state.pulseTrigger,
            )
        }
    }
}
