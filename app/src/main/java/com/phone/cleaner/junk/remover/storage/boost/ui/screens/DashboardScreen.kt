package com.phone.cleaner.junk.remover.storage.boost.ui.screens

import android.Manifest
import android.os.Build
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
import androidx.compose.runtime.movableContentOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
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
import com.phone.cleaner.junk.remover.storage.boost.ads.BottomAdSlot
import com.phone.cleaner.junk.remover.storage.boost.ads.InnerInterstitialAds
import com.phone.cleaner.junk.remover.storage.boost.ads.ScreenBottomAd
import com.phone.cleaner.junk.remover.storage.boost.ads.rememberBottomAdSlot
import com.phone.cleaner.junk.remover.storage.boost.data.contact.ContactPermissionHelper
import com.phone.cleaner.junk.remover.storage.boost.data.local.calendar.CalendarPermissionHelper
import com.phone.cleaner.junk.remover.storage.boost.permission.AppPermission
import com.phone.cleaner.junk.remover.storage.boost.permission.AppPermissionChecker
import com.phone.cleaner.junk.remover.storage.boost.notification.daily.NotificationPermissionStep
import com.phone.cleaner.junk.remover.storage.boost.notification.daily.NotificationStateStore
import com.phone.cleaner.junk.remover.storage.boost.permission.AppPermissionManager
import com.phone.cleaner.junk.remover.storage.boost.permission.AppPermissionRoutes
import com.phone.cleaner.junk.remover.storage.boost.permission.LocalAppPermissionManager
import com.phone.cleaner.junk.remover.storage.boost.permission.StoragePermissionCompat
import com.phone.cleaner.junk.remover.storage.boost.ui.common.getActivity
import com.phone.cleaner.junk.remover.storage.boost.ui.firebaseRemote.BottomAdPosition
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.DashboardNavGraph
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.NavRoute
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.acceptNavigationClick
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.bottomBarRoutes
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.adbreak.AdBreakScreen
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.bottomBar.BottomNavItem
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.bottomBar.DashboardBottomBar
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.bottomBar.InScreenBottomBar
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.bottomBar.LocalInScreenBottomBar
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.bottomSheet.ExitPopUp
import com.phone.cleaner.junk.remover.storage.boost.ui.vm.NotificationConsentViewModel
import com.phone.cleaner.junk.remover.storage.boost.widget.WidgetNavigation
import org.koin.compose.koinInject

@Composable
fun DashboardScreen(
    navParentController: NavHostController,
    permissionManager: AppPermissionManager = koinInject(),
    notificationStateStore: NotificationStateStore = koinInject(),
    notificationViewModel: NotificationConsentViewModel = koinInject(),
    innerInterstitialAds: InnerInterstitialAds = koinInject(),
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

    val calendarPermissionAttempted = rememberSaveable {
        mutableStateOf(false)
    }

    val legacyStoragePermissionAttempted = rememberSaveable {
        mutableStateOf(false)
    }

    val legacyStorageLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions(),
    ) {
        legacyStoragePermissionAttempted.value = true
        permissionManager.refresh()
    }

    val contactsPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions(),
    ) {
        contactsPermissionAttempted.value = true
        permissionManager.refresh()
    }

    val calendarPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions(),
    ) {
        calendarPermissionAttempted.value = true
        permissionManager.refresh()
    }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) {
        notificationViewModel.refreshPermission()
    }

    LaunchedEffect(Unit) {
        permissionManager.refresh()
    }

    LaunchedEffect(Unit) {
        if (notificationViewModel.startupPermissionStep() ==
            NotificationPermissionStep.SYSTEM_DIALOG
        ) {
            notificationViewModel.markPermissionAsked()
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    LaunchedEffect(permissionUiState.grantedPermissions[AppPermission.AllFilesAccess]) {
        if (permissionUiState.isGranted(AppPermission.AllFilesAccess)) {
            legacyStoragePermissionAttempted.value = false
        }
    }

    LaunchedEffect(permissionUiState.grantedPermissions[AppPermission.ReadContacts]) {
        if (permissionUiState.isGranted(AppPermission.ReadContacts)) {
            contactsPermissionAttempted.value = false
        }
    }

    LaunchedEffect(permissionUiState.grantedPermissions[AppPermission.CalendarAccess]) {
        if (permissionUiState.isGranted(AppPermission.CalendarAccess)) {
            calendarPermissionAttempted.value = false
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

    AdBreakScreen(
        onRemoveAdsClick = {
            navController.navigate(NavRoute.ProScreenRoute.route) {
                launchSingleTop = true
            }
        },
    )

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

    LaunchedEffect(innerInterstitialAds) { innerInterstitialAds.startCapping() }

    val bottomAdSlot = rememberBottomAdSlot(isBottomBarVisible = shouldShowBottomBar)
    val adBelowBottomBar = bottomAdSlot?.position == BottomAdPosition.BelowBottomBar
    val bottomAd = remember {
        movableContentOf { slot: BottomAdSlot, applyNavigationBarInsets: Boolean ->
            ScreenBottomAd(slot = slot, applyNavigationBarInsets = applyNavigationBarInsets)
        }
    }

    val onPermissionGoClick: () -> Unit = {
        if (navController.acceptNavigationClick()) {
            when (permissionUiState.activePermission) {
                AppPermission.AllFilesAccess -> {
                    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R &&
                        activity != null &&
                        AppPermissionChecker.shouldRequestLegacyStorageRuntime(
                            activity = activity,
                            hasAttemptedRequest = legacyStoragePermissionAttempted.value,
                        )
                    ) {
                        legacyStorageLauncher.launch(StoragePermissionCompat.legacyStoragePermissions)
                    } else {
                        permissionManager.openPermissionSettings(context)
                    }
                }

                AppPermission.ModifySystemSettings -> {
                    permissionManager.openPermissionSettings(context)
                }

                AppPermission.ReadContacts -> {
                    if (activity != null &&
                        AppPermissionChecker.shouldRequestContactsRuntime(
                            activity = activity,
                            hasAttemptedRequest = contactsPermissionAttempted.value,
                        )
                    ) {
                        contactsPermissionLauncher.launch(
                            ContactPermissionHelper.readWritePermissions,
                        )
                    } else {
                        permissionManager.openPermissionSettings(context)
                    }
                }

                AppPermission.UsageAccess -> {
                    permissionManager.openPermissionSettings(context)
                }

                AppPermission.NotificationAccess -> {
                    permissionManager.openPermissionSettings(context)
                }

                AppPermission.CalendarAccess -> {
                    if (activity != null &&
                        AppPermissionChecker.shouldRequestCalendarRuntime(
                            activity = activity,
                            hasAttemptedRequest = calendarPermissionAttempted.value,
                        )
                    ) {
                        calendarPermissionLauncher.launch(
                            CalendarPermissionHelper.readWritePermissions,
                        )
                    } else {
                        permissionManager.openPermissionSettings(context)
                    }
                }
            }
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

            if (bottomAdSlot != null && !adBelowBottomBar) {
                bottomAd(bottomAdSlot, false)
            }

            if (shouldShowBottomBar) {
                DashboardBottomBar(
                    navController = navController,
                    destination = currentBackStackEntry?.destination,
                    permissionUiState = permissionUiState,
                    onPermissionGoClick = onPermissionGoClick,
                    onBeforeNavigate = onBeforeBottomNavigate,
                    applyNavigationBarInsets = !adBelowBottomBar,
                )
            }

            if (bottomAdSlot != null && adBelowBottomBar) {
                bottomAd(bottomAdSlot, true)
            }
        }
    }
}
