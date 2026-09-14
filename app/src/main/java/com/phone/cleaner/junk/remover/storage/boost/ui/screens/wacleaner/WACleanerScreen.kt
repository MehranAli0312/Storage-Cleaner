package com.phone.cleaner.junk.remover.storage.boost.ui.screens.wacleaner

import android.os.Environment
import android.os.StatFs
import androidx.compose.foundation.layout.Arrangement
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
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.wacleaner.components.MediaSection
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.wacleaner.components.StorageIndicatorCard
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.wacleaner.data.allItems
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.wacleaner.data.isLoading
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.wacleaner.data.totalBytes
import com.phone.cleaner.junk.remover.storage.boost.ui.vm.WhatsAppMediaVM
import com.phone.cleaner.junk.remover.storage.boost.util.WhatsAppMediaType
import org.koin.androidx.compose.koinViewModel

@Composable
fun WACleanerScreen(
    navController: NavHostController,
    vm: WhatsAppMediaVM = koinViewModel(),
) {
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        vm.loadImages(context)
        vm.loadVideos(context)
        vm.loadAudios(context)
        vm.loadDocuments(context)
    }

    val imagesState by vm.imagesState.collectAsStateWithLifecycle()
    val videosState by vm.videosState.collectAsStateWithLifecycle()
    val audiosState by vm.audiosState.collectAsStateWithLifecycle()
    val documentsState by vm.documentsState.collectAsStateWithLifecycle()

    val imageItems = imagesState.allItems()
    val videoItems = videosState.allItems()
    val audioItems = audiosState.allItems()
    val documentItems = documentsState.allItems()

    val totalWaSizeBytes = imageItems.totalBytes() + videoItems.totalBytes() +
            audioItems.totalBytes() + documentItems.totalBytes()

    val (totalDeviceBytes, _) = remember {
        runCatching {
            val stat = StatFs(Environment.getExternalStorageDirectory().path)
            stat.totalBytes to stat.availableBytes
        }.getOrDefault(128L * 1024 * 1024 * 1024 to 64L * 1024 * 1024 * 1024)
    }

    val waPercent = if (totalDeviceBytes > 0) {
        ((totalWaSizeBytes.toFloat() / totalDeviceBytes.toFloat()) * 100f).coerceIn(0f, 100f)
    } else 0f

    Column(
        modifier = Modifier
            .fillMaxSize()
    ) {
        AppBar(
            text = stringResource(R.string.wa_cleaner),
            navItem = {
                Icon(
                    painter = painterResource(id = R.drawable.ic_back),
                    contentDescription = stringResource(R.string.back),
                    tint = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.bounceClick {
                        navController.popBackStackOnClick()
                    }
                )
            },
            menuItems = {},
        )

        Column(
            modifier = Modifier
                .weight(1f),
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 20.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp),
            ) {
                item(key = "wa_storage_card") {
                    StorageIndicatorCard(
                        modifier = Modifier.fillMaxWidth(),
                        waPercent = waPercent,
                        waUsedBytes = totalWaSizeBytes,
                        totalDeviceBytes = totalDeviceBytes,
                    )
                }

                item {
                    MediaSection(
                        mediaType = WhatsAppMediaType.IMAGE,
                        title = stringResource(R.string.images),
                        items = imageItems,
                        isLoading = imagesState.isLoading(),
                        onSeeAll = {
                            navController.navigateOnClick(
                                NavRoute.WASeeAllScreenRoute.createRoute(WhatsAppMediaType.IMAGE.name)
                            )
                        },
                        onPlay = { path ->
                            navController.navigateOnClick(NavRoute.VideoPlayerScreenRoute.createRoute(path))
                        },
                        onPreview = { path ->
                            navController.navigateOnClick(NavRoute.ImageViewerScreenRoute.createRoute(path))
                        }
                    )
                }
                item {
                    MediaSection(
                        mediaType = WhatsAppMediaType.VIDEO,
                        title = stringResource(R.string.video),
                        items = videoItems,
                        isLoading = videosState.isLoading(),
                        onSeeAll = {
                            navController.navigateOnClick(
                                NavRoute.WASeeAllScreenRoute.createRoute(WhatsAppMediaType.VIDEO.name)
                            )
                        },
                        onPlay = { path ->
                            navController.navigateOnClick(NavRoute.VideoPlayerScreenRoute.createRoute(path))
                        }
                    )
                }
                item {
                    MediaSection(
                        mediaType = WhatsAppMediaType.AUDIO,
                        title = stringResource(R.string.audio),
                        items = audioItems,
                        isLoading = audiosState.isLoading(),
                        onSeeAll = {
                            navController.navigateOnClick(NavRoute.WAAudioSeeAllScreenRoute.route)
                        },
                        onPlay = { path ->
                            navController.navigateOnClick(NavRoute.VideoPlayerScreenRoute.createRoute(path))
                        }
                    )
                }
                item {
                    MediaSection(
                        mediaType = WhatsAppMediaType.DOCUMENT,
                        title = stringResource(R.string.files),
                        items = documentItems,
                        isLoading = documentsState.isLoading(),
                        onSeeAll = {
                            navController.navigateOnClick(NavRoute.WADocSeeAllScreenRoute.route)
                        },
                        onPlay = { path ->
                            navController.navigateOnClick(NavRoute.VideoPlayerScreenRoute.createRoute(path))
                        }
                    )
                }
            }
        }
    }
}
