package com.phone.cleaner.junk.remover.storage.boost.ui.screens.calendar

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.data.local.calendar.CalendarPermissionHelper
import com.phone.cleaner.junk.remover.storage.boost.ui.common.AppBar
import com.phone.cleaner.junk.remover.storage.boost.ui.common.bounceClick
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.NavRoute
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.calendar.components.CalendarCategoryCards
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.calendar.components.CalendarCleanerEmptyHint
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.calendar.components.CalendarCleanerShimmer
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.calendar.components.CalendarPermissionRequiredHint
import com.phone.cleaner.junk.remover.storage.boost.ui.vm.CalendarCleanerViewModel
import org.koin.androidx.compose.koinViewModel

/**
 * The Calendar Cleaner hub: one card per kind of clutter the scan found, each opening its own
 * list. Nothing is deleted from here — the counts are the whole point of the screen.
 *
 * Calendar access is a runtime permission the tool card does not gate on, so the screen asks
 * for it itself and only scans once it has been granted.
 */
@Composable
fun CalendarCleanerScreen(
    navController: NavHostController,
    viewModel: CalendarCleanerViewModel = koinViewModel(),
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    var hasCalendarAccess by rememberSaveable {
        mutableStateOf(CalendarPermissionHelper.hasReadWriteCalendar(context))
    }

    val calendarPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions(),
    ) {
        hasCalendarAccess = CalendarPermissionHelper.hasReadWriteCalendar(context)
    }

    // Access can be granted from system settings, so it is re-checked on every return.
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
                    modifier = Modifier.bounceClick { navController.popBackStack() },
                )
            },
            menuItems = {},
        )

        if (hasCalendarAccess && !uiState.isLoading && !uiState.isEmpty) {
            Text(
                text = stringResource(R.string.n_items, uiState.totalCount),
                style = MaterialTheme.typography.labelLarge.copy(
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                ),
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp),
            )
        }

        when {
            !hasCalendarAccess -> CalendarPermissionRequiredHint(
                onAllowClick = {
                    calendarPermissionLauncher.launch(
                        CalendarPermissionHelper.readWritePermissions,
                    )
                },
                modifier = Modifier.weight(1f),
            )

            uiState.isLoading -> CalendarCleanerShimmer(modifier = Modifier.weight(1f))

            uiState.isEmpty -> CalendarCleanerEmptyHint(
                messageRes = R.string.calendar_cleaner_empty,
                modifier = Modifier.weight(1f),
            )

            else -> CalendarCategoryCards(
                junk = uiState.junk,
                onCategoryClick = { category ->
                    viewModel.openCategory(category)
                    navController.navigate(
                        NavRoute.CalendarCleanerCategoryScreenRoute.createRoute(category),
                    )
                },
                modifier = Modifier.weight(1f),
            )
        }
    }
}
