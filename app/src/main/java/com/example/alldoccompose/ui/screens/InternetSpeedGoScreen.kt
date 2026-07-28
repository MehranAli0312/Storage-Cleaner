package com.example.alldoccompose.ui.screens

import android.annotation.SuppressLint
import android.content.Intent
import android.provider.Settings
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.example.alldoccompose.R
import com.example.alldoccompose.ui.common.AnimatedButton
import com.example.alldoccompose.ui.common.AppBar
import com.example.alldoccompose.ui.common.LottieView
import com.example.alldoccompose.ui.common.bounceClick
import com.example.alldoccompose.ui.graph.NavRoute
import com.example.alldoccompose.ui.theme.brandGradientBackground
import com.example.alldoccompose.ui.screens.states.InternetSpeedUiEvent
import com.example.alldoccompose.ui.vm.InternetSpeedGoViewModel
import com.example.common.showToast
import org.koin.compose.viewmodel.koinViewModel

@SuppressLint("LocalContextGetResourceValueCall")
@Composable
fun InternetSpeedGoScreen(
    navController: NavHostController,
    viewModel: InternetSpeedGoViewModel = koinViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val isReady = state.isConnected && !state.isCheckingConnection
    val showConnectButton = !state.isConnected && !state.isCheckingConnection

    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            when (event) {
                is InternetSpeedUiEvent.ShowToast -> {
                    context.showToast(context.getString(event.messageRes))
                }

                InternetSpeedUiEvent.NavigateToTest -> {
                    navController.navigate(NavRoute.InternetSpeedTestScreenRoute.route) {
                        popUpTo(NavRoute.InternetSpeedGoScreenRoute.route) {
                            inclusive = true
                        }
                    }
                }
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .navigationBarsPadding(),
    ) {
        AppBar(
            text = stringResource(R.string.tool_internet_speed),
            mContainerColor = Color.Transparent,
            navItem = {
                Icon(
                    painter = painterResource(R.drawable.ic_back),
                    contentDescription = stringResource(R.string.back),
                    tint = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.bounceClick { navController.popBackStack() },
                )
            },
            menuItems = null,
        )

        Column(
            modifier = Modifier.weight(1f),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(Modifier.height(30.dp))

            GoAnimation(
                modifier = Modifier.fillMaxWidth(),
                isAnimationEnabled = isReady,
                onGoClick = viewModel::onGoClicked,
            )

            Text(
                text = when {
                    state.isCheckingConnection -> stringResource(R.string.speed_test_checking_connection)
                    state.isConnected -> stringResource(R.string.you_are_connected_to_the_internet)
                    else -> stringResource(R.string.no_internet_connection)
                },
                style = MaterialTheme.typography.labelLarge.copy(
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 12.dp),
            )

            AnimatedVisibility(
                visible = showConnectButton,
                enter = fadeIn() + slideInVertically { it / 2 },
                exit = fadeOut() + slideOutVertically { it / 2 },
            ) {
                AnimatedButton(
                    cornerRadius = 12.dp,
                    onClick = {
                        context.startActivity(Intent(Settings.ACTION_WIFI_SETTINGS))
                    },
                ) {
                    Text(
                        text = stringResource(R.string.connect_to_internet),
                        style = MaterialTheme.typography.titleMedium.copy(
                            color = Color.White,
                            fontWeight = FontWeight.SemiBold,
                        ),
                    )
                }
            }

            Spacer(Modifier.weight(1f))
        }
    }
}

@Composable
private fun GoAnimation(
    isAnimationEnabled: Boolean,
    onGoClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val infiniteTransition = rememberInfiniteTransition(label = "goPulse")
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = if (isAnimationEnabled) 1f else 0.35f,
        targetValue = if (isAnimationEnabled) 0.75f else 0.35f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "pulseAlpha",
    )

    Box(
        modifier = modifier.then(
            if (isAnimationEnabled) {
                Modifier.bounceClick(onClick = onGoClick)
            } else {
                Modifier
            },
        ),
        contentAlignment = Alignment.Center,
    ) {
        LottieView(
            animationRes = R.raw.internet_loading,
            modifier = Modifier
                .size(250.dp)
                .alpha(if (isAnimationEnabled) 1f else 0.35f),
        )

        Column(
            modifier = Modifier
                .size(90.dp)
                .alpha(if (isAnimationEnabled) pulseAlpha else 0.5f)
                .clip(CircleShape)
                .brandGradientBackground(CircleShape)
                .then(
                    if (isAnimationEnabled) {
                        Modifier.bounceClick(onClick = onGoClick)
                    } else {
                        Modifier
                    },
                ),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Text(
                text = stringResource(R.string.go),
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 18.sp,
                    color = Color.White,
                ),
            )
        }
    }
}
