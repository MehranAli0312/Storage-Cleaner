package com.example.alldoccompose.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.example.alldoccompose.R
import com.example.alldoccompose.permission.LocalAppPermissionManager
import com.example.alldoccompose.ui.animation.staggeredEnter
import com.example.alldoccompose.ui.common.AppBar
import com.example.alldoccompose.ui.common.LottieView
import com.example.alldoccompose.ui.common.bounceClick
import com.example.alldoccompose.ui.graph.NavRoute
import com.example.alldoccompose.ui.models.ToolItem
import com.example.alldoccompose.ui.models.toolItems


@Composable
fun ToolsScreen(navController: NavHostController) {
    val permissionManager = LocalAppPermissionManager.current

    Column(modifier = Modifier.fillMaxSize()) {

        AppBar(
            text = stringResource(R.string.app_name),
            navItem = null,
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

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(10.dp),
        ) {
            itemsIndexed(toolItems) { index, item ->

                ToolCell(
                    tool = item,
                    modifier = Modifier
                        .fillMaxWidth()
                        .staggeredEnter(index = index),
                    onClick = {
                        if (item.route.isNotEmpty()) {
                            permissionManager.runWithRoute(item.route) {
                                navController.navigate(item.route)
                            }
                        }
                    },
                )
            }
        }
    }
}

@Composable
private fun ToolCell(
    tool: ToolItem,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    Column(
        modifier = modifier
            .bounceClick(onClick = onClick)
            .padding(vertical = 20.dp, horizontal = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        Image(
            painter = painterResource(tool.icon),
            contentDescription = null
        )
        Text(
            text = stringResource(tool.label),
            style = MaterialTheme.typography.bodySmall.copy(
                fontWeight = FontWeight.Medium,
                fontSize = 13.sp,
                textAlign = TextAlign.Center,
            ),
            maxLines = 2,
        )
    }
}
