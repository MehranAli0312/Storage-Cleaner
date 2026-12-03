package com.phone.cleaner.junk.remover.storage.boost.ui.screens.wacleaner

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import com.phone.cleaner.junk.remover.storage.boost.permission.AppPermission
import com.phone.cleaner.junk.remover.storage.boost.permission.LocalAppPermissionManager
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.NavRoute
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.acceptNavigationClick
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.navigateOnClick
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.popBackStackOnClick
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.wacleaner.components.WaLargestFileRow
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.wacleaner.components.WaMediaTypeGrid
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
    val permissionManager = LocalAppPermissionManager.current
    val permissionUiState by permissionManager.uiState.collectAsStateWithLifecycle()
    val hasAudioAccess = permissionUiState.isGranted(AppPermission.AudioAccess)

    LaunchedEffect(Unit) {
        vm.loadImages(context)
        vm.loadVideos(context)
    }

    LaunchedEffect(hasAudioAccess) {
        vm.loadAudios(context)
    }

    val imagesState by vm.imagesState.collectAsStateWithLifecycle()
    val videosState by vm.videosState.collectAsStateWithLifecycle()
    val audiosState by vm.audiosState.collectAsStateWithLifecycle()

    val groups = listOf(
        WaMediaGroup(WhatsAppMediaType.IMAGE, imagesState.allItems(), imagesState.isLoading()),
        WaMediaGroup(WhatsAppMediaType.VIDEO, videosState.allItems(), videosState.isLoading()),
        WaMediaGroup(WhatsAppMediaType.AUDIO, audiosState.allItems(), audiosState.isLoading()),
    )
    val isLoading = groups.any { it.isLoading }
    val largestFiles = remember(groups) {
        groups.flatMap { it.items }.sortedByDescending { it.sizeInBytes }.take(LARGEST_FILE_COUNT)
    }

    fun openType(type: WhatsAppMediaType) {
        val route = when (type) {
            WhatsAppMediaType.IMAGE, WhatsAppMediaType.VIDEO -> NavRoute.WASeeAllScreenRoute.createRoute(type.name)
            WhatsAppMediaType.AUDIO -> NavRoute.WAAudioSeeAllScreenRoute.route
        }
        if (navController.acceptNavigationClick()) {
            permissionManager.requestForRoute(
                route = route,
                onBlocked = { permissionManager.openPermissionSettings(context) },
            ) {
                navController.navigate(route)
            }
        }
    }

    fun openEntity(entity: WhatsAppMediaEntity) {
        when (entity.mediaType) {
            WhatsAppMediaType.IMAGE ->
                navController.navigateOnClick(NavRoute.ImageViewerScreenRoute.createRoute(entity.path))

            WhatsAppMediaType.VIDEO, WhatsAppMediaType.AUDIO ->
                navController.navigateOnClick(NavRoute.VideoPlayerScreenRoute.createRoute(entity.path))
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
            contentPadding = PaddingValues(start = 8.dp, top = 20.dp, end = 8.dp, bottom = 8.dp),
        ) {
            item(key = "wa_types") {
                WaMediaTypeGrid(
                    groups = groups,
                    onOpen = ::openType,
                    modifier = Modifier.padding(horizontal = 8.dp),
                )
            }

            if (!isLoading && largestFiles.isNotEmpty()) {
                item(key = "wa_largest") {
                    SectionTitle(
                        title = stringResource(R.string.wa_largest_files),
                        trailing = stringResource(R.string.wa_tap_to_preview),
                        modifier = Modifier.padding(start = 8.dp, end = 8.dp, top = 12.dp),
                    )
                }
                items(
                    items = largestFiles,
                    key = { "wa_largest_${it.mediaType}_${it.path}" },
                ) { entity ->
                    WaLargestFileRow(entity = entity, onClick = { openEntity(entity) })
                }
            }
        }
    }
}
