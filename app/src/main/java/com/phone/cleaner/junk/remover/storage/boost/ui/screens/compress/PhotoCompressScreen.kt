package com.phone.cleaner.junk.remover.storage.boost.ui.screens.compress

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.permission.AppPermission
import com.phone.cleaner.junk.remover.storage.boost.permission.LocalAppPermissionManager
import com.phone.cleaner.junk.remover.storage.boost.ui.common.AppBar
import com.phone.cleaner.junk.remover.storage.boost.ui.common.MediaEmptyHint
import com.phone.cleaner.junk.remover.storage.boost.ui.common.MediaGridShimmer
import com.phone.cleaner.junk.remover.storage.boost.ui.common.bounceClick
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.NavRoute
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.acceptNavigationClick
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.compress.components.CompressMediaGrid
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.compress.models.CompressDashboardKind
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.compress.data.compressFiles
import com.phone.cleaner.junk.remover.storage.boost.ui.vm.PhotoCompressViewModel
import com.phone.cleaner.junk.remover.storage.boost.util.states.DuplicateMediaUiState

@Composable
fun PhotoCompressScreen(
    navController: NavHostController,
    vm: PhotoCompressViewModel,
) {
    val context = LocalContext.current
    val permissionUiState by LocalAppPermissionManager.current.uiState
        .collectAsStateWithLifecycle()
    val hasPermission = permissionUiState.isGranted(AppPermission.AllFilesAccess)

    LaunchedEffect(hasPermission) {
        vm.loadGroups(context)
    }

    val uiState by vm.uiState.collectAsStateWithLifecycle()
    val allItems = remember(uiState) { uiState.compressFiles() }

    Column(
        modifier = Modifier
            .fillMaxSize()
    ) {
        AppBar(
            text = stringResource(R.string.photo_compressor),
            navItem = {
                Icon(
                    painter = painterResource(R.drawable.ic_back),
                    contentDescription = stringResource(R.string.back),
                    tint = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.bounceClick { navController.popBackStack() },
                )
            },
            menuItems = { },
        )

        when (val state = uiState) {
            is DuplicateMediaUiState.Idle,
            is DuplicateMediaUiState.Loading -> MediaGridShimmer(modifier = Modifier.weight(1f))

            is DuplicateMediaUiState.PermissionRequired -> MediaEmptyHint(
                modifier = Modifier.weight(1f),
                message = stringResource(R.string.storage_permission_required),
            )

            is DuplicateMediaUiState.Error -> MediaEmptyHint(
                modifier = Modifier.weight(1f),
                message = state.message,
            )

            is DuplicateMediaUiState.Content -> if (allItems.isEmpty()) {
                MediaEmptyHint(
                    modifier = Modifier.weight(1f),
                    message = stringResource(R.string.compress_empty_photos),
                )
            } else {
                CompressMediaGrid(
                    kind = CompressDashboardKind.Photos,
                    modifier = Modifier.weight(1f),
                    items = allItems,
                    onItemClick = { photo ->
                        if (navController.acceptNavigationClick()) {
                            vm.selectPhoto(photo)
                            navController.navigate(NavRoute.PhotoCompressPreviewScreenRoute.route)
                        }
                    },
                )
            }
        }
    }
}
