package com.phone.cleaner.junk.remover.storage.boost.ui.screens

import android.Manifest
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.phone.cleaner.junk.remover.storage.boost.data.contact.ContactPermissionHelper
import com.phone.cleaner.junk.remover.storage.boost.permission.AppPermission
import com.phone.cleaner.junk.remover.storage.boost.permission.AppPermissionChecker
import com.phone.cleaner.junk.remover.storage.boost.notification.daily.NotificationPermissionStep
import com.phone.cleaner.junk.remover.storage.boost.notification.daily.NotificationStateStore
import com.phone.cleaner.junk.remover.storage.boost.permission.AppPermissionManager
import com.phone.cleaner.junk.remover.storage.boost.permission.AppPermissionRoutes
import com.phone.cleaner.junk.remover.storage.boost.permission.LocalAppPermissionManager
import com.phone.cleaner.junk.remover.storage.boost.permission.StoragePermissionCompat
import com.phone.cleaner.junk.remover.storage.boost.ui.common.getActivity
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.DashboardNavGraph
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.NavRoute
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.acceptNavigationClick
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.bottomBarRoutes
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.bottomBar.BottomNavItem
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.bottomBar.DashboardBottomBar
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.bottomBar.InScreenBottomBar
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.bottomBar.LocalInScreenBottomBar
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.bottomSheet.ExitPopUp
import com.phone.cleaner.junk.remover.storage.boost.ui.vm.NotificationConsentViewModel
import com.phone.cleaner.junk.remover.storage.boost.widget.WidgetNavigation
import kotlinx.coroutines.launch
import org.koin.compose.koinInject

@Composable
fun DashboardScreen(
    navParentController: NavHostController,
    permissionManager: AppPermissionManager = koinInject(),
    notificationStateStore: NotificationStateStore = koinInject(),
    notificationViewModel: NotificationConsentViewModel = koinInject(),
) {
    val context = LocalContext.current
    val activity = getActivity()
    val navController = rememberNavController()
    val currentBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = currentBackStackEntry?.destination?.route
    val permissionUiState by permissionManager.uiState.collectAsStateWithLifecycle()

    val showExitDialog = rememberSaveable {
        mutableStateOf(false)
    }

    val contactsPermissionAttempted = rememberSaveable {
        mutableStateOf(false)
    }

    val mediaPermissionAttempted = rememberSaveable {
        mutableStateOf(false)
    }

    val audioPermissionAttempted = rememberSaveable {
        mutableStateOf(false)
    }

    val permissionAttempts = mapOf(
        AppPermission.MediaAccess to mediaPermissionAttempted,
        AppPermission.AudioAccess to audioPermissionAttempted,
        AppPermission.ReadContacts to contactsPermissionAttempted,
    )

    val startupPermissionsRequested = rememberSaveable {
        mutableStateOf(false)
    }

    fun onRuntimePermissionResult(permission: AppPermission) {
        permissionAttempts.getValue(permission).value = true
        permissionManager.completeRuntimeRequest(
            permission = permission,
            canAskAgain = activity != null && AppPermissionChecker.shouldRequestRuntime(
                activity = activity,
                permission = permission,
                hasAttemptedRequest = true,
            ),
        )
    }

    val coroutineScope = rememberCoroutineScope()

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) {
        notificationViewModel.refreshPermission()
    }

    fun requestStartupNotificationPermission() {
        coroutineScope.launch {
            if (notificationViewModel.startupPermissionStep() ==
                NotificationPermissionStep.SYSTEM_DIALOG
            ) {
                notificationViewModel.markPermissionAsked()
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    val startupMediaPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions(),
    ) {
        mediaPermissionAttempted.value = true
        permissionManager.refresh()
        requestStartupNotificationPermission()
    }

    val mediaPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions(),
    ) {
        onRuntimePermissionResult(AppPermission.MediaAccess)
    }

    val audioPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions(),
    ) {
        onRuntimePermissionResult(AppPermission.AudioAccess)
    }

    val contactsPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions(),
    ) {
        onRuntimePermissionResult(AppPermission.ReadContacts)
    }

    fun launchRuntimePermissionRequest(permission: AppPermission): Boolean {
        val canRequest = activity != null && AppPermissionChecker.shouldRequestRuntime(
            activity = activity,
            permission = permission,
            hasAttemptedRequest = permissionAttempts.getValue(permission).value,
        )
        if (canRequest) {
            when (permission) {
                AppPermission.MediaAccess ->
                    mediaPermissionLauncher.launch(StoragePermissionCompat.mediaPermissionRequest)

                AppPermission.AudioAccess ->
                    audioPermissionLauncher.launch(StoragePermissionCompat.requiredAudioPermissions)

                AppPermission.ReadContacts ->
                    contactsPermissionLauncher.launch(ContactPermissionHelper.readWritePermissions)
            }
        }
        return canRequest
    }

    val pendingPermissionRequest by permissionManager.pendingRequest.collectAsStateWithLifecycle()

    LaunchedEffect(pendingPermissionRequest) {
        if (pendingPermissionRequest == null) return@LaunchedEffect
        val permission = permissionManager.startPendingRequest() ?: return@LaunchedEffect
        if (!launchRuntimePermissionRequest(permission)) {
            permissionManager.completeRuntimeRequest(permission, canAskAgain = false)
        }
    }

    LaunchedEffect(Unit) {
        permissionManager.refresh()
    }

    LaunchedEffect(Unit) {
        if (startupPermissionsRequested.value) return@LaunchedEffect
        startupPermissionsRequested.value = true
        if (StoragePermissionCompat.hasStorageAccess(context)) {
            requestStartupNotificationPermission()
        } else {
            startupMediaPermissionLauncher.launch(StoragePermissionCompat.mediaPermissionRequest)
        }
    }

    LaunchedEffect(permissionUiState.grantedPermissions) {
        permissionAttempts.forEach { (permission, attempted) ->
            if (permissionUiState.isGranted(permission)) attempted.value = false
        }
    }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner, permissionManager) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                permissionManager.refresh()
                notificationViewModel.refreshPermission()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    DisposableEffect(navController, permissionManager) {
        WidgetNavigation.onNavigateRequest = { route ->
            permissionManager.runWithRoute(route) {
                navController.navigate(route) {
                    launchSingleTop = true
                }
            }
        }
        WidgetNavigation.consumePendingDestination()?.let { route ->
            permissionManager.runWithRoute(route) {
                navController.navigate(route) {
                    launchSingleTop = true
                }
            }
        }
        onDispose {
            WidgetNavigation.onNavigateRequest = null
        }
    }

    LaunchedEffect(currentRoute) {
        if (currentRoute in bottomBarRoutes) {
            permissionManager.syncNoticeForTab()
        }
        currentRoute?.let { route ->
            runCatching { notificationStateStore.recordRouteVisited(route) }
        }
    }

    ExitPopUp(showExitDialog) {
        showExitDialog.value = false
        activity?.finishAffinity()
    }

    BackHandler {
        when {
            currentRoute == NavRoute.HomeScreenRoute.route -> {
                showExitDialog.value = true
            }

            currentRoute in bottomBarRoutes -> {
                navController.navigate(NavRoute.HomeScreenRoute.route) {
                    popUpTo(navController.graph.id) {
                        saveState = true
                    }
                    launchSingleTop = true
                    restoreState = true
                }
            }

            else -> {
                if (!navController.popBackStack()) {
                    showExitDialog.value = true
                }
            }
        }
    }

    val visibleEntries by navController.visibleEntries.collectAsState()
    val visibleRoutes = visibleEntries.map { it.destination.route }
    val isBottomBarRouteVisible = visibleRoutes.any { it in bottomBarRoutes }
    val shouldShowBottomBar = isBottomBarRouteVisible && visibleRoutes.all { it in bottomBarRoutes }

    val onPermissionGoClick: () -> Unit = {
        if (navController.acceptNavigationClick() &&
            !launchRuntimePermissionRequest(permissionUiState.activePermission)
        ) {
            permissionManager.openPermissionSettings(context)
        }
    }

    val onBeforeBottomNavigate: (BottomNavItem) -> Boolean = { item ->
        val permission = AppPermissionRoutes.permissionForRoute(item.route)
        if (permission != null &&
            !AppPermissionChecker.isGranted(context, permission)
        ) {
            permissionManager.requestAttention(permission)
        }
        true
    }

    val bottomBar: @Composable (NavDestination?) -> Unit = { destination ->
        DashboardBottomBar(
            navController = navController,
            destination = destination,
            permissionUiState = permissionUiState,
            onPermissionGoClick = onPermissionGoClick,
            onBeforeNavigate = onBeforeBottomNavigate,
        )
    }

    val inScreenBottomBar = InScreenBottomBar(
        isVisible = isBottomBarRouteVisible && !shouldShowBottomBar,
        content = bottomBar,
    )

    CompositionLocalProvider(
        LocalAppPermissionManager provides permissionManager,
        LocalInScreenBottomBar provides inScreenBottomBar,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
        ) {
            Box(modifier = Modifier.weight(1f)) {
                DashboardNavGraph(
                    navController = navController,
                )
            }

            if (shouldShowBottomBar) {
                DashboardBottomBar(
                    navController = navController,
                    destination = currentBackStackEntry?.destination,
                    permissionUiState = permissionUiState,
                    onPermissionGoClick = onPermissionGoClick,
                    onBeforeNavigate = onBeforeBottomNavigate,
                )
            }
        }
    }
}
