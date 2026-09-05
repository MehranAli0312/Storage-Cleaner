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

    /** Card shows only for the permission the user last tried to use (or tab default). */
    val showNotice: Boolean get() = !isGranted(activePermission)
}

class AppPermissionManager(
    private val appContext: Context,
) {
    private val _uiState = MutableStateFlow(AppPermissionUiState())
    val uiState: StateFlow<AppPermissionUiState> = _uiState.asStateFlow()

    fun refresh() {
        val grantedMap = AppPermission.allPermissions.associateWith { permission ->
            AppPermissionChecker.isGranted(appContext, permission)
        }
        _uiState.update { state ->
            state.copy(grantedPermissions = grantedMap)
        }
    }

    fun runWithPermission(permission: AppPermission, onGranted: () -> Unit) {
        runWithPermissions(listOf(permission), onGranted)
    }

    fun runWithPermissions(permissions: List<AppPermission>, onGranted: () -> Unit) {
        val missing = permissions.firstOrNull { !AppPermissionChecker.isGranted(appContext, it) }
        if (missing == null) {
            onGranted()
        } else {
            requestAttention(missing)
        }
    }

    fun runWithAllFilesAccess(onGranted: () -> Unit) {
        runWithPermission(AppPermission.AllFilesAccess, onGranted)
    }

    fun runWithUsageAccess(onGranted: () -> Unit) {
        runWithPermission(AppPermission.UsageAccess, onGranted)
    }

    fun runWithRoute(route: String, onGranted: () -> Unit) {
        runWithPermissions(AppPermissionRoutes.permissionsForRoute(route), onGranted)
    }

    /** Switch card + pulse when user taps a blocked action. */
    fun requestAttention(permission: AppPermission) {
        setActivePermission(permission, pulse = true)
    }

    /**
     * Reset card to All Files when landing on a bottom tab.
     * If All Files is missing the card shows that; otherwise the card stays hidden
     * until the user taps a feature that needs another permission.
     */
    fun syncNoticeForTab() {
        setActivePermission(AppPermission.AllFilesAccess, pulse = false)
    }

    fun openPermissionSettings(
        context: Context,
        permission: AppPermission = _uiState.value.activePermission,
    ) {
        AppPermissionLauncher.createSettingsIntent(context, permission)?.let { intent ->
            context.startActivity(intent)
        }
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
