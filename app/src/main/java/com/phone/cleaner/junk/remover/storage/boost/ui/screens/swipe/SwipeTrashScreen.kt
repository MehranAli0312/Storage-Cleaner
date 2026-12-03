package com.phone.cleaner.junk.remover.storage.boost.ui.screens.swipe

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.domain.models.MediaFile
import com.phone.cleaner.junk.remover.storage.boost.permission.AppPermission
import com.phone.cleaner.junk.remover.storage.boost.permission.LocalAppPermissionManager
import com.phone.cleaner.junk.remover.storage.boost.ui.common.AppButton
import com.phone.cleaner.junk.remover.storage.boost.ui.common.MediaCleanEmptyHint
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.NavRoute
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.acceptNavigationClick
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.navigateToCleanerProcessing
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.popBackStackOnClick
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.dialog.DeleteConfirmationDialog
import com.phone.cleaner.junk.remover.storage.boost.ui.vm.SwipeGalleryViewModel
import com.phone.cleaner.junk.remover.storage.boost.util.formatStorageSize
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun SwipeTrashScreen(
    navController: NavHostController,
    viewModel: SwipeGalleryViewModel,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val permissionState by LocalAppPermissionManager.current.uiState.collectAsStateWithLifecycle()
    val hasStorageAccess = permissionState.isGranted(AppPermission.MediaAccess)
    val trash = if (hasStorageAccess) state.trash else emptyList()
    val totalSize = remember(trash) { trash.sumOf { it.sizeInBytes } }.formatStorageSize()
    var showDeleteDialog by rememberSaveable { mutableStateOf(false) }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface)
            .navigationBarsPadding(),
    ) {
        CenterAlignedTopAppBar(
            title = {
                Text(
                    text = stringResource(R.string.swipe_trash_title, totalSize),
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            },
            navigationIcon = {
                IconButton(onClick = { navController.popBackStackOnClick() }) {
                    Icon(
                        painter = painterResource(R.drawable.ic_close),
                        contentDescription = stringResource(R.string.close),
                    )
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = MaterialTheme.colorScheme.surface,
            ),
        )

        if (trash.isEmpty()) {
            MediaCleanEmptyHint(
                modifier = Modifier.weight(1f),
                message = stringResource(
                    if (hasStorageAccess) R.string.swipe_trash_empty
                    else R.string.storage_permission_required,
                ),
            )
        } else {
            Text(
                text = stringResource(R.string.swipe_trash_restore_hint),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .padding(horizontal = 14.dp, vertical = 7.dp),
            )
            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(trash, key = { it.path }) { photo ->
                    RestorePhotoTile(photo = photo, onRestore = { viewModel.restorePhoto(photo.path) })
                }
            }

            AppButton(
                text = pluralStringResource(
                    R.plurals.swipe_trash_delete_photos,
                    trash.size,
                    trash.size,
                    totalSize,
                ),
                onClick = { showDeleteDialog = true },
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            )
            TextButton(
                onClick = {
                    if (navController.acceptNavigationClick()) {
                        viewModel.restoreAllPhotos()
                        navController.popBackStack()
                    }
                },
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
            ) {
                Text(stringResource(R.string.swipe_trash_recover_all))
            }
        }
    }

    DeleteConfirmationDialog(
        visible = showDeleteDialog && trash.isNotEmpty(),
        title = stringResource(R.string.empty_trash),
        message = stringResource(R.string.swipe_empty_trash_message),
        onDismiss = { showDeleteDialog = false },
        onConfirm = {
            showDeleteDialog = false
            if (viewModel.emptyTrash()) {
                navController.navigateToCleanerProcessing(NavRoute.SwipeGalleryScreenRoute.route)
            }
        },
    )
}

@Composable
private fun RestorePhotoTile(photo: MediaFile, onRestore: () -> Unit) {
    val shape = RoundedCornerShape(12.dp)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(0.8f)
            .clip(shape)
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .clickable(
                role = Role.Button,
                onClickLabel = stringResource(R.string.swipe_trash_restore_photo, photo.name),
                onClick = onRestore,
            ),
    ) {
        AsyncImage(
            model = File(photo.path),
            contentDescription = photo.name,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )
        Icon(
            painter = painterResource(R.drawable.ic_hero_refresh),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onPrimary,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(6.dp)
                .size(26.dp)
                .background(MaterialTheme.colorScheme.primary, CircleShape)
                .padding(5.dp),
        )
    }
}
