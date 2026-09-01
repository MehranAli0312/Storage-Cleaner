package com.phone.cleaner.junk.remover.storage.boost.ui.screens.calendar

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner
import androidx.navigation.NavHostController
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.domain.models.CalendarJunkCategory
import com.phone.cleaner.junk.remover.storage.boost.ui.common.AppBar
import com.phone.cleaner.junk.remover.storage.boost.ui.common.AppButton
import com.phone.cleaner.junk.remover.storage.boost.ui.common.SelectAllAction
import com.phone.cleaner.junk.remover.storage.boost.ui.common.bounceClick
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.NavRoute
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.navigateToSuccess
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.calendar.components.CalendarCleanerEmptyHint
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.calendar.components.CalendarCleanerShimmer
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.calendar.components.CalendarEventList
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.calendar.components.titleRes
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.dialog.DeleteConfirmationDialog
import com.phone.cleaner.junk.remover.storage.boost.ui.vm.CalendarCleanerViewModel
import kotlinx.coroutines.launch
import org.koin.androidx.compose.koinViewModel

/**
 * One category's events, with the ticks and the delete action.
 *
 * The view model is taken from the hub's back stack entry so the list renders the scan the hub
 * already ran; [CalendarCleanerViewModel.loadEventsIfNeeded] only covers the case where that
 * entry is gone and there is no scan to share.
 */
@Composable
fun CalendarCategoryScreen(
    navController: NavHostController,
    category: CalendarJunkCategory,
) {
    val parentEntry = remember(navController.currentBackStackEntry) {
        runCatching {
            navController.getBackStackEntry(NavRoute.CalendarCleanerScreenRoute.route)
        }.getOrNull()
    }
    val storeOwner: ViewModelStoreOwner =
        parentEntry ?: checkNotNull(LocalViewModelStoreOwner.current)
    val viewModel: CalendarCleanerViewModel = koinViewModel(viewModelStoreOwner = storeOwner)

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()
    var showConfirmDialog by remember { mutableStateOf(false) }

    LaunchedEffect(category) {
        viewModel.openCategory(category)
        viewModel.loadEventsIfNeeded()
    }

    val events = uiState.openCategoryEvents

    Column(
        modifier = Modifier
            .fillMaxSize()
            .navigationBarsPadding(),
    ) {
        AppBar(
            text = stringResource(category.titleRes),
            navItem = {
                Icon(
                    painter = painterResource(R.drawable.ic_back),
                    contentDescription = stringResource(R.string.back),
                    tint = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.bounceClick { navController.popBackStack() },
                )
            },
            menuItems = if (events.isNotEmpty()) {
                {
                    SelectAllAction(
                        allSelected = uiState.isOpenCategoryFullySelected,
                        onToggle = viewModel::toggleSelectAllInOpenCategory,
                    )
                }
            } else {
                null
            },
        )

        when {
            uiState.isLoading -> CalendarCleanerShimmer(modifier = Modifier.weight(1f))

            events.isEmpty() -> CalendarCleanerEmptyHint(
                messageRes = R.string.calendar_cleaner_empty,
                modifier = Modifier.weight(1f),
            )

            else -> CalendarEventList(
                events = events,
                selectedIds = uiState.selectedIds,
                onEventSelectedChange = viewModel::toggleEvent,
                modifier = Modifier.weight(1f),
            )
        }

        // The design only draws the delete action once something is ticked.
        AnimatedVisibility(
            visible = uiState.selectedCount > 0,
            enter = slideInVertically(initialOffsetY = { it }),
            exit = slideOutVertically(targetOffsetY = { it }),
        ) {
            AppButton(
                text = stringResource(R.string.delete),
                onClick = { showConfirmDialog = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 10.dp, bottom = 24.dp, start = 23.dp, end = 23.dp),
            )
        }
    }

    DeleteConfirmationDialog(
        visible = showConfirmDialog,
        onDismiss = { showConfirmDialog = false },
        message = stringResource(R.string.delete_dialog_calendar_message),
        onConfirm = {
            showConfirmDialog = false
            scope.launch {
                // Events free no storage, so success reports what was removed, not bytes.
                val deletedCount = viewModel.deleteSelected()
                navController.navigateToSuccess(
                    deletedCount = deletedCount,
                    freedBytes = 0L,
                    // Back to the hub, which rescans and shows the counts that are left.
                    callerRoute = NavRoute.CalendarCleanerScreenRoute.route,
                )
            }
        },
    )
}
