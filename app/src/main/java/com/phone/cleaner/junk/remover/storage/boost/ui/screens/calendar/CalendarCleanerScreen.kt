package com.phone.cleaner.junk.remover.storage.boost.ui.screens.calendar

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.data.local.calendar.CalendarPermissionHelper
import com.phone.cleaner.junk.remover.storage.boost.domain.models.CalendarJunkCategory
import com.phone.cleaner.junk.remover.storage.boost.permission.AppPermission
import com.phone.cleaner.junk.remover.storage.boost.permission.AppPermissionChecker
import com.phone.cleaner.junk.remover.storage.boost.permission.LocalAppPermissionManager
import com.phone.cleaner.junk.remover.storage.boost.ui.common.AppBar
import com.phone.cleaner.junk.remover.storage.boost.ui.common.SelectionActionBar
import com.phone.cleaner.junk.remover.storage.boost.ui.common.bounceClick
import com.phone.cleaner.junk.remover.storage.boost.ui.common.getActivity
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.NavRoute
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.acceptNavigationClick
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.navigateToSuccess
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.popBackStackOnClick
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.calendar.components.CalendarContent
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.calendar.components.CalendarEventPeekDialog
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.calendar.components.CalendarSelectAllPill
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.calendar.models.CalendarDeleteTarget
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.calendar.models.CalendarPage
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.calendar.models.titleRes
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.dialog.DeleteConfirmationDialog
import com.phone.cleaner.junk.remover.storage.boost.ui.vm.CalendarCleanerViewModel
import kotlinx.coroutines.launch
import org.koin.androidx.compose.koinViewModel
import java.text.NumberFormat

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
    var deleteTarget by remember { mutableStateOf<CalendarDeleteTarget?>(null) }
    var peekEventId by rememberSaveable { mutableStateOf<Long?>(null) }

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

    val openCategory = uiState.openCategory
    val page = when {
        !hasCalendarAccess -> CalendarPage.Access
        openCategory != null -> CalendarPage.Detail(openCategory)
        else -> CalendarPage.Hub
    }
    val detailCategory = (page as? CalendarPage.Detail)?.category
    val numberFormat = NumberFormat.getIntegerInstance()

    BackHandler(enabled = detailCategory != null) { viewModel.closeCategory() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .navigationBarsPadding(),
    ) {
        AppBar(
            text = when {
                detailCategory == null -> stringResource(R.string.tool_calendar_cleaner)
                uiState.selectedCount(detailCategory) > 0 -> stringResource(
                    R.string.calendar_selected_title,
                    numberFormat.format(uiState.selectedCount(detailCategory)),
                )
                else -> stringResource(detailCategory.titleRes)
            },
            navItem = {
                Icon(
                    painter = painterResource(R.drawable.ic_back),
                    contentDescription = stringResource(R.string.back),
                    tint = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.bounceClick {
                        if (detailCategory != null) viewModel.closeCategory() else navController.popBackStackOnClick()
                    },
                )
            },
            menuItems = {
                if (detailCategory != null) {
                    val visibleEvents = uiState.visibleEvents(detailCategory)
                    CalendarSelectAllPill(
                        allSelected = uiState.areAllSelected(visibleEvents),
                        onClick = { viewModel.toggleEvents(visibleEvents.map { it.id }) },
                    )
                }
            },
        )

        CalendarContent(
            page = page,
            uiState = uiState,
            modifier = Modifier.weight(1f),
            onAllowAccessClick = {
                if (navController.acceptNavigationClick()) {
                    if (activity != null &&
                        AppPermissionChecker.shouldRequestCalendarRuntime(
                            activity = activity,
                            hasAttemptedRequest = calendarPermissionAttempted,
                        )
                    ) {
                        calendarPermissionLauncher.launch(CalendarPermissionHelper.readWritePermissions)
                    } else {
                        permissionManager.openPermissionSettings(context, AppPermission.CalendarAccess)
                    }
                }
            },
            onCategoryClick = viewModel::openCategory,
            onSmartCleanClick = { deleteTarget = CalendarDeleteTarget.WholeCategory(CalendarJunkCategory.PAST) },
            onScanAgainClick = viewModel::loadEvents,
            onEventClick = viewModel::toggleEvent,
            onEventLongClick = { event -> peekEventId = event.id },
            onSectionToggle = viewModel::toggleEvents,
            onAccountSelect = viewModel::selectAccount,
        )

        SelectionActionBar(
            visible = page != CalendarPage.Access && uiState.selectedCount > 0,
            title = pluralStringResource(
                R.plurals.calendar_events_selected,
                uiState.selectedCount,
                numberFormat.format(uiState.selectedCount),
            ),
            subtitle = stringResource(R.string.calendar_delete_bar_hint),
            actionLabel = stringResource(R.string.delete),
            onAction = { deleteTarget = CalendarDeleteTarget.Selection },
        )
    }

    val peekEvent = peekEventId?.let { id ->
        detailCategory?.let { category -> uiState.junk.events(category).firstOrNull { it.id == id } }
    }
    if (peekEvent != null && detailCategory != null) {
        CalendarEventPeekDialog(
            event = peekEvent,
            category = detailCategory,
            isSelected = peekEvent.id in uiState.selectedIds,
            onDismiss = { peekEventId = null },
            onToggle = {
                viewModel.toggleEvent(peekEvent.id)
                peekEventId = null
            },
        )
    }

    DeleteConfirmationDialog(
        visible = deleteTarget != null,
        onDismiss = { deleteTarget = null },
        message = stringResource(R.string.delete_dialog_calendar_message),
        onConfirm = {
            val target = deleteTarget
            deleteTarget = null
            scope.launch {
                val deletedCount = when (target) {
                    is CalendarDeleteTarget.WholeCategory -> viewModel.deleteCategory(target.category)
                    CalendarDeleteTarget.Selection, null -> viewModel.deleteSelected()
                }
                navController.navigateToSuccess(
                    deletedCount = deletedCount,
                    freedBytes = 0L,
                    callerRoute = NavRoute.CalendarCleanerScreenRoute.route,
                )
            }
        },
    )
}
