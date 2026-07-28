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
import androidx.compose.material3.SecondaryTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.core.net.toUri
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.alldoccompose.R
import com.example.alldoccompose.domain.models.WhatsAppMediaEntity
import com.example.alldoccompose.ui.common.AnimatedButton
import com.example.alldoccompose.ui.common.AppBar
import com.example.alldoccompose.ui.common.bounceClick
import com.example.alldoccompose.ui.graph.NavRoute
import com.example.alldoccompose.ui.graph.navigateToDeletionSuccess
import com.example.alldoccompose.ui.screens.dialog.DeleteConfirmationDialog
import com.example.alldoccompose.ui.theme.AppTheme
import com.example.alldoccompose.ui.vm.WhatsAppMediaVM
import com.example.alldoccompose.util.WhatsAppMediaType
import com.example.alldoccompose.util.formatStorageSize
import com.example.alldoccompose.util.states.WhatsAppMediaLoadingState
import com.valentinilk.shimmer.ShimmerBounds
import com.valentinilk.shimmer.rememberShimmer
import com.valentinilk.shimmer.shimmer
import org.koin.androidx.compose.koinViewModel
import java.io.File

@Composable
fun WASeeAllScreen(
    navController: NavHostController,
    mediaTypeArg: String,
    vm: WhatsAppMediaVM = koinViewModel(),
) {
    val context = LocalContext.current
    val mediaType = remember(mediaTypeArg) {
        runCatching { WhatsAppMediaType.valueOf(mediaTypeArg) }.getOrDefault(WhatsAppMediaType.IMAGE)
    }

    // Only trigger load if state is still Idle (not yet started by WACleanerScreen)
    LaunchedEffect(mediaType) {
        when (mediaType) {
            WhatsAppMediaType.IMAGE ->
                if (vm.imagesState.value is WhatsAppMediaLoadingState.Idle) vm.loadImages(context)

            WhatsAppMediaType.VIDEO ->
                if (vm.videosState.value is WhatsAppMediaLoadingState.Idle) vm.loadVideos(context)

            else -> {}
        }
    }

    val state by when (mediaType) {
        WhatsAppMediaType.IMAGE -> vm.imagesState.collectAsStateWithLifecycle()
        WhatsAppMediaType.VIDEO -> vm.videosState.collectAsStateWithLifecycle()
        else -> vm.imagesState.collectAsStateWithLifecycle()
    }

    val receivedItems = state.tabItems(isSent = false)
    val sentItems = state.tabItems(isSent = true)
    val isLoading =
        state is WhatsAppMediaLoadingState.Loading || state is WhatsAppMediaLoadingState.Idle

    var selectedTab by remember { mutableIntStateOf(0) }
    val currentItems = if (selectedTab == 0) receivedItems else sentItems

    // Snapshot-aware set so Compose tracks mutations without copying the whole set
    val selectedPaths = remember { SnapshotStateSet<String>() }

    // Clear selections that no longer exist in the current tab's items
    LaunchedEffect(currentItems) {
        val validPaths = currentItems.map { it.path }.toHashSet()
        selectedPaths.retainAll(validPaths)
    }

    val selectedCount = selectedPaths.size
    val totalSelectedBytes = currentItems
        .filter { it.path in selectedPaths }
        .sumOf { it.sizeInBytes }
    val allSelected = currentItems.isNotEmpty() && currentItems.all { it.path in selectedPaths }
    var showDeleteDialog by remember { mutableStateOf(false) }

    val screenTitle = if (selectedCount > 0)
        stringResource(R.string.n_selected, selectedCount)
    else
        stringResource(if (mediaType == WhatsAppMediaType.IMAGE) R.string.images else R.string.video)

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
                        painter = painterResource(id = R.drawable.ic_close),
                        contentDescription = stringResource(R.string.clear_selection),
                        tint = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.bounceClick {
                            selectedPaths.clear()
                        }
                    )
                } else {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_back),
                        contentDescription = stringResource(R.string.back),
                        tint = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.bounceClick {
                            navController.popBackStack()
                        }
                    )
                }
            },
            menuItems = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.clickable {
                        if (allSelected) selectedPaths.removeAll(currentItems.map { it.path }
                            .toHashSet())
                        else selectedPaths.addAll(currentItems.map { it.path })
                    },
                ) {
                    Text(
                        text = stringResource(R.string.select_all),
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(end = 5.dp),
                    )
                    Checkbox(
                        checkmarkStroke = Stroke(5f),
                        outlineStroke = Stroke(5f),
                        modifier = Modifier
                            .size(20.dp)
                            .padding(start = 5.dp),
                        checked = allSelected,
                        onCheckedChange = {
                            if (allSelected) selectedPaths.removeAll(currentItems.map { it.path }
                                .toHashSet())
                            else selectedPaths.addAll(currentItems.map { it.path })
                        },
                        colors = CheckboxDefaults.colors(
                            checkmarkColor = Color.White,
                            checkedColor = MaterialTheme.colorScheme.primary,
                            uncheckedColor = AppTheme.extendedColors.checkboxUnchecked,
                        ),
                    )
                }
            },
        )

        SecondaryTabRow(
            selectedTabIndex = selectedTab,
            containerColor = MaterialTheme.colorScheme.background,
            divider = {},
            indicator = {
                TabRowDefaults.SecondaryIndicator(
                    modifier = Modifier.tabIndicatorOffset(selectedTab, matchContentSize = true),
                )
            },
        ) {
            Tab(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0; selectedPaths.clear() },
                selectedContentColor = MaterialTheme.colorScheme.primary,
                unselectedContentColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.9f),
                text = {
                    Text(
                        text = stringResource(R.string.received),
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = if (selectedTab == 0) FontWeight.SemiBold else FontWeight.Normal,
                        ),
                    )
                },
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1; selectedPaths.clear() },
                selectedContentColor = MaterialTheme.colorScheme.primary,
                unselectedContentColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.9f),
                text = {
                    Text(
                        text = stringResource(R.string.sent),
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = if (selectedTab == 1) FontWeight.SemiBold else FontWeight.Normal,
                        ),
                    )
                },
            )
        }

        when {
            isLoading -> GridShimmer(modifier = Modifier.weight(1f))
            currentItems.isEmpty() -> EmptySeeAllHint(modifier = Modifier.weight(1f))
            else -> MediaGrid(
                modifier = Modifier.weight(1f),
                items = currentItems,
                selectedPaths = selectedPaths,
                mediaType = mediaType,
                onToggle = { path ->
                    if (path in selectedPaths) selectedPaths.remove(path) else selectedPaths.add(
                        path
                    )
                },
                onPlay = { path ->
                    navController.navigate(NavRoute.VideoPlayerScreenRoute.createRoute(path))
                }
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
                    text = stringResource(
                        R.string.delete_button,
                        totalSelectedBytes.formatStorageSize()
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
            vm.deleteFiles(selectedPaths.toList()) { result ->
                selectedPaths.clear()
                if (result.deletedCount > 0) {
                    navController.navigateToDeletionSuccess(
                    deletedCount = result.deletedCount,
                    freedBytes = result.freedBytes,
                    callerRoute = NavRoute.WACleanerScreenRoute.route,
                )
                }
            }
        },
    )
}

@Composable
private fun MediaGrid(
    modifier: Modifier = Modifier,
    items: List<WhatsAppMediaEntity>,
    selectedPaths: SnapshotStateSet<String>,
    mediaType: WhatsAppMediaType,
    onToggle: (String) -> Unit,
    onPlay: (String) -> Unit,
) {
    LazyVerticalGrid(
        columns = GridCells.Fixed(3),
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        items(items = items, key = { it.path }) { entity ->
            MediaGridItem(
                entity = entity,
                mediaType = mediaType,
                isSelected = entity.path in selectedPaths,
                onToggle = { onToggle(entity.path) },
                onPlay = { onPlay(entity.path) },
            )
        }
    }
}

@Composable
private fun MediaGridItem(
    entity: WhatsAppMediaEntity,
    mediaType: WhatsAppMediaType,
    isSelected: Boolean,
    onToggle: () -> Unit,
    onPlay: () -> Unit,
) {
    val thumbShape = RoundedCornerShape(8.dp)

    Column(modifier = Modifier.clickable(onClick = onToggle)) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .clip(thumbShape)
                .background(AppTheme.extendedColors.mediaPlaceholder),
        ) {
            when (mediaType) {
                WhatsAppMediaType.IMAGE -> {
                    AsyncImage(
                        model = ImageRequest.Builder(LocalContext.current)
                            .data(File(entity.path))
                            .crossfade(true)
                            .build(),
                        contentDescription = entity.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                }

                WhatsAppMediaType.VIDEO -> {
                    val videoModel = entity.thumbnailPath
                        ?.let { if (it.startsWith("content://")) it.toUri() else File(it) }
                        ?: File(entity.path)

                    AsyncImage(
                        model = ImageRequest.Builder(LocalContext.current)
                            .data(videoModel)
                            .crossfade(true)
                            .build(),
                        contentDescription = entity.name,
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

                else -> {}
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 4.dp, end = 4.dp, top = 8.dp, bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = entity.sizeInBytes.formatStorageSize(),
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
                    uncheckedColor = AppTheme.extendedColors.checkboxUnchecked,
                ),
            )
        }
    }
}

@Composable
private fun GridShimmer(modifier: Modifier = Modifier) {
    val shimmerInstance = rememberShimmer(shimmerBounds = ShimmerBounds.View)
    LazyVerticalGrid(
        columns = GridCells.Fixed(3),
        modifier = modifier
            .fillMaxWidth()
            .shimmer(shimmerInstance),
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
                    .background(AppTheme.extendedColors.mediaPlaceholder),
            )
        }
    }
}

@Composable
private fun EmptySeeAllHint(modifier: Modifier = Modifier) {
    Box(modifier = modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        Text(
            text = stringResource(R.string.no_wa_media_found, ""),
            style = MaterialTheme.typography.bodyMedium.copy(
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f),
            ),
        )
    }
}

// Extract received or sent items from any state
private fun WhatsAppMediaLoadingState.tabItems(isSent: Boolean): List<WhatsAppMediaEntity> =
    when (this) {
        is WhatsAppMediaLoadingState.Success -> if (isSent) sent else received
        is WhatsAppMediaLoadingState.Complete -> if (isSent) sent else received
        else -> emptyList()
    }
