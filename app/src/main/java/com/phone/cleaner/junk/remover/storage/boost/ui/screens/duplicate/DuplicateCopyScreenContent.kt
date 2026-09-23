package com.phone.cleaner.junk.remover.storage.boost.ui.screens.duplicate

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.ui.common.AppBar
import com.phone.cleaner.junk.remover.storage.boost.ui.common.MediaCleanEmptyHint
import com.phone.cleaner.junk.remover.storage.boost.ui.common.SelectAllAction
import com.phone.cleaner.junk.remover.storage.boost.ui.common.SelectionDeleteBar
import com.phone.cleaner.junk.remover.storage.boost.ui.common.bounceClick
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.dialog.DeleteConfirmationDialog
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.duplicate.components.CopyCardSkeleton
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.duplicate.components.DuplicateCopyContent
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.duplicate.components.DuplicateListShimmer
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.duplicate.components.DuplicateMessageState
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.duplicate.models.DuplicateCopyKind
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.duplicate.models.DuplicateCopyScreenState

@Composable
internal fun DuplicateCopyScreenContent(
    state: DuplicateCopyScreenState,
    kind: DuplicateCopyKind,
    selectedPaths: Set<String>,
    keepBestShots: Boolean,
    @StringRes titleRes: Int,
    @StringRes emptyMessageRes: Int,
    onBack: () -> Unit,
    onKeepBestShotsChange: (Boolean) -> Unit,
    onToggle: (String) -> Unit,
    onSetSelection: (Collection<String>, Boolean) -> Unit,
    onSelectAll: () -> Unit,
    onClearSelection: () -> Unit,
    onDelete: () -> Unit,
) {
    val groups = (state as? DuplicateCopyScreenState.Content)?.groups.orEmpty()
    val allCopies = remember(groups) { groups.flatMap { it.copies } }
    val selectedCount = selectedPaths.size
    val selectedBytes = remember(allCopies, selectedPaths) {
        allCopies.filter { it.path in selectedPaths }.sumOf { it.sizeInBytes }
    }
    val allSelected = remember(allCopies, selectedPaths) {
        allCopies.isNotEmpty() && allCopies.all { it.path in selectedPaths }
    }
    var showDeleteDialog by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize()) {
        AppBar(
            text = if (selectedCount > 0) {
                stringResource(R.string.n_selected, selectedCount)
            } else {
                stringResource(titleRes)
            },
            navItem = {
                Icon(
                    painter = painterResource(R.drawable.ic_back),
                    contentDescription = stringResource(R.string.back),
                    tint = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.bounceClick(onClick = onBack),
                )
            },
            menuItems = if (allCopies.isNotEmpty()) {
                {
                    SelectAllAction(
                        allSelected = allSelected,
                        onToggle = { if (allSelected) onClearSelection() else onSelectAll() },
                    )
                }
            } else {
                null
            },
        )

        when (state) {
            DuplicateCopyScreenState.Loading -> DuplicateListShimmer(
                gradient = kind.heroGradient,
                cardSkeleton = { CopyCardSkeleton(it) },
                modifier = Modifier.weight(1f),
            )

            DuplicateCopyScreenState.PermissionRequired -> DuplicateMessageState(
                modifier = Modifier.weight(1f),
                message = stringResource(R.string.storage_permission_required),
            )

            is DuplicateCopyScreenState.Error -> DuplicateMessageState(
                modifier = Modifier.weight(1f),
                message = state.message,
            )

            is DuplicateCopyScreenState.Content -> if (groups.isEmpty()) {
                MediaCleanEmptyHint(
                    modifier = Modifier.weight(1f),
                    message = stringResource(emptyMessageRes),
                )
            } else {
                DuplicateCopyContent(
                    groups = groups,
                    kind = kind,
                    selectedPaths = selectedPaths,
                    selectedBytes = selectedBytes,
                    keepBestShots = keepBestShots,
                    onKeepBestShotsChange = onKeepBestShotsChange,
                    onToggle = onToggle,
                    onSetSelection = onSetSelection,
                    modifier = Modifier.weight(1f),
                )
            }
        }

        SelectionDeleteBar(
            visible = selectedCount > 0,
            count = selectedCount,
            freedBytes = selectedBytes,
            onDelete = { showDeleteDialog = true },
        )
    }

    DeleteConfirmationDialog(
        visible = showDeleteDialog,
        onDismiss = { showDeleteDialog = false },
        onConfirm = {
            showDeleteDialog = false
            onDelete()
        },
    )
}
