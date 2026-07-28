package com.example.alldoccompose.ui.screens.video

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.alldoccompose.R
import com.example.alldoccompose.domain.models.MediaFile
import com.example.alldoccompose.ui.common.AnimatedButton
import com.example.alldoccompose.ui.common.AppBar
import com.example.alldoccompose.ui.common.SelectAllAction
import com.example.alldoccompose.ui.common.bounceClick
import com.example.alldoccompose.ui.graph.NavRoute
import com.example.alldoccompose.ui.graph.navigateToDeletionSuccess
import com.example.alldoccompose.ui.screens.dialog.DeleteConfirmationDialog
import com.example.alldoccompose.ui.theme.AppTheme
import com.example.alldoccompose.ui.vm.AllVideosViewModel
import com.example.alldoccompose.util.formatStorageSize
import com.example.alldoccompose.util.states.DuplicateMediaUiState
import org.koin.androidx.compose.koinViewModel
import java.io.File

@Composable
fun AllVideosScreen(
    navController: NavHostController,
    vm: AllVideosViewModel = koinViewModel(),
) {
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        vm.loadGroups(context, force = false)
    }

    val uiState by vm.uiState.collectAsStateWithLifecycle()
    val selectedPaths by vm.selectedPaths.collectAsStateWithLifecycle()

    val videos = (uiState as? DuplicateMediaUiState.Content)
        ?.groups
        ?.flatMap { it.files }
        .orEmpty()
    val selectedCount = selectedPaths.size
    val totalSelectedBytes = videos
        .filter { it.path in selectedPaths }
        .sumOf { it.sizeInBytes }
    val allSelected = videos.isNotEmpty() && videos.all { it.path in selectedPaths }

    val title = if (selectedCount > 0) {
        stringResource(R.string.n_selected, selectedCount)
    } else {
        stringResource(R.string.all_videos)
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
            menuItems = if (videos.isNotEmpty()) {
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
            is DuplicateMediaUiState.Loading -> LoadingState(Modifier.weight(1f))

            is DuplicateMediaUiState.PermissionRequired -> MessageState(
                modifier = Modifier.weight(1f),
                message = stringResource(R.string.storage_permission_required),
            )

            is DuplicateMediaUiState.Error -> MessageState(
                modifier = Modifier.weight(1f),
                message = state.message,
            )

            is DuplicateMediaUiState.Content -> {
                if (videos.isEmpty()) {
                    MessageState(
                        modifier = Modifier.weight(1f),
                        message = stringResource(R.string.no_videos_found),
                    )
                } else {
                    AllVideosList(
                        modifier = Modifier.weight(1f),
                        videos = videos,
                        selectedPaths = selectedPaths,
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
            vm.deleteSelected { result ->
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
private fun AllVideosList(
    modifier: Modifier = Modifier,
    videos: List<MediaFile>,
    selectedPaths: Set<String>,
    onToggle: (String) -> Unit,
    onPlay: (String) -> Unit,
) {
    val totalSize = videos.sumOf { it.sizeInBytes }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
    ) {
        item(key = "header") {
            Text(
                text = stringResource(
                    R.string.n_videos_total,
                    videos.size,
                    totalSize.formatStorageSize(),
                ),
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                ),
                modifier = Modifier.padding(bottom = 10.dp),
            )
        }

        val rows = videos.chunked(3)
        items(rows.size, key = { "row_$it" }) { rowIndex ->
            AllVideosRow(
                files = rows[rowIndex],
                selectedPaths = selectedPaths,
                onToggle = onToggle,
                onPlay = onPlay,
            )
            Spacer(Modifier.size(12.dp))
        }
    }
}

@Composable
private fun AllVideosRow(
    files: List<MediaFile>,
    selectedPaths: Set<String>,
    onToggle: (String) -> Unit,
    onPlay: (String) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        files.forEach { file ->
            AllVideoThumbnail(
                modifier = Modifier.weight(1f),
                file = file,
                isSelected = file.path in selectedPaths,
                onToggle = { onToggle(file.path) },
                onPlay = { onPlay(file.path) },
            )
        }
        repeat(3 - files.size) {
            Spacer(Modifier.weight(1f))
        }
    }
}

@Composable
private fun AllVideoThumbnail(
    modifier: Modifier = Modifier,
    file: MediaFile,
    isSelected: Boolean,
    onToggle: () -> Unit,
    onPlay: () -> Unit,
) {
    Column(modifier = modifier.bounceClick(onClick = onToggle)) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .clip(RoundedCornerShape(10.dp))
                .background(AppTheme.extendedColors.mediaPlaceholder),
        ) {
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data(File(file.path))
                    .crossfade(true)
                    .build(),
                contentDescription = file.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
            Image(
                painter = painterResource(R.drawable.ic_video_play),
                contentDescription = null,
                modifier = Modifier
                    .align(Alignment.Center)
                    .bounceClick { onPlay() },
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = file.sizeInBytes.formatStorageSize(),
                style = MaterialTheme.typography.labelSmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            Checkbox(
                checked = isSelected,
                onCheckedChange = { onToggle() },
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
}

@Composable
private fun LoadingState(modifier: Modifier = Modifier) {
    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.size(12.dp))
            Text(
                text = stringResource(R.string.scanning),
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                ),
            )
        }
    }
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
