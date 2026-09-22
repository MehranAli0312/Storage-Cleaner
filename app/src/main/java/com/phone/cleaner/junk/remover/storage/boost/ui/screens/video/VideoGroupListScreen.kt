package com.phone.cleaner.junk.remover.storage.boost.ui.screens.video

import androidx.annotation.StringRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.ui.common.AnimatedButton
import com.phone.cleaner.junk.remover.storage.boost.ui.common.AppBar
import com.phone.cleaner.junk.remover.storage.boost.ui.common.MediaCleanEmptyHint
import com.phone.cleaner.junk.remover.storage.boost.ui.common.SelectAllAction
import com.phone.cleaner.junk.remover.storage.boost.ui.common.bounceClick
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.NavRoute
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.navigateOnClick
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.navigateToSuccess
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.popBackStackOnClick
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.rememberCallerRoute
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.dialog.DeleteConfirmationDialog
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.duplicate.components.DuplicateLoadingState
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.duplicate.components.DuplicateMessageState
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.duplicate.components.DuplicateVideoList
import com.phone.cleaner.junk.remover.storage.boost.ui.vm.PhotoGroupViewModel
import com.phone.cleaner.junk.remover.storage.boost.util.formatStorageSize
import com.phone.cleaner.junk.remover.storage.boost.util.states.DuplicateMediaUiState

@Composable
fun VideoGroupListScreen(
    navController: NavHostController,
    viewModel: PhotoGroupViewModel,
    @StringRes defaultTitleRes: Int,
    @StringRes emptyMessageRes: Int,
) {
    val context = LocalContext.current
    val returnRoute = rememberCallerRoute(navController)

    LaunchedEffect(Unit) {
        viewModel.loadGroups(context, force = false)
    }

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val selectedPaths by viewModel.selectedPaths.collectAsStateWithLifecycle()
    val keepBestShots by viewModel.keepBestShots.collectAsStateWithLifecycle()

    val allFiles = remember(uiState) {
        (uiState as? DuplicateMediaUiState.Content)?.groups.orEmpty().flatMap { it.files }
    }
    val selectedCount = selectedPaths.size
    val totalSelectedBytes = remember(allFiles, selectedPaths) {
        allFiles
            .filter { it.path in selectedPaths }
            .sumOf { it.sizeInBytes }
    }
    val allSelected = remember(allFiles, selectedPaths) {
        allFiles.isNotEmpty() && allFiles.all { it.path in selectedPaths }
    }

    val title = if (selectedCount > 0) {
        stringResource(R.string.n_selected, selectedCount)
    } else {
        stringResource(defaultTitleRes)
    }
    var showDeleteDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
    ) {
        AppBar(
            text = title,
            navItem = {
                Icon(
                    painter = painterResource(R.drawable.ic_back),
                    contentDescription = stringResource(R.string.back),
                    tint = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier
                        .bounceClick { navController.popBackStackOnClick() },
                )
            },
            menuItems = if (allFiles.isNotEmpty()) {
                {
                    SelectAllAction(
                        allSelected = allSelected,
                        onToggle = {
                            if (allSelected) viewModel.clearSelection() else viewModel.selectAll()
                        },
                    )
                }
            } else {
                null
            },
        )

        when (val state = uiState) {
            is DuplicateMediaUiState.Idle,
            is DuplicateMediaUiState.Loading -> DuplicateLoadingState(modifier = Modifier.weight(1f))

            is DuplicateMediaUiState.PermissionRequired -> DuplicateMessageState(
                modifier = Modifier.weight(1f),
                message = stringResource(R.string.storage_permission_required),
            )

            is DuplicateMediaUiState.Error -> DuplicateMessageState(
                modifier = Modifier.weight(1f),
                message = state.message,
            )

            is DuplicateMediaUiState.Content -> {
                if (state.isEmpty) {
                    MediaCleanEmptyHint(
                        modifier = Modifier.weight(1f),
                        message = stringResource(emptyMessageRes),
                    )
                } else {
                    DuplicateVideoList(
                        modifier = Modifier.weight(1f),
                        groups = state.groups,
                        selectedPaths = selectedPaths,
                        keepBestShots = keepBestShots,
                        onKeepBestShotsChange = viewModel::setKeepBestShots,
                        onToggle = viewModel::toggleSelection,
                        onPlay = { path ->
                            navController.navigateOnClick(
                                NavRoute.VideoPlayerScreenRoute.createRoute(path),
                            )
                        },
                    )
                }
            }
        }

        AnimatedVisibility(
            visible = selectedCount > 0,
            enter = slideInVertically(initialOffsetY = { it }),
            exit = slideOutVertically(targetOffsetY = { it }),
        ) {
            AnimatedButton(
                onClick = { showDeleteDialog = true },
            ) {
                Text(
                    text = stringResource(
                        R.string.delete_button,
                        totalSelectedBytes.formatStorageSize(),
                    ),
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = Color.White,
                        fontWeight = FontWeight.SemiBold,
                    ),
                )
            }
        }
        Spacer(modifier = Modifier.height(20.dp))
    }

    DeleteConfirmationDialog(
        visible = showDeleteDialog,
        onDismiss = { showDeleteDialog = false },
        onConfirm = {
            showDeleteDialog = false
            viewModel.deleteSelected { result ->
                if (result.deletedCount > 0) {
                    navController.navigateToSuccess(
                        deletedCount = result.deletedCount,
                        freedBytes = result.freedBytes,
                        callerRoute = returnRoute,
                    )
                }
            }
        },
    )
}
