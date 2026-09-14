package com.phone.cleaner.junk.remover.storage.boost.ui.screens.battery

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.domain.models.BatteryOptimizeStep
import com.phone.cleaner.junk.remover.storage.boost.ui.common.AnimatedButton
import com.phone.cleaner.junk.remover.storage.boost.ui.common.AppBar
import com.phone.cleaner.junk.remover.storage.boost.ui.common.SelectAllAction
import com.phone.cleaner.junk.remover.storage.boost.ui.common.bounceClick
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.NavRoute
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.acceptNavigationClick
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.popBackStackOnClick
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.battery.components.BatteryOptimizeSelectableRow
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.battery.components.BatteryStatusHero
import com.phone.cleaner.junk.remover.storage.boost.ui.vm.BatteryViewModel
import org.koin.androidx.compose.koinViewModel

@Composable
fun BatteryManagerScreen(
    navController: NavHostController,
    viewModel: BatteryViewModel = koinViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
    ) {
        AppBar(
            text = stringResource(R.string.tool_battery_manager),
            navItem = {
                Icon(
                    painter = painterResource(R.drawable.ic_back),
                    contentDescription = stringResource(R.string.back),
                    tint = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier
                        .size(32.dp)
                        .bounceClick { navController.popBackStackOnClick() },
                )
            },
            menuItems = {
                val allStepsSelected =
                    state.selectedSteps.size == BatteryOptimizeStep.ordered.size
                SelectAllAction(
                    allSelected = allStepsSelected,
                    onToggle = {
                        if (allStepsSelected) {
                            viewModel.clearStepSelection()
                        } else {
                            viewModel.selectAllSteps()
                        }
                    },
                )
            },
        )

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            item(key = "battery_hero") {
                BatteryStatusHero(state = state)
            }

            item(key = "section_header") {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = stringResource(R.string.battery_select_steps),
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 15.sp,
                    ),
                )
                Text(
                    text = stringResource(R.string.battery_select_steps_desc),
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f),
                    ),
                    modifier = Modifier.padding(top = 2.dp, bottom = 4.dp),
                )
            }

            items(
                items = BatteryOptimizeStep.ordered,
                key = { it.name },
            ) { step ->
                BatteryOptimizeSelectableRow(
                    step = step,
                    checked = step in state.selectedSteps,
                    onToggle = { viewModel.toggleStep(step) },
                )
            }
        }

        AnimatedVisibility(
            visible = true,
            enter = slideInVertically(initialOffsetY = { it }),
            exit = slideOutVertically(targetOffsetY = { it }),
        ) {
            AnimatedButton(
                enabled = state.hasSelectedSteps,
                onClick = {
                    if (!state.hasSelectedSteps) return@AnimatedButton
                    if (navController.acceptNavigationClick()) {
                        viewModel.prepareForOptimization()
                        navController.navigate(NavRoute.BatteryInfoScreenRoute.route)
                    }
                },
            ) {
                Text(
                    text = stringResource(R.string.battery_optimize_now),
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = Color.White,
                        fontWeight = FontWeight.SemiBold,
                    ),
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))
    }
}

