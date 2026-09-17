package com.phone.cleaner.junk.remover.storage.boost.ui.screens.calendar

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.data.local.calendar.CalendarPermissionHelper
import com.phone.cleaner.junk.remover.storage.boost.permission.AppPermission
import com.phone.cleaner.junk.remover.storage.boost.permission.AppPermissionChecker
import com.phone.cleaner.junk.remover.storage.boost.permission.LocalAppPermissionManager
import com.phone.cleaner.junk.remover.storage.boost.ui.common.AnimatedButton
import com.phone.cleaner.junk.remover.storage.boost.ui.common.AppBar
import com.phone.cleaner.junk.remover.storage.boost.ui.common.bounceClick
import com.phone.cleaner.junk.remover.storage.boost.ui.common.getActivity
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.NavRoute
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.acceptNavigationClick
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.navigateToSuccess
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.popBackStackOnClick
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.calendar.components.CalendarCategoryCards
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.calendar.components.CalendarCleanerShimmer
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.calendar.components.CalendarPermissionRequiredHint
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.dialog.DeleteConfirmationDialog
import com.phone.cleaner.junk.remover.storage.boost.ui.vm.CalendarCleanerViewModel
import kotlinx.coroutines.launch
import org.koin.androidx.compose.koinViewModel

@Composable
fun CalendarCleanerScreen(
    navController: NavHostController,
    viewModel: CalendarCleanerViewModel = koinViewModel(),
) {
    val context = LocalContext.current
    val activity = getActivity()
    val permissionManager = LocalAppPermissionManager.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()
    var showConfirmDialog by remember { mutableStateOf(false) }

    var hasCalendarAccess by rememberSaveable {
        mutableStateOf(CalendarPermissionHelper.hasReadWriteCalendar(context))
    }

    var calendarPermissionAttempted by rememberSaveable { mutableStateOf(false) }

    val calendarPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions(),
    ) {
        calendarPermissionAttempted = true
        hasCalendarAccess = CalendarPermissionHelper.hasReadWriteCalendar(context)
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                hasCalendarAccess = CalendarPermissionHelper.hasReadWriteCalendar(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(Unit) {
        if (!CalendarPermissionHelper.hasReadWriteCalendar(context)) {
            calendarPermissionLauncher.launch(CalendarPermissionHelper.readWritePermissions)
        }
    }

    LaunchedEffect(hasCalendarAccess) {
        if (hasCalendarAccess) viewModel.loadEvents()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .navigationBarsPadding(),
    ) {
        AppBar(
            text = stringResource(R.string.tool_calendar_cleaner),
            navItem = {
                Icon(
                    painter = painterResource(R.drawable.ic_back),
                    contentDescription = stringResource(R.string.back),
                    tint = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.bounceClick { navController.popBackStackOnClick() },
                )
            },
            menuItems = {},
        )

        when {
            !hasCalendarAccess -> CalendarPermissionRequiredHint(
                onAllowClick = {
                    if (navController.acceptNavigationClick()) {
                        if (activity != null &&
                            AppPermissionChecker.shouldRequestCalendarRuntime(
                                activity = activity,
                                hasAttemptedRequest = calendarPermissionAttempted,
                            )
                        ) {
                            calendarPermissionLauncher.launch(
                                CalendarPermissionHelper.readWritePermissions,
                            )
                        } else {
                            permissionManager.openPermissionSettings(
                                context,
                                AppPermission.CalendarAccess,
                            )
                        }
                    }
                },
                modifier = Modifier.weight(1f),
            )

            uiState.isLoading -> CalendarCleanerShimmer(modifier = Modifier.weight(1f))

            else -> {
                CalendarCategoryCards(
                    uiState = uiState,
                    onExpandClick = viewModel::toggleCategoryExpand,
                    onSelectAllClick = viewModel::toggleCategorySelectAll,
                    onEventSelectedChange = viewModel::toggleEvent,
                    modifier = Modifier.weight(1f),
                )

                AnimatedButton(
                    enabled = uiState.selectedCount > 0,
                    onClick = { showConfirmDialog = true },
                ) {
                    Text(
                        text = stringResource(R.string.delete),
                        style = MaterialTheme.typography.titleMedium.copy(
                            color = Color.White,
                            fontWeight = FontWeight.SemiBold,
                        ),
                    )
                }
                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }

    DeleteConfirmationDialog(
        visible = showConfirmDialog,
        onDismiss = { showConfirmDialog = false },
        message = stringResource(R.string.delete_dialog_calendar_message),
        onConfirm = {
            showConfirmDialog = false
            scope.launch {
                val deletedCount = viewModel.deleteSelected()
                navController.navigateToSuccess(
                    deletedCount = deletedCount,
                    freedBytes = 0L,
                    callerRoute = NavRoute.CalendarCleanerScreenRoute.route,
                )
            }
        },
    )
}
