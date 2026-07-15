package com.example.alldoccompose.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateSet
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
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.alldoccompose.R
import com.example.alldoccompose.domain.models.MediaFile
import com.example.alldoccompose.ui.common.AnimatedButton
import com.example.alldoccompose.ui.common.AppBar
import com.example.alldoccompose.ui.common.bounceClick
import com.example.alldoccompose.ui.screens.dialog.DeleteConfirmationDialog
import com.example.alldoccompose.ui.vm.AiCleanerViewModel
import com.example.alldoccompose.util.formatStorageSize
import com.example.alldoccompose.util.states.MediaLoadingState
import com.valentinilk.shimmer.ShimmerBounds
import com.valentinilk.shimmer.rememberShimmer
import com.valentinilk.shimmer.shimmer
import org.koin.androidx.compose.koinViewModel
import java.io.File

@Composable
fun AiMediaSeeAllScreen(
    navController: NavHostController,
    mediaTypeArg: String,
    vm: AiCleanerViewModel = koinViewModel(),
) {
    val context = LocalContext.current
    val isVideo = remember(mediaTypeArg) { mediaTypeArg.equals("VIDEO", ignoreCase = true) }

    LaunchedEffect(isVideo) {
        if (isVideo) {
            if (vm.videosState.value is MediaLoadingState.Idle) vm.loadVideos(context)
        } else {
            if (vm.imagesState.value is MediaLoadingState.Idle) vm.loadImages(context)
        }
    }

    val state by if (isVideo) {
        vm.videosState.collectAsStateWithLifecycle()
    } else {
        vm.imagesState.collectAsStateWithLifecycle()
    }

    val allItems = state.mediaItems()
    val isLoading = state is MediaLoadingState.Loading || state is MediaLoadingState.Idle

    val selectedPaths = remember { SnapshotStateSet<String>() }

    LaunchedEffect(allItems) {
        val valid = allItems.map { it.path }.toHashSet()
        selectedPaths.retainAll(valid)
    }

    val selectedCount = selectedPaths.size
    val totalSelectedBytes = allItems.filter { it.path in selectedPaths }.sumOf { it.sizeInBytes }
    val allSelected = allItems.isNotEmpty() && allItems.all { it.path in selectedPaths }
    var showDeleteDialog by remember { mutableStateOf(false) }

    val screenTitle = if (selectedCount > 0)
        stringResource(R.string.n_selected, selectedCount)
    else
        stringResource(if (isVideo) R.string.video else R.string.images)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .navigationBarsPadding(),
    ) {
        AppBar(
            text = screenTitle,
            navItem = {
                if (selectedCount > 0) {
                    Icon(
                        painter = painterResource(R.drawable.ic_close),
                        contentDescription = stringResource(R.string.clear_selection),
                        tint = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.bounceClick { selectedPaths.clear() },
                    )
                } else {
                    Icon(
                        painter = painterResource(R.drawable.ic_back),
                        contentDescription = stringResource(R.string.back),
                        tint = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.bounceClick { navController.popBackStack() },
                    )
                }
            },
            menuItems = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.clickable {
                        if (allSelected) selectedPaths.removeAll(allItems.map { it.path }.toHashSet())
                        else selectedPaths.addAll(allItems.map { it.path })
                    },
                ) {
                    Text(
                        text = stringResource(R.string.select_all),
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(end = 5.dp),
                    )
                    Checkbox(
                        checked = allSelected,
                        onCheckedChange = {
                            if (allSelected) selectedPaths.removeAll(allItems.map { it.path }.toHashSet())
                            else selectedPaths.addAll(allItems.map { it.path })
                        },
                        checkmarkStroke = Stroke(5f),
                        outlineStroke = Stroke(5f),
                        modifier = Modifier
                            .size(20.dp)
                            .padding(start = 5.dp),
                        colors = CheckboxDefaults.colors(
                            checkmarkColor = Color.White,
                            checkedColor = MaterialTheme.colorScheme.primary,
                            uncheckedColor = MaterialTheme.colorScheme.outline,
                        ),
                    )
                }
            },
        )

        when {
            isLoading -> AiMediaGridShimmer(modifier = Modifier.weight(1f))
            allItems.isEmpty() -> AiMediaEmptyHint(modifier = Modifier.weight(1f))
            else -> AiMediaGrid(
                modifier = Modifier.weight(1f),
                items = allItems,
                isVideo = isVideo,
                selectedPaths = selectedPaths,
                onToggle = { path ->
                    if (path in selectedPaths) selectedPaths.remove(path)
                    else selectedPaths.add(path)
                },
            )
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
                    text = stringResource(R.string.delete_button, totalSelectedBytes.formatStorageSize()),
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
            vm.deleteFiles(selectedPaths.toList()) {
                selectedPaths.clear()
            }
        },
    )
}

@Composable
private fun AiMediaGrid(
    modifier: Modifier = Modifier,
    items: List<MediaFile>,
    isVideo: Boolean,
    selectedPaths: SnapshotStateSet<String>,
    onToggle: (String) -> Unit,
) {
    LazyVerticalGrid(
        columns = GridCells.Fixed(3),
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        items(items = items, key = { it.path }) { file ->
            AiMediaGridItem(
                file = file,
                isVideo = isVideo,
                isSelected = file.path in selectedPaths,
                onToggle = { onToggle(file.path) },
            )
        }
    }
}

@Composable
private fun AiMediaGridItem(
    file: MediaFile,
    isVideo: Boolean,
    isSelected: Boolean,
    onToggle: () -> Unit,
) {
    val thumbShape = RoundedCornerShape(8.dp)
    Column(modifier = Modifier.clickable(onClick = onToggle)) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .clip(thumbShape)
                .background(Color(0xFFE0E0E0)),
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
            if (isVideo) {
                Image(
                    painter = painterResource(R.drawable.ic_video_play),
                    contentDescription = null,
                    modifier = Modifier.align(Alignment.Center),
                )
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 4.dp, end = 4.dp, top = 8.dp, bottom = 12.dp),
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
                modifier = Modifier.size(20.dp),
                checkmarkStroke = Stroke(5f),
                outlineStroke = Stroke(5f),
                colors = CheckboxDefaults.colors(
                    checkmarkColor = Color.White,
                    checkedColor = MaterialTheme.colorScheme.primary,
                    uncheckedColor = MaterialTheme.colorScheme.outline,
                ),
            )
        }
    }
}

@Composable
private fun AiMediaGridShimmer(modifier: Modifier = Modifier) {
    val shimmer = rememberShimmer(shimmerBounds = ShimmerBounds.View)
    LazyVerticalGrid(
        columns = GridCells.Fixed(3),
        modifier = modifier
            .fillMaxWidth()
            .shimmer(shimmer),
        contentPadding = PaddingValues(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        items(12) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0xFFDDDDDD)),
            )
        }
    }
}

@Composable
private fun AiMediaEmptyHint(modifier: Modifier = Modifier) {
    Box(modifier = modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        Text(
            text = stringResource(R.string.no_media_found, ""),
            style = MaterialTheme.typography.bodyMedium.copy(
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f),
            ),
        )
    }
}

private fun MediaLoadingState.mediaItems(): List<MediaFile> = when (this) {
    is MediaLoadingState.Success -> mediaFiles
    is MediaLoadingState.Complete -> mediaFiles
    else -> emptyList()
}
