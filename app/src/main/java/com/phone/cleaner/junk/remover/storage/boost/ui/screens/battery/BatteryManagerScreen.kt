package com.phone.cleaner.junk.remover.storage.boost.ui.screens.battery

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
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
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.domain.models.BatteryOptimizeStep
import com.phone.cleaner.junk.remover.storage.boost.ui.common.AppBar
import com.phone.cleaner.junk.remover.storage.boost.ui.common.SelectAllAction
import com.phone.cleaner.junk.remover.storage.boost.ui.common.bounceClick
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.NavRoute
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.acceptNavigationClick
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.popBackStackOnClick
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.battery.components.BatteryOptimizeButton
import com.phone.cleaner.junk.remover.storage.boost.ui.common.SectionTitle
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.battery.components.BatterySelectableStepsCard
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.battery.components.BatteryStatGrid
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.battery.components.BatteryStatusHero
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.battery.components.BatteryTipsCard
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.battery.models.detailStats
import com.phone.cleaner.junk.remover.storage.boost.ui.vm.BatteryViewModel
import org.koin.androidx.compose.koinViewModel

@Composable
fun BatteryManagerScreen(
    navController: NavHostController,
    viewModel: BatteryViewModel = koinViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val allStepsSelected = state.selectedSteps.size == BatteryOptimizeStep.ordered.size

    Column(
        modifier = Modifier.fillMaxSize(),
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
                SelectAllAction(
                    allSelected = allStepsSelected,
                    onToggle = {
                        if (allStepsSelected) viewModel.clearStepSelection() else viewModel.selectAllSteps()
                    },
                )
            },
        )

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item(key = "battery_hero") {
                BatteryStatusHero(state = state)
            }

            item(key = "battery_details") {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionTitle(title = stringResource(R.string.battery_details_title))
                    BatteryStatGrid(items = state.detailStats())
                }
            }

            item(key = "battery_steps") {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionTitle(
                        title = stringResource(R.string.battery_select_steps),
                        trailing = stringResource(
                            R.string.battery_selected_count,
                            state.selectedSteps.size,
                            BatteryOptimizeStep.ordered.size,
                        ),
                    )
                    BatterySelectableStepsCard(
                        steps = BatteryOptimizeStep.ordered,
                        selected = state.selectedSteps,
                        onToggle = viewModel::toggleStep,
                    )
                }
            }

            item(key = "battery_tips") {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionTitle(title = stringResource(R.string.battery_tips_title))
                    BatteryTipsCard(tips = state.tips)
                }
            }
        }

        BatteryOptimizeButton(
            selectedCount = state.selectedSteps.size,
            enabled = state.hasSelectedSteps,
            onClick = {
                if (state.hasSelectedSteps && navController.acceptNavigationClick()) {
                    viewModel.prepareForOptimization()
                    navController.navigate(NavRoute.BatteryInfoScreenRoute.route)
                }
            },
        )

        Spacer(modifier = Modifier.height(20.dp))
    }
}
