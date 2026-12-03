package com.phone.cleaner.junk.remover.storage.boost.permission

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class AppPermissionUiState(
    val activePermission: AppPermission = AppPermission.MediaAccess,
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

    private val _pendingRequest = MutableStateFlow<PendingPermissionRequest?>(null)
    val pendingRequest: StateFlow<PendingPermissionRequest?> = _pendingRequest.asStateFlow()

    private var inFlightRequest: PendingPermissionRequest? = null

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

    fun requestForRoute(
        route: String,
        onBlocked: (AppPermission) -> Unit = ::requestAttention,
        onGranted: () -> Unit,
    ) {
        continueRequest(route, onGranted, onBlocked, skippedOptional = emptySet())
    }

    private fun continueRequest(
        route: String,
        onGranted: () -> Unit,
        onBlocked: (AppPermission) -> Unit,
        skippedOptional: Set<AppPermission>,
    ) {
        val missingRequired = AppPermissionRoutes.permissionsForRoute(route)
            .firstOrNull { !AppPermissionChecker.isGranted(appContext, it) }
        val missingOptional = AppPermissionRoutes.optionalPermissionsForRoute(route)
            .firstOrNull { !AppPermissionChecker.isGranted(appContext, it) && it !in skippedOptional }
        val next = missingRequired ?: missingOptional
        if (next == null) {
            onGranted()
        } else {
            _pendingRequest.value = PendingPermissionRequest(
                permission = next,
                route = route,
                onGranted = onGranted,
                onBlocked = onBlocked,
                isOptional = missingRequired == null,
                skippedOptional = skippedOptional,
            )
        }
    }

    private fun continueRequest(request: PendingPermissionRequest, skippedOptional: Set<AppPermission>) {
        continueRequest(request.route, request.onGranted, request.onBlocked, skippedOptional)
    }

    fun startPendingRequest(): AppPermission? {
        val request = _pendingRequest.value ?: return null
        _pendingRequest.value = null
        inFlightRequest = request
        return request.permission
    }

    fun completeRuntimeRequest(permission: AppPermission, canAskAgain: Boolean) {
        refresh()
        val request = inFlightRequest?.takeIf { it.permission == permission } ?: return
        inFlightRequest = null
        when {
            AppPermissionChecker.isGranted(appContext, permission) ->
                continueRequest(request, request.skippedOptional)

            request.isOptional -> continueRequest(request, request.skippedOptional + permission)

            !canAskAgain -> request.onBlocked(permission)
        }
    }

    fun requestAttention(permission: AppPermission) {
        setActivePermission(permission, pulse = true)
    }

    fun syncNoticeForTab() {
        setActivePermission(AppPermission.MediaAccess, pulse = false)
    }

    fun openPermissionSettings(context: Context) {
        PermissionSettingsLauncher.open(
            context = context,
            requests = listOf(AppPermissionLauncher.createSettingsRequest(context)),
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
