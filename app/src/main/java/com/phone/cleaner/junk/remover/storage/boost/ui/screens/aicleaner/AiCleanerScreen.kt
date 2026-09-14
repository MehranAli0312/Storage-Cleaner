package com.phone.cleaner.junk.remover.storage.boost.ui.screens.aicleaner

import android.os.Environment
import android.os.StatFs
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.ui.common.AppBar
import com.phone.cleaner.junk.remover.storage.boost.ui.common.bounceClick
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.NavRoute
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.navigateOnClick
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.popBackStackOnClick
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.aicleaner.components.AiApkThumbnailRow
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.aicleaner.components.AiImageThumbnailRow
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.aicleaner.components.AiLargeFileThumbnailRow
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.aicleaner.components.AiMediaSection
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.aicleaner.components.AiSectionDivider
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.aicleaner.components.AiStorageIndicatorCard
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.aicleaner.components.AiVideoThumbnailRow
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.aicleaner.data.isLoading
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.aicleaner.data.largeFileItems
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.aicleaner.data.mediaItems
import com.phone.cleaner.junk.remover.storage.boost.ui.vm.AiCleanerViewModel
import org.koin.androidx.compose.koinViewModel

@Composable
fun AiCleanerScreen(
    navController: NavHostController,
    vm: AiCleanerViewModel = koinViewModel(),
) {
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        vm.loadImages(context)
        vm.loadVideos(context)
        vm.loadApks()
        vm.loadLargeFiles(context)
    }

    val imagesState by vm.imagesState.collectAsStateWithLifecycle()
    val videosState by vm.videosState.collectAsStateWithLifecycle()
    val apkFiles by vm.apkFiles.collectAsStateWithLifecycle()
    val apkLoading by vm.apkLoading.collectAsStateWithLifecycle()
    val largeFilesState by vm.largeFilesState.collectAsStateWithLifecycle()

    val imageItems = imagesState.mediaItems()
    val videoItems = videosState.mediaItems()
    val largeFileItems = largeFilesState.largeFileItems()

    val totalSizeBytes = imageItems.sumOf { it.sizeInBytes } +
            videoItems.sumOf { it.sizeInBytes } +
            apkFiles.sumOf { it.sizeKb.toLong() * 1024L } +
            largeFileItems.sumOf { it.sizeInBytes }

    val totalDeviceBytes = remember {
        runCatching {
            StatFs(Environment.getExternalStorageDirectory().path).totalBytes
        }.getOrDefault(128L * 1024 * 1024 * 1024)
    }

    val usedPercent = if (totalDeviceBytes > 0) {
        ((totalSizeBytes.toFloat() / totalDeviceBytes.toFloat()) * 100f).coerceIn(0f, 100f)
    } else 0f

    Column(
        modifier = Modifier
            .fillMaxSize()
    ) {
        AppBar(
            text = stringResource(R.string.ai_cleaner),
            navItem = {
                Icon(
                    painter = painterResource(id = R.drawable.ic_back),
                    contentDescription = stringResource(R.string.back),
                    tint = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.bounceClick { navController.popBackStackOnClick() },
                )
            },
            menuItems = {},
        )

        Column(modifier = Modifier.weight(1f)) {
            AiStorageIndicatorCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp)
                    .padding(top = 8.dp, bottom = 12.dp),
                usedPercent = usedPercent,
                usedBytes = totalSizeBytes,
                totalDeviceBytes = totalDeviceBytes,
            )

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentPadding = PaddingValues(top = 6.dp, bottom = 24.dp),
            ) {
                item {
                    AiMediaSection(
                        title = stringResource(R.string.images),
                        count = imageItems.size,
                        totalBytes = imageItems.sumOf { it.sizeInBytes },
                        isLoading = imagesState.isLoading(),
                        onSeeAll = {
                            navController.navigateOnClick(
                                NavRoute.AiMediaSeeAllScreenRoute.createRoute("IMAGE")
                            )
                        },
                    ) {
                        AiImageThumbnailRow(items = imageItems) { path ->
                            navController.navigateOnClick(NavRoute.ImageViewerScreenRoute.createRoute(path))
                        }
                    }
                }
                item { AiSectionDivider() }
                item {
                    AiMediaSection(
                        title = stringResource(R.string.video),
                        count = videoItems.size,
                        totalBytes = videoItems.sumOf { it.sizeInBytes },
                        isLoading = videosState.isLoading(),
                        onSeeAll = {
                            navController.navigateOnClick(
                                NavRoute.AiMediaSeeAllScreenRoute.createRoute("VIDEO")
                            )
                        },
                    ) {
                        AiVideoThumbnailRow(items = videoItems) { path ->
                            navController.navigateOnClick(NavRoute.VideoPlayerScreenRoute.createRoute(path))
                        }
                    }
                }
                item { AiSectionDivider() }
                item {
                    AiMediaSection(
                        title = stringResource(R.string.apk_files),
                        count = apkFiles.size,
                        totalBytes = apkFiles.sumOf { it.sizeKb.toLong() * 1024L },
                        isLoading = apkLoading,
                        onSeeAll = {
                            navController.navigateOnClick(NavRoute.AiApkSeeAllScreenRoute.route)
                        },
                    ) {
                        AiApkThumbnailRow(items = apkFiles)
                    }
                }
                item { AiSectionDivider() }
                item {
                    AiMediaSection(
                        title = stringResource(R.string.large_files),
                        count = largeFileItems.size,
                        totalBytes = largeFileItems.sumOf { it.sizeInBytes },
                        isLoading = largeFilesState.isLoading(),
                        onSeeAll = {
                            navController.navigateOnClick(NavRoute.AiLargeFilesSeeAllScreenRoute.route)
                        },
                    ) {
                        AiLargeFileThumbnailRow(
                            items = largeFileItems,
                            onPlay = { path ->
                                navController.navigateOnClick(NavRoute.VideoPlayerScreenRoute.createRoute(path))
                            },
                            onPreview = { path ->
                                navController.navigateOnClick(NavRoute.ImageViewerScreenRoute.createRoute(path))
                            },
                        )
                    }
                }
            }
        }
    }
}
