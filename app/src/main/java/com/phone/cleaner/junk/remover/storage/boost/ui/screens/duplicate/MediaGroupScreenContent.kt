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
import com.phone.cleaner.junk.remover.storage.boost.domain.models.MediaFile
import com.phone.cleaner.junk.remover.storage.boost.ui.common.AppBar
import com.phone.cleaner.junk.remover.storage.boost.ui.common.MediaCleanEmptyHint
import com.phone.cleaner.junk.remover.storage.boost.ui.common.SelectAllAction
import com.phone.cleaner.junk.remover.storage.boost.ui.common.SelectionDeleteBar
import com.phone.cleaner.junk.remover.storage.boost.ui.common.bounceClick
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.dialog.DeleteConfirmationDialog
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.duplicate.components.DuplicateMessageState
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.duplicate.components.MediaGroupContent
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.duplicate.components.DuplicateListShimmer
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.duplicate.components.MediaCardSkeleton
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.duplicate.components.heroGradient
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.duplicate.models.MediaGroupKind
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.duplicate.models.toMediaGroupItems
import com.phone.cleaner.junk.remover.storage.boost.util.states.DuplicateMediaUiState

@Composable
internal fun MediaGroupScreenContent(
    uiState: DuplicateMediaUiState,
    kind: MediaGroupKind,
    selectedPaths: Set<String>,
    keepBestShots: Boolean,
    @StringRes defaultTitleRes: Int,
    @StringRes emptyMessageRes: Int,
    onBack: () -> Unit,
    onOpen: (MediaFile) -> Unit,
    onKeepBestShotsChange: (Boolean) -> Unit,
    onToggle: (String) -> Unit,
    onSetSelection: (Collection<String>, Boolean) -> Unit,
    onSelectAll: () -> Unit,
    onClearSelection: () -> Unit,
    onDelete: () -> Unit,
) {
    val groups = remember(uiState) {
        (uiState as? DuplicateMediaUiState.Content)?.groups.orEmpty().toMediaGroupItems()
    }
    val allFiles = remember(groups) { groups.flatMap { it.files } }
    val selectedCount = selectedPaths.size
    val selectedBytes = remember(allFiles, selectedPaths) {
        allFiles.filter { it.path in selectedPaths }.sumOf { it.sizeInBytes }
    }
    val allSelected = remember(allFiles, selectedPaths) {
        allFiles.isNotEmpty() && allFiles.all { it.path in selectedPaths }
    }
    var showDeleteDialog by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize()) {
        AppBar(
            text = if (selectedCount > 0) {
                stringResource(R.string.n_selected, selectedCount)
            } else {
                stringResource(defaultTitleRes)
            },
            navItem = {
                Icon(
                    painter = painterResource(R.drawable.ic_back),
                    contentDescription = stringResource(R.string.back),
                    tint = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.bounceClick(onClick = onBack),
                )
            },
            menuItems = if (allFiles.isNotEmpty()) {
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

        when (uiState) {
            is DuplicateMediaUiState.Idle,
            is DuplicateMediaUiState.Loading,
            -> DuplicateListShimmer(
                gradient = kind.heroGradient(),
                cardSkeleton = { MediaCardSkeleton(it) },
                modifier = Modifier.weight(1f),
            )

            is DuplicateMediaUiState.PermissionRequired -> DuplicateMessageState(
                modifier = Modifier.weight(1f),
                message = stringResource(R.string.storage_permission_required),
            )

            is DuplicateMediaUiState.Error -> DuplicateMessageState(
                modifier = Modifier.weight(1f),
                message = uiState.message,
            )

            is DuplicateMediaUiState.Content -> if (groups.isEmpty()) {
                MediaCleanEmptyHint(
                    modifier = Modifier.weight(1f),
                    message = stringResource(emptyMessageRes),
                )
            } else {
                MediaGroupContent(
                    items = groups,
                    kind = kind,
                    selectedPaths = selectedPaths,
                    selectedBytes = selectedBytes,
                    keepBestShots = keepBestShots,
                    onKeepBestShotsChange = onKeepBestShotsChange,
                    onToggle = onToggle,
                    onSetSelection = onSetSelection,
                    onOpen = onOpen,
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
