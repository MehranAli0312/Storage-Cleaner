package com.example.alldoccompose.ui.screens

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.example.alldoccompose.R
import com.example.alldoccompose.permission.AppPermission
import com.example.alldoccompose.permission.LocalAppPermissionManager
import com.example.alldoccompose.ui.animation.AppAnimation
import com.example.alldoccompose.ui.common.AppBar
import com.example.alldoccompose.ui.common.AppButton
import com.example.alldoccompose.ui.common.LottieView
import com.example.alldoccompose.ui.common.bounceClick
import com.example.alldoccompose.ui.common.card.FeatureCardGrid
import com.example.alldoccompose.ui.graph.NavRoute
import com.example.alldoccompose.ui.models.featureCardList
import com.example.alldoccompose.ui.theme.AppTheme
import com.example.alldoccompose.ui.vm.JunkCleanerViewModel
import com.example.alldoccompose.util.toStorageSizeDisplay
import org.koin.androidx.compose.koinViewModel

private val SmartCleaningButtonHalfHeight = 24.dp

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
                .weight(1f)
                .background(AppTheme.extendedColors.grayBackground),
        ) {
            Box(
                modifier = Modifier.fillMaxWidth(),
            ) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(bottomStart = 20.dp, bottomEnd = 20.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.background,
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                ) {
                    JunkStorageIndicatorHome(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(
                                bottom = SmartCleaningButtonHalfHeight + 5.dp,
                            ),
                        totalSizeBytes = uiState.totalSelectedSizeBytes
                    )
                }

                var isSmartCleaningVisible by remember { mutableStateOf(false) }
                LaunchedEffect(Unit) {
                    isSmartCleaningVisible = true
                }

                val slideOffset by animateDpAsState(
                    targetValue = if (isSmartCleaningVisible) 0.dp else (-400).dp,
                    animationSpec = tween(AppAnimation.TRANSITION_ANIMATION_DURATION_),
                    label = "smartCleaningSlide",
                )
                val buttonAlpha by animateFloatAsState(
                    targetValue = if (isSmartCleaningVisible) 1f else 0f,
                    animationSpec = tween(AppAnimation.TRANSITION_ANIMATION_DURATION_),
                    label = "smartCleaningFade",
                )

                AppButton(
                    text = stringResource(R.string.smart_cleaning),
                    iconRes = R.drawable.ic_rocket,
                    iconContentDescription = stringResource(R.string.smart_cleaning),
                    enabled = isJunkAvailable || !hasAllFilesAccess,
                    onClick = {
                        permissionManager.runWithAllFilesAccess {
                            if (isJunkAvailable) {
                                navController.navigate(NavRoute.JunkCleanerScreenRoute.route)
                            }
                        }
                    },
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .offset(x = slideOffset, y = SmartCleaningButtonHalfHeight)
                        .graphicsLayer { alpha = buttonAlpha }
                        .wrapContentWidth()
                        .shadow(
                            elevation = 8.dp,
                            shape = RoundedCornerShape(16.dp),
                            clip = false,
                        ),
                )
            }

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
}

@Composable
private fun JunkStorageIndicatorHome(
    modifier: Modifier = Modifier,
    totalSizeBytes: Long = 0L,
) {
    val storageDisplay = totalSizeBytes.toStorageSizeDisplay()
    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center,
    ) {

        LottieView(
            animationRes = R.raw.rocket_loop,
            modifier = Modifier.size(200.dp)
        )

        Column(
            modifier = Modifier
                .size(90.dp)
                .background(MaterialTheme.colorScheme.background, CircleShape),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Row(modifier = Modifier.padding(horizontal = 3.dp)) {
                Text(
                    text = storageDisplay.value,
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 18.sp
                    ),
                )
                Text(
                    text = storageDisplay.unit,
                    style = MaterialTheme.typography.labelMedium,
                    modifier = Modifier.align(Alignment.Bottom)
                )
            }
            Text(
                text = stringResource(R.string.junkFiles),
                style = MaterialTheme.typography.labelMedium.copy(
                    color = MaterialTheme.colorScheme.onSurface,
                    fontSize = 10.sp
                ),
            )
        }
    }
}
