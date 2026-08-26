package com.example.alldoccompose.ui.screens.duplicate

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
import com.example.alldoccompose.R
import com.example.alldoccompose.ui.common.AnimatedButton
import com.example.alldoccompose.ui.common.AppBar
import com.example.alldoccompose.ui.common.MediaEmptyHint
import com.example.alldoccompose.ui.common.SelectAllAction
import com.example.alldoccompose.ui.common.bounceClick
import com.example.alldoccompose.ui.graph.NavRoute
import com.example.alldoccompose.ui.graph.navigateToSuccess
import com.example.alldoccompose.ui.screens.dialog.DeleteConfirmationDialog
import com.example.alldoccompose.ui.screens.duplicate.components.DuplicateLoadingState
import com.example.alldoccompose.ui.screens.duplicate.components.DuplicateMessageState
import com.example.alldoccompose.ui.screens.duplicate.components.DuplicateVideoList
import com.example.alldoccompose.ui.vm.DuplicateVideoViewModel
import com.example.alldoccompose.util.formatStorageSize
import com.example.alldoccompose.util.states.DuplicateMediaUiState
import org.koin.androidx.compose.koinViewModel

@Composable
fun DuplicateVideoScreen(
    navController: NavHostController,
    vm: DuplicateVideoViewModel = koinViewModel(),
) {
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        vm.loadGroups(context, force = false)
    }

    val uiState by vm.uiState.collectAsStateWithLifecycle()
    val selectedPaths by vm.selectedPaths.collectAsStateWithLifecycle()
    val keepBestShots by vm.keepBestShots.collectAsStateWithLifecycle()

    val groups = (uiState as? DuplicateMediaUiState.Content)?.groups.orEmpty()
    val allFiles = groups.flatMap { it.files }
    val selectedCount = selectedPaths.size
    val totalSelectedBytes = allFiles
        .filter { it.path in selectedPaths }
        .sumOf { it.sizeInBytes }
    val allSelected = allFiles.isNotEmpty() && allFiles.all { it.path in selectedPaths }

    val title = if (selectedCount > 0) {
        stringResource(R.string.n_selected, selectedCount)
    } else {
        stringResource(R.string.dup_videos)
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
                        .bounceClick { navController.popBackStack() },
                )
            },
            menuItems = if (allFiles.isNotEmpty()) {
                {
                    SelectAllAction(
                        allSelected = allSelected,
                        onToggle = {
                            if (allSelected) vm.clearSelection() else vm.selectAll()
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
                    MediaEmptyHint(
                        modifier = Modifier.weight(1f),
                        message = stringResource(R.string.no_duplicate_videos),
                    )
                } else {
                    DuplicateVideoList(
                        modifier = Modifier.weight(1f),
                        groups = state.groups,
                        selectedPaths = selectedPaths,
                        keepBestShots = keepBestShots,
                        onKeepBestShotsChange = vm::setKeepBestShots,
                        onToggle = vm::toggleSelection,
                        onPlay = { path ->
                            navController.navigate(NavRoute.VideoPlayerScreenRoute.createRoute(path))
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
            vm.deleteSelected { result ->
                if (result.deletedCount > 0) {
                    navController.navigateToSuccess(
                        deletedCount = result.deletedCount,
                        freedBytes = result.freedBytes,
                        callerRoute = NavRoute.RemoveDuplicateScreenRoute.route,
                    )
                }
            }
        },
    )
}
