package com.phone.cleaner.junk.remover.storage.boost.ui.screens.duplicate

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import com.phone.cleaner.junk.remover.storage.boost.ui.common.OnResumeEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.permission.AppPermission
import com.phone.cleaner.junk.remover.storage.boost.permission.LocalAppPermissionManager
import com.phone.cleaner.junk.remover.storage.boost.ui.common.AppBar
import com.phone.cleaner.junk.remover.storage.boost.ui.common.bounceClick
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.NavRoute
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.acceptNavigationClick
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.popBackStackOnClick
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.home.components.HomeFeatures
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.home.data.duplicateDocumentCardState
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.home.data.duplicateGroupCardState
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.home.models.HomeFeatureCardState
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.home.models.HomeFeatureEmptyType
import com.phone.cleaner.junk.remover.storage.boost.ui.vm.DuplicateAudioViewModel
import com.phone.cleaner.junk.remover.storage.boost.ui.vm.DuplicateFileViewModel
import com.phone.cleaner.junk.remover.storage.boost.ui.vm.DuplicatePhotoViewModel
import com.phone.cleaner.junk.remover.storage.boost.ui.vm.DuplicateVideoViewModel
import com.phone.cleaner.junk.remover.storage.boost.util.states.DuplicateDocumentUiState
import com.phone.cleaner.junk.remover.storage.boost.util.states.DuplicateMediaUiState
import org.koin.androidx.compose.koinViewModel

private data class DuplicateFeature(
    val key: String,
    val title: String,
    val cardState: HomeFeatureCardState,
    val route: String,
)

@Composable
fun RemoveDuplicateScreen(
    navController: NavHostController,
    duplicatePhotoViewModel: DuplicatePhotoViewModel = koinViewModel(),
    duplicateVideoViewModel: DuplicateVideoViewModel = koinViewModel(),
    duplicateAudioViewModel: DuplicateAudioViewModel = koinViewModel(),
    duplicateFileViewModel: DuplicateFileViewModel = koinViewModel(),
) {
    val context = LocalContext.current
    val permissionManager = LocalAppPermissionManager.current
    val permissionUiState by permissionManager.uiState.collectAsStateWithLifecycle()
    val hasAllFilesAccess = permissionUiState.isGranted(AppPermission.AllFilesAccess)

    val duplicatePhotoUiState by duplicatePhotoViewModel.uiState.collectAsStateWithLifecycle()
    val duplicateVideoUiState by duplicateVideoViewModel.uiState.collectAsStateWithLifecycle()
    val duplicateAudioUiState by duplicateAudioViewModel.uiState.collectAsStateWithLifecycle()
    val duplicateFileUiState by duplicateFileViewModel.uiState.collectAsStateWithLifecycle()

    OnResumeEffect {
        if (hasAllFilesAccess) {
            duplicatePhotoViewModel.loadGroups(context)
            duplicateVideoViewModel.loadGroups(context)
            duplicateAudioViewModel.loadDuplicates(context)
            duplicateFileViewModel.loadDuplicates(context)
        }
    }

    val features = listOf(
        DuplicateFeature(
            key = "duplicate_photos",
            title = stringResource(R.string.dup_photos),
            cardState = duplicateGroupCardState(
                uiState = duplicatePhotoUiState,
                groups = (duplicatePhotoUiState as? DuplicateMediaUiState.Content)?.groups.orEmpty(),
                emptyType = HomeFeatureEmptyType.Photo,
            ),
            route = NavRoute.DuplicatePhotoScreenRoute.route,
        ),
        DuplicateFeature(
            key = "duplicate_videos",
            title = stringResource(R.string.dup_videos),
            cardState = duplicateGroupCardState(
                uiState = duplicateVideoUiState,
                groups = (duplicateVideoUiState as? DuplicateMediaUiState.Content)?.groups.orEmpty(),
                emptyType = HomeFeatureEmptyType.Video,
            ),
            route = NavRoute.DuplicateVideoScreenRoute.route,
        ),
        DuplicateFeature(
            key = "duplicate_audios",
            title = stringResource(R.string.dup_audios),
            cardState = duplicateGroupCardState(
                uiState = duplicateAudioUiState,
                groups = (duplicateAudioUiState as? DuplicateMediaUiState.Content)?.groups.orEmpty(),
                emptyType = HomeFeatureEmptyType.Audio,
            ),
            route = NavRoute.DuplicateAudioScreenRoute.route,
        ),
        DuplicateFeature(
            key = "duplicate_files",
            title = stringResource(R.string.dup_files),
            cardState = duplicateDocumentCardState(
                uiState = duplicateFileUiState,
                groups = (duplicateFileUiState as? DuplicateDocumentUiState.Content)?.groups.orEmpty(),
            ),
            route = NavRoute.DuplicateFileScreenRoute.route,
        ),
    )

    Column(modifier = Modifier.fillMaxSize()) {
        AppBar(
            text = stringResource(R.string.tool_remove_duplicate),
            navItem = {
                Icon(
                    painter = painterResource(R.drawable.ic_back),
                    contentDescription = stringResource(R.string.back),
                    tint = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.bounceClick { navController.popBackStackOnClick() },
                )
            },
            menuItems = null,
        )

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(15.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            items(
                items = features,
                key = { it.key },
                contentType = { "duplicate_feature" },
            ) { feature ->
                HomeFeatures(
                    title = feature.title,
                    cardState = feature.cardState,
                    onClick = {
                        if (navController.acceptNavigationClick()) {
                            permissionManager.runWithRoute(feature.route) {
                                navController.navigate(feature.route)
                            }
                        }
                    },
                )
            }
        }
    }
}
