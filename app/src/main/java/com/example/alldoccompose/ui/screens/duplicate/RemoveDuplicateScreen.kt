package com.example.alldoccompose.ui.screens.duplicate

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.example.alldoccompose.R
import com.example.alldoccompose.permission.AppPermission
import com.example.alldoccompose.permission.LocalAppPermissionManager
import com.example.alldoccompose.ui.common.AppBar
import com.example.alldoccompose.ui.common.bounceClick
import com.example.alldoccompose.ui.graph.NavRoute
import com.example.alldoccompose.ui.screens.home.components.HomeFeatures
import com.example.alldoccompose.ui.screens.home.data.duplicateDocumentCardState
import com.example.alldoccompose.ui.screens.home.data.duplicateGroupCardState
import com.example.alldoccompose.ui.screens.home.models.HomeFeatureEmptyType
import com.example.alldoccompose.ui.vm.DuplicateAudioViewModel
import com.example.alldoccompose.ui.vm.DuplicateFileViewModel
import com.example.alldoccompose.ui.vm.DuplicatePhotoViewModel
import com.example.alldoccompose.ui.vm.DuplicateVideoViewModel
import com.example.alldoccompose.util.states.DuplicateDocumentUiState
import com.example.alldoccompose.util.states.DuplicateMediaUiState
import org.koin.androidx.compose.koinViewModel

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

    LaunchedEffect(hasAllFilesAccess) {
        if (hasAllFilesAccess) {
            duplicatePhotoViewModel.loadGroups(context)
            duplicateVideoViewModel.loadGroups(context)
            duplicateAudioViewModel.loadDuplicates(context)
            duplicateFileViewModel.loadDuplicates(context)
        }
    }

    val duplicatePhotoGroups =
        (duplicatePhotoUiState as? DuplicateMediaUiState.Content)?.groups.orEmpty()
    val duplicateVideoGroups =
        (duplicateVideoUiState as? DuplicateMediaUiState.Content)?.groups.orEmpty()
    val duplicateAudioGroups =
        (duplicateAudioUiState as? DuplicateMediaUiState.Content)?.groups.orEmpty()
    val duplicateFileGroups =
        (duplicateFileUiState as? DuplicateDocumentUiState.Content)?.groups.orEmpty()

    Column(modifier = Modifier.fillMaxSize()) {
        AppBar(
            text = stringResource(R.string.tool_remove_duplicate),
            navItem = {
                Icon(
                    painter = painterResource(R.drawable.ic_back),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier
                        .bounceClick { navController.popBackStack() },
                )
            },
            menuItems = null,
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
        ) {

            Row(modifier = Modifier.fillMaxWidth()) {
                HomeFeatures(
                    modifier = Modifier.weight(1f),
                    title = stringResource(R.string.dup_photos),
                    cardState = duplicateGroupCardState(
                        uiState = duplicatePhotoUiState,
                        groups = duplicatePhotoGroups,
                        emptyType = HomeFeatureEmptyType.Photo,
                    ),
                    onClick = {
                        permissionManager.runWithAllFilesAccess {
                            navController.navigate(NavRoute.DuplicatePhotoScreenRoute.route)
                        }
                    },
                )
                Spacer(modifier = Modifier.width(10.dp))
                HomeFeatures(
                    modifier = Modifier.weight(1f),
                    title = stringResource(R.string.dup_videos),
                    cardState = duplicateGroupCardState(
                        uiState = duplicateVideoUiState,
                        groups = duplicateVideoGroups,
                        emptyType = HomeFeatureEmptyType.Video,
                    ),
                    onClick = {
                        permissionManager.runWithAllFilesAccess {
                            navController.navigate(NavRoute.DuplicateVideoScreenRoute.route)
                        }
                    },
                )
            }

            Spacer(modifier = Modifier.size(10.dp))

            Row(modifier = Modifier.fillMaxWidth()) {
                HomeFeatures(
                    modifier = Modifier.weight(1f),
                    title = stringResource(R.string.dup_audios),
                    cardState = duplicateGroupCardState(
                        uiState = duplicateAudioUiState,
                        groups = duplicateAudioGroups,
                        emptyType = HomeFeatureEmptyType.Audio,
                        fallbackIconRes = R.drawable.audio_place,
                    ),
                    onClick = {
                        permissionManager.runWithAllFilesAccess {
                            navController.navigate(NavRoute.DuplicateAudioScreenRoute.route)
                        }
                    },
                )
                Spacer(modifier = Modifier.width(10.dp))
                HomeFeatures(
                    modifier = Modifier.weight(1f),
                    title = stringResource(R.string.dup_files),
                    cardState = duplicateDocumentCardState(
                        uiState = duplicateFileUiState,
                        groups = duplicateFileGroups,
                        iconRes = R.drawable.ic_files_sample,
                    ),
                    onClick = {
                        permissionManager.runWithAllFilesAccess {
                            navController.navigate(NavRoute.DuplicateFileScreenRoute.route)
                        }
                    },
                )
            }

        }
    }
}
