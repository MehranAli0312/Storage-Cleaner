package com.example.alldoccompose.ui.screens.duplicate

import com.example.alldoccompose.ui.theme.AppTheme

import androidx.annotation.StringRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.example.alldoccompose.R
import com.example.alldoccompose.ui.common.AnimatedButton
import com.example.alldoccompose.ui.common.AppBar
import com.example.alldoccompose.ui.common.MediaGrid
import com.example.alldoccompose.ui.common.MediaGridShimmer
import com.example.alldoccompose.ui.common.bounceClick
import com.example.alldoccompose.ui.graph.NavRoute
import com.example.alldoccompose.ui.graph.navigateToDeletionSuccess
import com.example.alldoccompose.ui.screens.dialog.DeleteConfirmationDialog
import com.example.alldoccompose.ui.vm.PhotoGroupViewModel
import com.example.alldoccompose.util.formatStorageSize
import com.example.alldoccompose.util.states.DuplicateMediaUiState

@Composable
fun PhotoFlatListScreen(
    navController: NavHostController,
    viewModel: PhotoGroupViewModel,
    @StringRes defaultTitleRes: Int,
    @StringRes emptyMessageRes: Int,
    isVideo: Boolean = false,
    onPlay: (String) -> Unit = {},
) {
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        viewModel.loadGroups(context, force = false)
    }

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val selectedPaths by viewModel.selectedPaths.collectAsStateWithLifecycle()

    val allFiles = (uiState as? DuplicateMediaUiState.Content)?.groups?.flatMap { it.files }.orEmpty()
    val selectedCount = selectedPaths.size
    val totalSelectedBytes = allFiles
        .filter { it.path in selectedPaths }
        .sumOf { it.sizeInBytes }
    val allSelected = allFiles.isNotEmpty() && allFiles.all { it.path in selectedPaths }

    val title = if (selectedCount > 0) {
        stringResource(R.string.n_selected, selectedCount)
    } else {
        stringResource(defaultTitleRes)
    }
    var showDeleteDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .navigationBarsPadding(),
    ) {
        AppBar(
            text = title,
            navItem = {
                Icon(
                    painter = painterResource(R.drawable.ic_back),
                    contentDescription = stringResource(R.string.back),
                    tint = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.bounceClick { navController.popBackStack() },
                )
            },
            menuItems = if (allFiles.isNotEmpty()) {
                {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.clickable {
                            if (allSelected) viewModel.clearSelection() else viewModel.selectAll()
                        },
                    ) {
                        Text(
                            text = stringResource(R.string.select_all),
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.primary,
                            ),
                            modifier = Modifier.padding(end = 5.dp),
                        )
                        Checkbox(
                            checked = allSelected,
                            onCheckedChange = {
                                if (allSelected) viewModel.clearSelection() else viewModel.selectAll()
                            },
                            checkmarkStroke = Stroke(5f),
                            outlineStroke = Stroke(5f),
                            modifier = Modifier.size(20.dp),
                            colors = CheckboxDefaults.colors(
                                checkmarkColor = Color.White,
                                checkedColor = MaterialTheme.colorScheme.primary,
                                uncheckedColor = AppTheme.extendedColors.checkboxUnchecked,
                            ),
                        )
                    }
                }
            } else {
                null
            },
        )

        when (uiState) {
            is DuplicateMediaUiState.Idle,
            is DuplicateMediaUiState.Loading -> MediaGridShimmer(Modifier.weight(1f))

            is DuplicateMediaUiState.PermissionRequired -> MessageState(
                modifier = Modifier.weight(1f),
                message = stringResource(R.string.storage_permission_required),
            )

            is DuplicateMediaUiState.Error -> MessageState(
                modifier = Modifier.weight(1f),
                message = (uiState as DuplicateMediaUiState.Error).message,
            )

            is DuplicateMediaUiState.Content -> {
                val content = uiState as DuplicateMediaUiState.Content
                if (content.isEmpty) {
                    MessageState(
                        modifier = Modifier.weight(1f),
                        message = stringResource(emptyMessageRes),
                    )
                } else {
                    MediaGrid(
                        modifier = Modifier.weight(1f),
                        items = allFiles,
                        isVideo = isVideo,
                        selectedPaths = selectedPaths,
                        onToggle = viewModel::toggleSelection,
                        onPlay = onPlay,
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
                cornerRadius = 12.dp,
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
    }

    DeleteConfirmationDialog(
        visible = showDeleteDialog,
        onDismiss = { showDeleteDialog = false },
        onConfirm = {
            showDeleteDialog = false
            viewModel.deleteSelected { result ->
                if (result.deletedCount > 0) {
                    navController.navigateToDeletionSuccess(
                    deletedCount = result.deletedCount,
                    freedBytes = result.freedBytes,
                    callerRoute = NavRoute.RemoveDuplicateScreenRoute.route,
                )
                }
            }
        },
    )
}

@Composable
private fun MessageState(
    modifier: Modifier = Modifier,
    message: String,
) {
    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium.copy(
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                fontSize = 14.sp,
            ),
        )
    }
}
