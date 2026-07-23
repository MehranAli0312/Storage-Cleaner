package com.example.alldoccompose.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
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
import com.example.alldoccompose.ui.common.LottieView
import com.example.alldoccompose.ui.common.bounceClick
import com.example.alldoccompose.ui.graph.NavRoute
import com.example.alldoccompose.ui.screens.components.HomeFeatures
import com.example.alldoccompose.ui.screens.components.HomeJunkCard
import com.example.alldoccompose.ui.vm.DuplicatePhotoViewModel
import com.example.alldoccompose.ui.vm.JunkCleanerViewModel
import com.example.alldoccompose.ui.vm.SimilarPhotoViewModel
import com.example.alldoccompose.util.formatStorageSize
import com.example.alldoccompose.util.states.DuplicateMediaUiState
import org.koin.androidx.compose.koinViewModel

@Composable
fun HomeScreen(
    navController: NavHostController,
    viewModel: JunkCleanerViewModel = koinViewModel(),
    similarPhotoViewModel: SimilarPhotoViewModel = koinViewModel(),
    duplicatePhotoViewModel: DuplicatePhotoViewModel = koinViewModel(),
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val similarUiState by similarPhotoViewModel.uiState.collectAsStateWithLifecycle()
    val duplicateUiState by duplicatePhotoViewModel.uiState.collectAsStateWithLifecycle()
    val permissionManager = LocalAppPermissionManager.current
    val permissionUiState by permissionManager.uiState.collectAsStateWithLifecycle()
    val hasAllFilesAccess = permissionUiState.isGranted(AppPermission.AllFilesAccess)

    LaunchedEffect(hasAllFilesAccess) {
        if (hasAllFilesAccess) {
            similarPhotoViewModel.loadGroups(context)
            duplicatePhotoViewModel.loadGroups(context)
        }
    }

    val similarGroups = (similarUiState as? DuplicateMediaUiState.Content)?.groups.orEmpty()
    val similarThumbnailPath = similarGroups.firstOrNull()?.files?.firstOrNull()?.path
    val similarTotalSizeLabel = when (similarUiState) {
        is DuplicateMediaUiState.Content ->
            similarGroups.sumOf { it.totalSizeInBytes }.formatStorageSize()
        is DuplicateMediaUiState.Loading, DuplicateMediaUiState.Idle ->
            stringResource(R.string.scanning)
        else -> ""
    }

    val duplicateGroups = (duplicateUiState as? DuplicateMediaUiState.Content)?.groups.orEmpty()
    val duplicateThumbnailPath = duplicateGroups.firstOrNull()?.files?.firstOrNull()?.path
    val duplicateTotalSizeLabel = when (duplicateUiState) {
        is DuplicateMediaUiState.Content ->
            duplicateGroups.sumOf { it.totalSizeInBytes }.formatStorageSize()
        is DuplicateMediaUiState.Loading, DuplicateMediaUiState.Idle ->
            stringResource(R.string.scanning)
        else -> ""
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .navigationBarsPadding(),
    ) {
        AppBar(
            text = stringResource(R.string.app_name),
            navItem = {
                Icon(
                    painter = painterResource(R.drawable.ic_menu_drawer),
                    contentDescription = stringResource(R.string.item_settings),
                    tint = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.bounceClick {
                        navController.navigate(NavRoute.SettingScreenRoute.route)
                    },
                )
            },
            menuItems = {
                LottieView(
                    animationRes = R.raw.pro_anim,
                    modifier = Modifier
                        .size(52.dp)
                        .bounceClick {
                            navController.navigate(NavRoute.ProScreenRoute.route)
                        },
                )
            },
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 10.dp, vertical = 12.dp),
        ) {
            HomeJunkCard(
                totalSizeBytes = uiState.totalSelectedSizeBytes,
                isScanning = uiState.isScanning,
            ) {
                permissionManager.runWithAllFilesAccess {
                    navController.navigate(NavRoute.JunkCleanerScreenRoute.route)
                }
            }

            Spacer(modifier = Modifier.size(12.dp))

            Row(modifier = Modifier.fillMaxWidth()) {
                HomeFeatures(
                    modifier = Modifier.weight(1f),
                    thumbnailPath = similarThumbnailPath,
                    title = stringResource(R.string.similar_photos),
                    subtitle = similarTotalSizeLabel,
                    onClick = {
                        permissionManager.runWithAllFilesAccess {
                            navController.navigate(NavRoute.SimilarPhotoScreenRoute.route)
                        }
                    },
                )
                Spacer(modifier = Modifier.width(10.dp))
                HomeFeatures(
                    modifier = Modifier.weight(1f),
                    thumbnailPath = duplicateThumbnailPath,
                    title = stringResource(R.string.dup_photos),
                    subtitle = duplicateTotalSizeLabel,
                    onClick = {
                        permissionManager.runWithAllFilesAccess {
                            navController.navigate(NavRoute.DuplicatePhotoScreenRoute.route)
                        }
                    },
                )
            }
        }
    }
}
