package com.phone.cleaner.junk.remover.storage.boost.ui.screens.home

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
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.permission.AppPermission
import com.phone.cleaner.junk.remover.storage.boost.permission.LocalAppPermissionManager
import com.phone.cleaner.junk.remover.storage.boost.ui.common.AppBarMixTitle
import com.phone.cleaner.junk.remover.storage.boost.ui.common.bounceClick
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.NavRoute
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.acceptNavigationClick
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.navigateOnClick
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.fix.components.HomeFixMyPhoneCard
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.home.components.HomeFeatures
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.home.components.HomeJunkCard
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.home.components.HomeSection
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.home.data.duplicateGroupCardState
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.home.data.duplicateMediaFilesCardState
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.home.models.HomeFeatureEmptyType
import com.phone.cleaner.junk.remover.storage.boost.ui.vm.AllVideosViewModel
import com.phone.cleaner.junk.remover.storage.boost.ui.vm.DuplicatePhotoViewModel
import com.phone.cleaner.junk.remover.storage.boost.ui.vm.DuplicateVideoViewModel
import com.phone.cleaner.junk.remover.storage.boost.ui.vm.JunkCleanerViewModel
import com.phone.cleaner.junk.remover.storage.boost.ui.vm.ScreenshotPhotosViewModel
import com.phone.cleaner.junk.remover.storage.boost.ui.vm.SimilarPhotoViewModel
import com.phone.cleaner.junk.remover.storage.boost.ui.vm.TrashPhotosViewModel
import com.phone.cleaner.junk.remover.storage.boost.util.states.DuplicateMediaUiState
import org.koin.androidx.compose.koinViewModel

@Composable
fun HomeScreen(
    navController: NavHostController,
    viewModel: JunkCleanerViewModel = koinViewModel(),
    similarPhotoViewModel: SimilarPhotoViewModel = koinViewModel(),
    duplicatePhotoViewModel: DuplicatePhotoViewModel = koinViewModel(),
    screenshotPhotosViewModel: ScreenshotPhotosViewModel = koinViewModel(),
    trashPhotosViewModel: TrashPhotosViewModel = koinViewModel(),
    allVideosViewModel: AllVideosViewModel = koinViewModel(),
    duplicateVideoViewModel: DuplicateVideoViewModel = koinViewModel(),
) {
    val context = LocalContext.current
    val colorScheme = MaterialTheme.colorScheme

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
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
            similarPhotoViewModel.loadGroups(context)
            duplicatePhotoViewModel.loadGroups(context)
            screenshotPhotosViewModel.loadGroups(context)
            trashPhotosViewModel.loadGroups(context)
            allVideosViewModel.loadGroups(context)
            duplicateVideoViewModel.loadGroups(context)
        }
    }

    val similarGroups = (similarUiState as? DuplicateMediaUiState.Content)?.groups.orEmpty()
    val similarCardState = duplicateGroupCardState(similarUiState, similarGroups)

    val duplicateGroups = (duplicateUiState as? DuplicateMediaUiState.Content)?.groups.orEmpty()
    val duplicatePhotoCardState = duplicateGroupCardState(
        uiState = duplicateUiState,
        groups = duplicateGroups,
        emptyType = HomeFeatureEmptyType.Photo,
    )

    val screenshotFiles = (screenshotUiState as? DuplicateMediaUiState.Content)
        ?.groups
        ?.flatMap { it.files }
        .orEmpty()
    val screenshotCardState = duplicateMediaFilesCardState(screenshotUiState, screenshotFiles)

    val trashFiles = (trashUiState as? DuplicateMediaUiState.Content)
        ?.groups
        ?.flatMap { it.files }
        .orEmpty()
    val trashCardState = duplicateMediaFilesCardState(trashUiState, trashFiles)

    val allVideoFiles = (allVideosUiState as? DuplicateMediaUiState.Content)
        ?.groups
        ?.flatMap { it.files }
        .orEmpty()
    val allVideosCardState = duplicateMediaFilesCardState(
        uiState = allVideosUiState,
        files = allVideoFiles,
        emptyType = HomeFeatureEmptyType.Video,
    )

    val duplicateVideoGroups =
        (duplicateVideoUiState as? DuplicateMediaUiState.Content)?.groups.orEmpty()
    val duplicateVideoCardState = duplicateGroupCardState(
        uiState = duplicateVideoUiState,
        groups = duplicateVideoGroups,
        emptyType = HomeFeatureEmptyType.Video,
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
    ) {
        AppBarMixTitle(
            text = buildAnnotatedString {
                withStyle(
                    SpanStyle(
                        color = colorScheme.onBackground,
                        fontWeight = FontWeight.Bold,
                    )
                ) {
                    append(stringResource(R.string.splash_brand_smart))
                }
                append(" ")
                withStyle(
                    SpanStyle(
                        color = colorScheme.primary,
                        fontWeight = FontWeight.Bold,
                    )
                ) {
                    append(stringResource(R.string.splash_brand_cleaner))
                }
            },
            subTitle = stringResource(R.string.home_sub_title),
            navItem = {
                Icon(
                    painter = painterResource(R.drawable.ic_menu_drawer),
                    contentDescription = stringResource(R.string.item_settings),
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.bounceClick {
                        navController.navigateOnClick(NavRoute.SettingScreenRoute.route)
                    },
                )
            },
            menuItems = {},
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
                if (navController.acceptNavigationClick()) {
                    permissionManager.runWithRoute(NavRoute.JunkCleanerScreenRoute.route) {
                        navController.navigate(NavRoute.JunkCleanerScreenRoute.route)
                    }
                }
            }

            Spacer(modifier = Modifier.size(16.dp))

            HomeFixMyPhoneCard(
                onClick = {
                    navController.navigateOnClick(NavRoute.FixMyPhoneScreenRoute.route)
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
                            if (navController.acceptNavigationClick()) {
                                permissionManager.runWithRoute(NavRoute.SimilarPhotoScreenRoute.route) {
                                    navController.navigate(NavRoute.SimilarPhotoScreenRoute.route)
                                }
                            }
                        },
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    HomeFeatures(
                        modifier = Modifier.weight(1f),
                        title = stringResource(R.string.dup_photos),
                        cardState = duplicatePhotoCardState,
                        onClick = {
                            if (navController.acceptNavigationClick()) {
                                permissionManager.runWithRoute(NavRoute.DuplicatePhotoScreenRoute.route) {
                                    navController.navigate(NavRoute.DuplicatePhotoScreenRoute.route)
                                }
                            }
                        },
                    )
                }

                Spacer(modifier = Modifier.size(12.dp))

                Row(modifier = Modifier.fillMaxWidth()) {
                    HomeFeatures(
                        modifier = Modifier.weight(1f),
                        title = stringResource(R.string.screenshot),
                        cardState = screenshotCardState,
                        onClick = {
                            if (navController.acceptNavigationClick()) {
                                permissionManager.runWithRoute(NavRoute.ScreenshotPhotosScreenRoute.route) {
                                    navController.navigate(NavRoute.ScreenshotPhotosScreenRoute.route)
                                }
                            }
                        },
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    HomeFeatures(
                        modifier = Modifier.weight(1f),
                        title = stringResource(R.string.trash_photos),
                        cardState = trashCardState,
                        onClick = {
                            if (navController.acceptNavigationClick()) {
                                permissionManager.runWithRoute(NavRoute.TrashPhotosScreenRoute.route) {
                                    navController.navigate(NavRoute.TrashPhotosScreenRoute.route)
                                }
                            }
                        },
                    )
                }
            }

            Spacer(modifier = Modifier.size(20.dp))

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
                            if (navController.acceptNavigationClick()) {
                                permissionManager.runWithRoute(NavRoute.AllVideosScreenRoute.route) {
                                    navController.navigate(NavRoute.AllVideosScreenRoute.route)
                                }
                            }
                        },
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    HomeFeatures(
                        modifier = Modifier.weight(1f),
                        title = stringResource(R.string.dup_videos),
                        cardState = duplicateVideoCardState,
                        onClick = {
                            if (navController.acceptNavigationClick()) {
                                permissionManager.runWithRoute(NavRoute.DuplicateVideoScreenRoute.route) {
                                    navController.navigate(NavRoute.DuplicateVideoScreenRoute.route)
                                }
                            }
                        },
                    )
                }
            }

            Spacer(modifier = Modifier.size(12.dp))
        }
    }
}
