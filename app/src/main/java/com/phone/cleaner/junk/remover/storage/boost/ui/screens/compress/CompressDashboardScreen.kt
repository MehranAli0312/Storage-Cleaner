package com.phone.cleaner.junk.remover.storage.boost.ui.screens.compress

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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
import com.phone.cleaner.junk.remover.storage.boost.ui.common.bounceClick
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.NavRoute
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.acceptNavigationClick
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.compress.components.CompressDashboardContent
import com.phone.cleaner.junk.remover.storage.boost.ui.vm.PhotoCompressViewModel
import com.phone.cleaner.junk.remover.storage.boost.ui.vm.VideoCompressViewModel

@Composable
fun CompressDashboardScreen(
    navController: NavHostController,
    photoVm: PhotoCompressViewModel,
    videoVm: VideoCompressViewModel,
) {
    val permissionManager = LocalAppPermissionManager.current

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

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 30.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            CompressDashboardContent(
                contentModel = ContentModel(
                    title = stringResource(R.string.video_compressor),
                    kind = CompressDashboardKind.Videos,
                ),
                viewModel = videoVm,
                onClick = {
                    if (navController.acceptNavigationClick()) {
                        permissionManager.runWithRoute(NavRoute.VideosCompressScreenRoute.route) {
                            navController.navigate(NavRoute.VideosCompressScreenRoute.route)
                        }
                    }
                },
            )

            CompressDashboardContent(
                contentModel = ContentModel(
                    title = stringResource(R.string.photo_compressor),
                    kind = CompressDashboardKind.Photos,
                ),
                viewModel = photoVm,
                onClick = {
                    if (navController.acceptNavigationClick()) {
                        permissionManager.runWithRoute(NavRoute.PhotoCompressScreenRoute.route) {
                            navController.navigate(NavRoute.PhotoCompressScreenRoute.route)
                        }
                    }
                },
            )
        }
    }
}
