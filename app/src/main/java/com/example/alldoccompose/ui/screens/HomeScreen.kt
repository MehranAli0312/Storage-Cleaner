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
import com.example.alldoccompose.domain.models.DuplicateGroup
import com.example.alldoccompose.domain.models.MediaFile
import com.example.alldoccompose.permission.AppPermission
import com.example.alldoccompose.permission.LocalAppPermissionManager
import com.example.alldoccompose.ui.common.AppBar
import com.example.alldoccompose.ui.common.LottieView
import com.example.alldoccompose.ui.common.bounceClick
import com.example.alldoccompose.ui.graph.NavRoute
import com.example.alldoccompose.ui.screens.components.HomeFeatureCardState
import com.example.alldoccompose.ui.screens.components.HomeFeatures
import com.example.alldoccompose.ui.screens.components.HomeImageCategoriesRow
import com.example.alldoccompose.ui.screens.components.HomeJunkCard
import com.example.alldoccompose.ui.screens.components.HomeSection
import com.example.alldoccompose.ui.vm.AllVideosViewModel
import com.example.alldoccompose.ui.vm.DuplicatePhotoViewModel
import com.example.alldoccompose.ui.vm.DuplicateVideoViewModel
import com.example.alldoccompose.ui.vm.ImageCategoryViewModel
import com.example.alldoccompose.ui.vm.JunkCleanerViewModel
import com.example.alldoccompose.ui.vm.ScreenshotPhotosViewModel
import com.example.alldoccompose.ui.vm.SimilarPhotoViewModel
import com.example.alldoccompose.ui.vm.TrashPhotosViewModel
import com.example.alldoccompose.util.formatStorageSize
import com.example.alldoccompose.util.states.DuplicateMediaUiState
import org.koin.androidx.compose.koinViewModel

@Composable
fun HomeScreen(
    navController: NavHostController,
    viewModel: JunkCleanerViewModel = koinViewModel(),
    imageCategoryViewModel: ImageCategoryViewModel = koinViewModel(),
    similarPhotoViewModel: SimilarPhotoViewModel = koinViewModel(),
    duplicatePhotoViewModel: DuplicatePhotoViewModel = koinViewModel(),
    screenshotPhotosViewModel: ScreenshotPhotosViewModel = koinViewModel(),
    trashPhotosViewModel: TrashPhotosViewModel = koinViewModel(),
    allVideosViewModel: AllVideosViewModel = koinViewModel(),
    duplicateVideoViewModel: DuplicateVideoViewModel = koinViewModel(),
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val imageCategoryUiState by imageCategoryViewModel.uiState.collectAsStateWithLifecycle()
    val similarUiState by similarPhotoViewModel.uiState.collectAsStateWithLifecycle()
    val duplicateUiState by duplicatePhotoViewModel.uiState.collectAsStateWithLifecycle()
    val screenshotUiState by screenshotPhotosViewModel.uiState.collectAsStateWithLifecycle()
    val trashUiState by trashPhotosViewModel.uiState.collectAsStateWithLifecycle()
    val allVideosUiState by allVideosViewModel.uiState.collectAsStateWithLifecycle()
    val duplicateVideoUiState by duplicateVideoViewModel.uiState.collectAsStateWithLifecycle()
    val permissionManager = LocalAppPermissionManager.current
    val permissionUiState by permissionManager.uiState.collectAsStateWithLifecycle()
    val hasAllFilesAccess = permissionUiState.isGranted(AppPermission.AllFilesAccess)
    val scrollState = rememberScrollState()

    LaunchedEffect(hasAllFilesAccess) {
        if (hasAllFilesAccess) {
            imageCategoryViewModel.ensureScan(context)
            similarPhotoViewModel.loadGroups(context)
            duplicatePhotoViewModel.loadGroups(context)
            screenshotPhotosViewModel.loadGroups(context)
            trashPhotosViewModel.loadGroups(context)
            allVideosViewModel.loadGroups(context)
            duplicateVideoViewModel.loadGroups(context)
        }
    }

    val similarGroups = (similarUiState as? DuplicateMediaUiState.Content)?.groups.orEmpty()
    val similarCardState = homeFeatureCardState(similarUiState, similarGroups)

    val duplicateGroups = (duplicateUiState as? DuplicateMediaUiState.Content)?.groups.orEmpty()
    val duplicateCardState = homeFeatureCardState(duplicateUiState, duplicateGroups)

    val screenshotFiles = (screenshotUiState as? DuplicateMediaUiState.Content)
        ?.groups
        ?.flatMap { it.files }
        .orEmpty()
    val screenshotCardState = homeFeatureMediaCardState(screenshotUiState, screenshotFiles)

    val trashFiles = (trashUiState as? DuplicateMediaUiState.Content)
        ?.groups
        ?.flatMap { it.files }
        .orEmpty()
    val trashCardState = homeFeatureMediaCardState(trashUiState, trashFiles)

    val allVideoFiles = (allVideosUiState as? DuplicateMediaUiState.Content)
        ?.groups
        ?.flatMap { it.files }
        .orEmpty()
    val allVideosCardState = homeFeatureMediaCardState(allVideosUiState, allVideoFiles)

    val duplicateVideoGroups =
        (duplicateVideoUiState as? DuplicateMediaUiState.Content)?.groups.orEmpty()
    val duplicateVideoCardState = homeFeatureCardState(duplicateVideoUiState, duplicateVideoGroups)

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
                .verticalScroll(scrollState)
                .padding(horizontal = 16.dp, vertical = 12.dp),
        ) {
            HomeJunkCard(
                totalSizeBytes = uiState.totalSelectedSizeBytes,
                isScanning = uiState.isScanning,
            ) {
                permissionManager.runWithAllFilesAccess {
                    navController.navigate(NavRoute.JunkCleanerScreenRoute.route)
                }
            }

            Spacer(modifier = Modifier.size(16.dp))

            HomeImageCategoriesRow(
                uiState = imageCategoryUiState,
                onCategoryClick = { category ->
                    permissionManager.runWithAllFilesAccess {
                        navController.navigate(
                            NavRoute.ImageCategoryListScreenRoute.createRoute(category.id),
                        )
                    }
                },
            )

            Spacer(modifier = Modifier.size(20.dp))

            HomeSection(
                title = stringResource(R.string.home_section_photos),
                subtitle = stringResource(R.string.home_section_photos_desc),
            ) {
                Row(modifier = Modifier.fillMaxWidth()) {
                    HomeFeatures(
                        modifier = Modifier.weight(1f),
                        title = stringResource(R.string.similar_photos),
                        cardState = similarCardState,
                        onClick = {
                            permissionManager.runWithAllFilesAccess {
                                navController.navigate(NavRoute.SimilarPhotoScreenRoute.route)
                            }
                        },
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    HomeFeatures(
                        modifier = Modifier.weight(1f),
                        title = stringResource(R.string.dup_photos),
                        cardState = duplicateCardState,
                        onClick = {
                            permissionManager.runWithAllFilesAccess {
                                navController.navigate(NavRoute.DuplicatePhotoScreenRoute.route)
                            }
                        },
                    )
                }

                Spacer(modifier = Modifier.size(10.dp))

                Row(modifier = Modifier.fillMaxWidth()) {
                    HomeFeatures(
                        modifier = Modifier.weight(1f),
                        title = stringResource(R.string.screenshot_photos),
                        cardState = screenshotCardState,
                        onClick = {
                            permissionManager.runWithAllFilesAccess {
                                navController.navigate(NavRoute.ScreenshotPhotosScreenRoute.route)
                            }
                        },
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    HomeFeatures(
                        modifier = Modifier.weight(1f),
                        title = stringResource(R.string.trash_photos),
                        cardState = trashCardState,
                        onClick = {
                            permissionManager.runWithAllFilesAccess {
                                navController.navigate(NavRoute.TrashPhotosScreenRoute.route)
                            }
                        },
                    )
                }
            }

            Spacer(modifier = Modifier.size(8.dp))

            HomeSection(
                title = stringResource(R.string.home_section_videos),
                subtitle = stringResource(R.string.home_section_videos_desc),
            ) {
                Row(modifier = Modifier.fillMaxWidth()) {
                    HomeFeatures(
                        modifier = Modifier.weight(1f),
                        title = stringResource(R.string.all_videos),
                        cardState = allVideosCardState,
                        onClick = {
                            permissionManager.runWithAllFilesAccess {
                                navController.navigate(NavRoute.AllVideosScreenRoute.route)
                            }
                        },
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    HomeFeatures(
                        modifier = Modifier.weight(1f),
                        title = stringResource(R.string.dup_videos),
                        cardState = duplicateVideoCardState,
                        onClick = {
                            permissionManager.runWithAllFilesAccess {
                                navController.navigate(NavRoute.DuplicateVideoScreenRoute.route)
                            }
                        },
                    )
                }
            }

            Spacer(modifier = Modifier.size(12.dp))
        }
    }
}

private fun homeFeatureCardState(
    uiState: DuplicateMediaUiState,
    groups: List<DuplicateGroup>,
): HomeFeatureCardState {
    return when (uiState) {
        is DuplicateMediaUiState.Loading,
        is DuplicateMediaUiState.Idle,
        -> HomeFeatureCardState.Loading

        is DuplicateMediaUiState.Content -> {
            val firstFile = groups.firstOrNull()?.files?.firstOrNull()
            if (firstFile == null) {
                HomeFeatureCardState.Empty
            } else {
                HomeFeatureCardState.Ready(
                    thumbnailPath = firstFile.path,
                    sizeLabel = groups.sumOf { it.totalSizeInBytes }.formatStorageSize(),
                )
            }
        }

        else -> HomeFeatureCardState.Empty
    }
}

private fun homeFeatureMediaCardState(
    uiState: DuplicateMediaUiState,
    files: List<MediaFile>,
): HomeFeatureCardState {
    return when (uiState) {
        is DuplicateMediaUiState.Loading,
        is DuplicateMediaUiState.Idle,
        -> HomeFeatureCardState.Loading

        is DuplicateMediaUiState.Content -> {
            val firstFile = files.firstOrNull()
            if (firstFile == null) {
                HomeFeatureCardState.Empty
            } else {
                HomeFeatureCardState.Ready(
                    thumbnailPath = firstFile.path,
                    sizeLabel = files.sumOf { it.sizeInBytes }.formatStorageSize(),
                )
            }
        }

        else -> HomeFeatureCardState.Empty
    }
}
