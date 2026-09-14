package com.phone.cleaner.junk.remover.storage.boost.ui.screens.battery

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner
import androidx.navigation.NavHostController
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.ui.common.AnimatedButton
import com.phone.cleaner.junk.remover.storage.boost.ui.common.AppBar
import com.phone.cleaner.junk.remover.storage.boost.ui.common.bounceClick
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.NavRoute
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.acceptNavigationClick
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.popBackStackOnClick
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.battery.components.BatteryCompletePhase
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.battery.components.BatteryOptimizingPhase
import com.phone.cleaner.junk.remover.storage.boost.ui.vm.BatteryViewModel
import org.koin.androidx.compose.koinViewModel

@Composable
fun BatteryInfoScreen(
    navController: NavHostController,
) {
    val parentEntry = remember(navController.currentBackStackEntry) {
        runCatching {
            navController.getBackStackEntry(NavRoute.BatteryManagerScreenRoute.route)
        }.getOrNull()
    }
    val storeOwner: ViewModelStoreOwner =
        parentEntry ?: checkNotNull(LocalViewModelStoreOwner.current)
    val viewModel: BatteryViewModel = koinViewModel(viewModelStoreOwner = storeOwner)

    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.startOptimizationIfNeeded()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
    ) {
        AppBar(
            text = if (state.isOptimizationComplete) {
                ""
            } else {
                stringResource(R.string.tool_battery_manager)
            },
            navItem = {
                Icon(
                    painter = painterResource(R.drawable.ic_back),
                    contentDescription = stringResource(R.string.back),
                    tint = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.bounceClick { navController.popBackStackOnClick() },
                )
            },
            menuItems = null,
        )

        AnimatedContent(
            targetState = state.isOptimizationComplete,
            modifier = Modifier.weight(1f),
            transitionSpec = {
                (fadeIn() + slideInVertically { it / 8 }) togetherWith fadeOut()
            },
            label = "battery_info_phase",
        ) { complete ->
            if (complete) {
                BatteryCompletePhase(
                    state = state,
                    modifier = Modifier.fillMaxSize(),
                )
            } else {
                BatteryOptimizingPhase(
                    state = state,
                    modifier = Modifier.fillMaxSize(),
                )
            }
        }

        AnimatedVisibility(
            visible = state.isOptimizationComplete,
            enter = slideInVertically { it },
        ) {
            Column {
                AnimatedButton(
                    onClick = {
                        if (navController.acceptNavigationClick()) {
                            navController.popBackStack(
                                route = NavRoute.BatteryManagerScreenRoute.route,
                                inclusive = true,
                            )
                        }
                    },
                ) {
                    Text(
                        text = stringResource(R.string.done),
                        style = MaterialTheme.typography.titleMedium.copy(
                            color = Color.White,
                            fontWeight = FontWeight.SemiBold,
                        ),
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}
