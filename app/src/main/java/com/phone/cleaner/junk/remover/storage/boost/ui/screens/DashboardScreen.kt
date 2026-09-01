package com.phone.cleaner.junk.remover.storage.boost.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.phone.cleaner.junk.remover.storage.boost.data.contact.ContactPermissionHelper
import com.phone.cleaner.junk.remover.storage.boost.data.local.calendar.CalendarPermissionHelper
import com.phone.cleaner.junk.remover.storage.boost.permission.AppPermission
import com.phone.cleaner.junk.remover.storage.boost.permission.AppPermissionChecker
import com.phone.cleaner.junk.remover.storage.boost.notification.daily.NotificationPermissionStep
import com.phone.cleaner.junk.remover.storage.boost.notification.daily.NotificationStateStore
import com.phone.cleaner.junk.remover.storage.boost.permission.AppPermissionManager
import com.phone.cleaner.junk.remover.storage.boost.permission.AppPermissionRoutes
import com.phone.cleaner.junk.remover.storage.boost.permission.LocalAppPermissionManager
import com.phone.cleaner.junk.remover.storage.boost.permission.PermissionNoticeCard
import com.phone.cleaner.junk.remover.storage.boost.ui.common.getActivity
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.DashboardNavGraph
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.NavRoute
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.bottomBarRoutes
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.bottomBar.BottomNavigationBar
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.bottomSheet.ExitPopUp
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.GrayGeneric
import com.phone.cleaner.junk.remover.storage.boost.ui.vm.NotificationConsentViewModel
import com.phone.cleaner.junk.remover.storage.boost.widget.WidgetNavigation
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

    val calendarPermissionAttempted = rememberSaveable {
        mutableStateOf(false)
    }

    val legacyStorageLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions(),
    ) {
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

    // The dialog only reports the runtime grant; the switch also depends on the app-info
    // toggle, so the platform is re-read rather than the result being trusted on its own.
    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) {
        notificationViewModel.refreshPermission()
    }

    LaunchedEffect(Unit) {
        permissionManager.refresh()
    }

    /**
     * The one-time notification ask, on the first arrival at Home.
     *
     * Here rather than in onboarding because this is the screen every user reaches: someone
     * updating an existing install never sees onboarding again, and a build that skips it
     * never shows it at all. `LaunchedEffect(Unit)` is scoped to the dashboard rather than
     * to the Home tab, so switching tabs and coming back does not ask again, and the stored
     * "already asked" flag makes it once per install rather than once per launch.
     *
     * Below Android 13, and once the question has been answered either way, nothing is
     * raised and this costs one flag read.
     */
    LaunchedEffect(Unit) {
        if (notificationViewModel.startupPermissionStep() ==
            NotificationPermissionStep.SYSTEM_DIALOG
        ) {
            notificationViewModel.markPermissionAsked()
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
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
                // Notifications can also be turned back on from system settings; picking
                // that up here is what starts the scheduled work without a restart.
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
        // The first-week sequence introduces a feature the user has not found on their own,
        // so it needs to know which ones they have. Recorded here rather than per screen so
        // a feature added later is covered without anyone remembering to add a call.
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

    val shouldShowBottomBar = currentRoute in bottomBarRoutes
    val shouldShowPermissionNotice = shouldShowBottomBar &&
        permissionUiState.showNotice &&
        !AppPermissionRoutes.hasInScreenPermissionUi(currentRoute)

    CompositionLocalProvider(LocalAppPermissionManager provides permissionManager) {
        Column(
            modifier = Modifier
                .fillMaxSize()
        ) {
            Box(modifier = Modifier.weight(1f)) {
                DashboardNavGraph(
                    navController = navController,
                )
            }

            if (shouldShowPermissionNotice) {
                Spacer(Modifier.height(10.dp))
                PermissionNoticeCard(
                    permission = permissionUiState.activePermission,
                    pulseTrigger = permissionUiState.pulseTrigger,
                    onGoClick = {
                        when (permissionUiState.activePermission) {
                            AppPermission.AllFilesAccess -> {
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                                    permissionManager.openPermissionSettings(context)
                                } else {
                                    legacyStorageLauncher.launch(
                                        arrayOf(
                                            Manifest.permission.READ_EXTERNAL_STORAGE,
                                            Manifest.permission.WRITE_EXTERNAL_STORAGE,
                                        ),
                                    )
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

                            // Calendar is a runtime permission like contacts: the dialog
                            // first, and system settings only once the platform has stopped
                            // raising it.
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
                    },
                )
            }
            if (shouldShowBottomBar) {
                BottomAppBar(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .shadow(
                            elevation = 15.dp,
                            shape = RoundedCornerShape(10.dp),
                            clip = false,
                            spotColor = GrayGeneric,
                        ),
                    containerColor = MaterialTheme.colorScheme.surface
                ) {
                    BottomNavigationBar(
                        navController = navController,
                        onBeforeNavigate = { item ->
                            // A bottom tab always opens. Swallowing the tap made the tab look
                            // broken; instead the screen renders its empty state and the notice
                            // card below points at the permission that would fill it.
                            val permission = AppPermissionRoutes.permissionForRoute(item.route)
                            if (permission != null &&
                                !AppPermissionChecker.isGranted(context, permission)
                            ) {
                                permissionManager.requestAttention(permission)
                            }
                            true
                        },
                    )
                }
            }
        }
    }
}

