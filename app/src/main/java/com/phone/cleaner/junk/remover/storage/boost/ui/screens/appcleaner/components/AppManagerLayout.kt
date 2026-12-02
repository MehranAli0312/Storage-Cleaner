package com.phone.cleaner.junk.remover.storage.boost.ui.screens.appcleaner.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshots.SnapshotStateSet
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.domain.models.AppInfo
import com.phone.cleaner.junk.remover.storage.boost.ui.common.AppBar
import com.phone.cleaner.junk.remover.storage.boost.ui.common.MediaEmptyHint
import com.phone.cleaner.junk.remover.storage.boost.ui.common.applist.AppListShimmer
import com.phone.cleaner.junk.remover.storage.boost.ui.common.SelectAllAction
import com.phone.cleaner.junk.remover.storage.boost.ui.common.SelectionActionBar
import com.phone.cleaner.junk.remover.storage.boost.ui.common.bounceClick
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.appcleaner.data.appItems
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.states.AppsUiState
import java.text.NumberFormat

@Composable
internal fun AppManagerLayout(
    uiState: AppsUiState,
    selectedPackages: SnapshotStateSet<String>,
    onBack: () -> Unit,
    onUninstall: (List<AppInfo>) -> Unit,
) {
    val visibleApps = remember(uiState) { uiState.appItems() }

    LaunchedEffect(visibleApps) {
        selectedPackages.retainAll(visibleApps.map { it.packageName }.toHashSet())
    }

    val selectedApps = visibleApps.filter { it.packageName in selectedPackages }
    val isSelectionMode = selectedApps.isNotEmpty()
    val allSelected = visibleApps.isNotEmpty() && selectedApps.size == visibleApps.size

    Column(modifier = Modifier.fillMaxSize()) {
        AppBar(
            text = if (isSelectionMode) {
                stringResource(R.string.n_selected, selectedApps.size)
            } else {
                stringResource(R.string.app_cleaner)
            },
            navItem = {
                Icon(
                    painter = painterResource(if (isSelectionMode) R.drawable.ic_close else R.drawable.ic_back),
                    contentDescription = stringResource(if (isSelectionMode) R.string.clear_selection else R.string.back),
                    tint = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.bounceClick {
                        if (isSelectionMode) selectedPackages.clear() else onBack()
                    },
                )
            },
            menuItems = if (isSelectionMode) {
                {
                    SelectAllAction(
                        allSelected = allSelected,
                        onToggle = {
                            val packages = visibleApps.map { it.packageName }
                            if (allSelected) selectedPackages.removeAll(packages.toSet()) else selectedPackages.addAll(packages)
                        },
                    )
                }
            } else {
                null
            },
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
        ) {
            when (uiState) {
                is AppsUiState.Loading -> AppListShimmer(modifier = Modifier.fillMaxSize())

                is AppsUiState.Error -> MediaEmptyHint(
                    modifier = Modifier.fillMaxSize(),
                    message = uiState.message,
                )

                is AppsUiState.Content -> AppManagerContent(
                    visibleApps = visibleApps,
                    selectedPackages = selectedPackages,
                    onToggle = { app ->
                        if (!selectedPackages.remove(app.packageName)) selectedPackages.add(app.packageName)
                    },
                    modifier = Modifier.fillMaxSize(),
                )
            }

            SelectionActionBar(
                visible = isSelectionMode,
                title = pluralStringResource(
                    R.plurals.am_apps_selected,
                    selectedApps.size,
                    NumberFormat.getIntegerInstance().format(selectedApps.size),
                ),
                actionLabel = stringResource(R.string.uninstall_button),
                actionIcon = R.drawable.ic_app_action_uninstall,
                onAction = { onUninstall(selectedApps) },
                modifier = Modifier.align(Alignment.BottomCenter),
            )
        }
    }
}
