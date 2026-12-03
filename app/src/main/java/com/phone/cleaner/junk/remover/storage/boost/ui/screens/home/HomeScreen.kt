package com.phone.cleaner.junk.remover.storage.boost.ui.screens.home

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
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
import com.phone.cleaner.junk.remover.storage.boost.domain.models.StorageSpecs
import com.phone.cleaner.junk.remover.storage.boost.domain.usecase.GetDeviceInfoUseCase
import com.phone.cleaner.junk.remover.storage.boost.permission.AppPermission
import com.phone.cleaner.junk.remover.storage.boost.permission.LocalAppPermissionManager
import com.phone.cleaner.junk.remover.storage.boost.ui.common.AppBarMixTitle
import com.phone.cleaner.junk.remover.storage.boost.ui.common.OnResumeEffect
import com.phone.cleaner.junk.remover.storage.boost.ui.common.ProAppBarAction
import com.phone.cleaner.junk.remover.storage.boost.ui.common.bounceClick
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.NavRoute
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.acceptNavigationClick
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.navigateOnClick
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.home.components.HomeGridHorizontalPadding
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.home.components.HomeStorageCard
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.home.components.HomePhotoCleanupGrid
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.home.components.HomeSection
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.home.components.HomeVideoCleanupGrid
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.home.data.rememberPhotoGroupCardState
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.home.models.HomeFeatureEmptyType
import com.phone.cleaner.junk.remover.storage.boost.ui.vm.AllVideosViewModel
import com.phone.cleaner.junk.remover.storage.boost.ui.vm.BlurPhotoViewModel
import com.phone.cleaner.junk.remover.storage.boost.ui.vm.DuplicatePhotoViewModel
import com.phone.cleaner.junk.remover.storage.boost.ui.vm.DuplicateVideoViewModel
import com.phone.cleaner.junk.remover.storage.boost.ui.vm.ScreenRecordingsViewModel
import com.phone.cleaner.junk.remover.storage.boost.ui.vm.ScreenshotPhotosViewModel
import com.phone.cleaner.junk.remover.storage.boost.ui.vm.SimilarPhotoViewModel
import com.phone.cleaner.junk.remover.storage.boost.ui.vm.SimilarVideoViewModel
import com.phone.cleaner.junk.remover.storage.boost.ui.vm.TrashPhotosViewModel
import kotlinx.coroutines.launch
import org.koin.androidx.compose.koinViewModel
import org.koin.compose.koinInject

@Composable
fun HomeScreen(
    navController: NavHostController,
    similarPhotoViewModel: SimilarPhotoViewModel = koinViewModel(),
    blurPhotoViewModel: BlurPhotoViewModel = koinViewModel(),
    duplicatePhotoViewModel: DuplicatePhotoViewModel = koinViewModel(),
    screenshotPhotosViewModel: ScreenshotPhotosViewModel = koinViewModel(),
    trashPhotosViewModel: TrashPhotosViewModel = koinViewModel(),
    allVideosViewModel: AllVideosViewModel = koinViewModel(),
    duplicateVideoViewModel: DuplicateVideoViewModel = koinViewModel(),
    screenRecordingsViewModel: ScreenRecordingsViewModel = koinViewModel(),
    similarVideoViewModel: SimilarVideoViewModel = koinViewModel(),
) {
    val context = LocalContext.current
    val colorScheme = MaterialTheme.colorScheme

    val getDeviceInfo: GetDeviceInfoUseCase = koinInject()
    val storageScope = rememberCoroutineScope()
    var storageSpecs by remember { mutableStateOf<StorageSpecs?>(null) }
    val permissionManager = LocalAppPermissionManager.current
    val permissionUiState by permissionManager.uiState.collectAsStateWithLifecycle()
    val hasAllFilesAccess = permissionUiState.isGranted(AppPermission.AllFilesAccess)
    val scrollState = rememberScrollState()

    OnResumeEffect {
        storageScope.launch { storageSpecs = getDeviceInfo.storageSpecs() }
    }

    LaunchedEffect(hasAllFilesAccess) {
        similarPhotoViewModel.loadGroups(context)
        duplicatePhotoViewModel.loadGroups(context)
        screenshotPhotosViewModel.loadGroups(context)
        trashPhotosViewModel.loadGroups(context)
        allVideosViewModel.loadGroups(context)
        duplicateVideoViewModel.loadGroups(context)
        screenRecordingsViewModel.loadGroups(context)
        similarVideoViewModel.loadGroups(context)
        blurPhotoViewModel.loadGroups(context)
    }

    val similarCardState = rememberPhotoGroupCardState(similarPhotoViewModel)
    val duplicatePhotoCardState = rememberPhotoGroupCardState(duplicatePhotoViewModel)
    val screenshotCardState = rememberPhotoGroupCardState(screenshotPhotosViewModel)
    val trashCardState = rememberPhotoGroupCardState(trashPhotosViewModel)
    val allVideosCardState = rememberPhotoGroupCardState(
        viewModel = allVideosViewModel,
        emptyType = HomeFeatureEmptyType.Video,
    )
    val duplicateVideoCardState = rememberPhotoGroupCardState(
        viewModel = duplicateVideoViewModel,
        emptyType = HomeFeatureEmptyType.Video,
    )
    val screenRecordingCardState = rememberPhotoGroupCardState(
        viewModel = screenRecordingsViewModel,
        emptyType = HomeFeatureEmptyType.Video,
    )
    val similarVideoCardState = rememberPhotoGroupCardState(
        viewModel = similarVideoViewModel,
        emptyType = HomeFeatureEmptyType.Video,
    )
    val blurCardState = rememberPhotoGroupCardState(blurPhotoViewModel)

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
            menuItems = {
                ProAppBarAction {
                    navController.navigate(NavRoute.ProScreenRoute.route)
                }
            },
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(scrollState)
                .padding(horizontal = HomeGridHorizontalPadding, vertical = 12.dp),
        ) {
            HomeStorageCard(storageSpecs = storageSpecs)

            Spacer(modifier = Modifier.size(20.dp))

            HomeSection(
                title = stringResource(R.string.home_section_photos),
                iconRes = R.drawable.ic_section_photo_cleanup,
                contentSpacing = 6.dp,
            ) {
                HomePhotoCleanupGrid(
                    similarCardState = similarCardState,
                    duplicatePhotoCardState = duplicatePhotoCardState,
                    screenshotCardState = screenshotCardState,
                    trashCardState = trashCardState,
                    blurCardState = blurCardState,
                    onFeatureClick = { route ->
                        if (navController.acceptNavigationClick()) {
                            permissionManager.runWithRoute(route) {
                                navController.navigate(route)
                            }
                        }
                    },
                )
            }

            Spacer(modifier = Modifier.size(20.dp))

            HomeSection(
                title = stringResource(R.string.home_section_videos),
                iconRes = R.drawable.ic_section_video_cleanup,
                contentSpacing = 6.dp,
            ) {
                HomeVideoCleanupGrid(
                    allVideosCardState = allVideosCardState,
                    duplicateVideoCardState = duplicateVideoCardState,
                    screenRecordingCardState = screenRecordingCardState,
                    similarVideoCardState = similarVideoCardState,
                    onFeatureClick = { route ->
                        if (navController.acceptNavigationClick()) {
                            permissionManager.runWithRoute(route) {
                                navController.navigate(route)
                            }
                        }
                    },
                )
            }

            Spacer(modifier = Modifier.size(12.dp))
        }
    }

}
