package com.example.alldoccompose.ui.screens.compress

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.example.alldoccompose.R
import com.example.alldoccompose.ui.common.AppBar
import com.example.alldoccompose.ui.common.CardBlock
import com.example.alldoccompose.ui.common.LottieView
import com.example.alldoccompose.ui.common.bounceClick
import com.example.alldoccompose.ui.graph.NavRoute
import com.example.alldoccompose.ui.screens.compress.components.CompressDashboardContent
import com.example.alldoccompose.ui.vm.PhotoCompressViewModel

@Composable
fun CompressDashboardScreen(
    navController: NavHostController,
    vm: PhotoCompressViewModel,
) {

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
    ) {
        AppBar(
            text = stringResource(R.string.compressor),
            mContainerColor = Color.Transparent,
            navItem = { },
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

        CardBlock(
            modifier = Modifier
                .fillMaxWidth()
                .wrapContentSize()
                .padding(15.dp)
                .bounceClick {
                    navController.navigate(NavRoute.VideosCompressScreenRoute.route)
                }) {
            CompressDashboardContent(ContentModel(stringResource(R.string.video_compressor))) {
                navController.navigate(NavRoute.VideosCompressScreenRoute.route)
            }
        }

        CardBlock(
            modifier = Modifier
                .fillMaxWidth()
                .wrapContentSize()
                .padding(15.dp)
                .bounceClick {
                    navController.navigate(NavRoute.PhotoCompressScreenRoute.route)
                }) {
            CompressDashboardContent(ContentModel(stringResource(R.string.photo_compressor))) {
                navController.navigate(NavRoute.VideosCompressScreenRoute.route)
            }
        }

    }
}