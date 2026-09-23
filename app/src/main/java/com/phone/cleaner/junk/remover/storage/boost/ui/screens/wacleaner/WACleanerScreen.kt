package com.phone.cleaner.junk.remover.storage.boost.ui.screens.wacleaner

import android.os.Environment
import android.os.StatFs
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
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
import com.phone.cleaner.junk.remover.storage.boost.domain.models.WhatsAppMediaEntity
import com.phone.cleaner.junk.remover.storage.boost.ui.common.AppBar
import com.phone.cleaner.junk.remover.storage.boost.ui.common.SectionTitle
import com.phone.cleaner.junk.remover.storage.boost.ui.common.bounceClick
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.NavRoute
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.navigateOnClick
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.popBackStackOnClick
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.wacleaner.components.WaLargestFilesCard
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.wacleaner.components.WaMediaTypeGrid
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.wacleaner.components.WaStorageHero
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.wacleaner.data.allItems
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.wacleaner.data.isLoading
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.wacleaner.models.WaMediaGroup
import com.phone.cleaner.junk.remover.storage.boost.ui.vm.WhatsAppMediaVM
import com.phone.cleaner.junk.remover.storage.boost.util.WhatsAppMediaType
import org.koin.androidx.compose.koinViewModel

private const val LARGEST_FILE_COUNT = 5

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

    val groups = listOf(
        WaMediaGroup(WhatsAppMediaType.IMAGE, imagesState.allItems(), imagesState.isLoading()),
        WaMediaGroup(WhatsAppMediaType.VIDEO, videosState.allItems(), videosState.isLoading()),
        WaMediaGroup(WhatsAppMediaType.AUDIO, audiosState.allItems(), audiosState.isLoading()),
        WaMediaGroup(WhatsAppMediaType.DOCUMENT, documentsState.allItems(), documentsState.isLoading()),
    )
    val isLoading = groups.any { it.isLoading }
    val largestFiles = remember(groups) {
        groups.flatMap { it.items }.sortedByDescending { it.sizeInBytes }.take(LARGEST_FILE_COUNT)
    }

    val totalDeviceBytes = remember {
        runCatching { StatFs(Environment.getExternalStorageDirectory().path).totalBytes }
            .getOrDefault(0L)
    }

    fun openType(type: WhatsAppMediaType) {
        val route = when (type) {
            WhatsAppMediaType.IMAGE, WhatsAppMediaType.VIDEO -> NavRoute.WASeeAllScreenRoute.createRoute(type.name)
            WhatsAppMediaType.AUDIO -> NavRoute.WAAudioSeeAllScreenRoute.route
            WhatsAppMediaType.DOCUMENT -> NavRoute.WADocSeeAllScreenRoute.route
        }
        navController.navigateOnClick(route)
    }

    fun openEntity(entity: WhatsAppMediaEntity) {
        when (entity.mediaType) {
            WhatsAppMediaType.IMAGE ->
                navController.navigateOnClick(NavRoute.ImageViewerScreenRoute.createRoute(entity.path))

            WhatsAppMediaType.VIDEO, WhatsAppMediaType.AUDIO ->
                navController.navigateOnClick(NavRoute.VideoPlayerScreenRoute.createRoute(entity.path))

            WhatsAppMediaType.DOCUMENT -> openType(WhatsAppMediaType.DOCUMENT)
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        AppBar(
            text = stringResource(R.string.wa_cleaner),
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

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item(key = "wa_hero") {
                WaStorageHero(groups = groups, totalDeviceBytes = totalDeviceBytes)
            }

            item(key = "wa_types") {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionTitle(title = stringResource(R.string.wa_media_types))
                    WaMediaTypeGrid(groups = groups, onOpen = ::openType)
                }
            }

            if (!isLoading && largestFiles.isNotEmpty()) {
                item(key = "wa_largest") {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        SectionTitle(
                            title = stringResource(R.string.wa_largest_files),
                            trailing = stringResource(R.string.wa_tap_to_preview),
                        )
                        WaLargestFilesCard(items = largestFiles, onOpen = ::openEntity)
                    }
                }
            }
        }
    }
}
