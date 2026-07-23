package com.example.alldoccompose.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.example.alldoccompose.R
import com.example.alldoccompose.permission.AppPermission
import com.example.alldoccompose.permission.LocalAppPermissionManager
import com.example.alldoccompose.ui.common.AppBar
import com.example.alldoccompose.ui.common.LottieView
import com.example.alldoccompose.ui.common.bounceClick
import com.example.alldoccompose.ui.graph.NavRoute
import com.example.alldoccompose.ui.screens.components.HomeJunkCard
import com.example.alldoccompose.ui.vm.JunkCleanerViewModel
import org.koin.androidx.compose.koinViewModel


@Composable
fun HomeScreen(
    navController: NavHostController,
    viewModel: JunkCleanerViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val isJunkAvailable = uiState.totalSelectedSizeBytes > 0
    val permissionManager = LocalAppPermissionManager.current
    val permissionUiState by permissionManager.uiState.collectAsStateWithLifecycle()
    val hasAllFilesAccess = permissionUiState.isGranted(AppPermission.AllFilesAccess)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .navigationBarsPadding()
    ) {
        AppBar(
            text = stringResource(R.string.app_name),
            navItem = {
                Icon(
                    painter = painterResource(R.drawable.ic_menu_drawer),
                    contentDescription = stringResource(R.string.item_settings),
                    tint = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.bounceClick {
                        navController.navigate(NavRoute.SettingScreenRoute.route)
                    },
                )
            },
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

        Column(
            modifier = Modifier
                .weight(1f),
        ) {
            HomeJunkCard(
                totalSizeBytes = uiState.totalSelectedSizeBytes
            ) {
                permissionManager.runWithAllFilesAccess {
                    if (isJunkAvailable) {
                        navController.navigate(NavRoute.JunkCleanerScreenRoute.route)
                    }
                }
            }
        }
    }
}
