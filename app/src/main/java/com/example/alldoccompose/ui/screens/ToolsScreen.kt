package com.example.alldoccompose.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.example.alldoccompose.R
import com.example.alldoccompose.permission.LocalAppPermissionManager
import com.example.alldoccompose.ui.common.AppBar
import com.example.alldoccompose.ui.common.LottieView
import com.example.alldoccompose.ui.common.bounceClick
import com.example.alldoccompose.ui.common.card.FeatureCardGrid
import com.example.alldoccompose.ui.graph.NavRoute
import com.example.alldoccompose.ui.models.featureCardList
import com.example.alldoccompose.util.SmartCleaningButtonHalfHeight

@Composable
fun ToolsScreen(
    navController: NavHostController,
) {

    val permissionManager = LocalAppPermissionManager.current

    Column(modifier = Modifier.fillMaxSize()) {
        AppBar(
            text = stringResource(R.string.item_tool),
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

        FeatureCardGrid(
            items = featureCardList,
            modifier = Modifier
                .weight(1f)
                .padding(top = SmartCleaningButtonHalfHeight + 15.dp),
            onItemClick = { item ->
                if (item.route.isNotEmpty()) {
                    permissionManager.runWithRoute(item.route) {
                        navController.navigate(item.route)
                    }
                }
            },
        )
    }
}
