package com.phone.cleaner.junk.remover.storage.boost.ui.screens.compress

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.permission.LocalAppPermissionManager
import com.phone.cleaner.junk.remover.storage.boost.ui.common.AppBarMixTitle
import com.phone.cleaner.junk.remover.storage.boost.ui.common.SectionTitle
import com.phone.cleaner.junk.remover.storage.boost.ui.common.bounceClick
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.NavRoute
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.acceptNavigationClick
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.compress.components.CompressFeatureCard
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.compress.components.CompressSavingsHero
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.compress.components.CompressStepsCard
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.compress.components.rememberCompressDashboardCardState
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.compress.models.CompressDashboardKind
import com.phone.cleaner.junk.remover.storage.boost.ui.vm.PhotoCompressViewModel
import com.phone.cleaner.junk.remover.storage.boost.ui.vm.VideoCompressViewModel

@Composable
fun CompressDashboardScreen(
    navController: NavHostController,
    photoVm: PhotoCompressViewModel,
    videoVm: VideoCompressViewModel,
) {
    val permissionManager = LocalAppPermissionManager.current
    val videoState = rememberCompressDashboardCardState(CompressDashboardKind.Videos, videoVm)
    val photoState = rememberCompressDashboardCardState(CompressDashboardKind.Photos, photoVm)

    fun open(route: String) {
        if (navController.acceptNavigationClick()) {
            permissionManager.runWithRoute(route) {
                navController.navigate(route)
            }
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        AppBarMixTitle(
            text = AnnotatedString(stringResource(R.string.compressor)),
            subTitle = stringResource(R.string.compress_subtitle),
            navItem = {
                Icon(
                    painter = painterResource(R.drawable.ic_menu_drawer),
                    contentDescription = stringResource(R.string.item_settings),
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.bounceClick {
                        navController.navigate(NavRoute.SettingScreenRoute.route)
                    },
                )
            },
            menuItems = {},
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item(key = "compress_hero") {
                CompressSavingsHero(cardStates = listOf(videoState, photoState))
            }
            item(key = "compress_choose_title") {
                SectionTitle(title = stringResource(R.string.compress_choose_title))
            }
            item(key = "compress_videos") {
                CompressFeatureCard(
                    kind = CompressDashboardKind.Videos,
                    state = videoState,
                    onClick = { open(NavRoute.VideosCompressScreenRoute.route) },
                )
            }
            item(key = "compress_photos") {
                CompressFeatureCard(
                    kind = CompressDashboardKind.Photos,
                    state = photoState,
                    onClick = { open(NavRoute.PhotoCompressScreenRoute.route) },
                )
            }
            item(key = "compress_steps_title") {
                SectionTitle(title = stringResource(R.string.compress_how_it_works))
            }
            item(key = "compress_steps") {
                CompressStepsCard()
            }
        }
    }
}
