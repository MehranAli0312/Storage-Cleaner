package com.example.alldoccompose.ui.screens

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner
import androidx.navigation.NavHostController
import com.example.alldoccompose.R
import com.example.alldoccompose.ui.common.AnimatedButton
import com.example.alldoccompose.ui.common.AppBar
import com.example.alldoccompose.ui.common.LottieView
import com.example.alldoccompose.ui.common.bounceClick
import com.example.alldoccompose.ui.graph.NavRoute
import com.example.alldoccompose.ui.screens.components.BatteryStatusHero
import com.example.alldoccompose.ui.screens.states.BatteryOptimizeStepStatus
import com.example.alldoccompose.ui.screens.states.BatteryOptimizeStepUi
import com.example.alldoccompose.ui.screens.states.BatteryTip
import com.example.alldoccompose.ui.screens.states.BatteryUiState
import com.example.alldoccompose.ui.theme.AppMainColor
import com.example.alldoccompose.ui.theme.AppTheme
import com.example.alldoccompose.ui.vm.BatteryViewModel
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
    val splashColors = AppTheme.extendedColors

    LaunchedEffect(Unit) {
        viewModel.startOptimizationIfNeeded()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        splashColors.splashGradientTop.copy(alpha = 0.55f),
                        MaterialTheme.colorScheme.background,
                    ),
                ),
            )
            .navigationBarsPadding(),
    ) {
        AppBar(
            text = if (state.isOptimizationComplete) {
                ""
            } else {
                stringResource(R.string.tool_battery_manager)
            },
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
                    cornerRadius = 12.dp,
                    onClick = {
                        navController.popBackStack(
                            route = NavRoute.BatteryManagerScreenRoute.route,
                            inclusive = true,
                        )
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

@Composable
private fun BatteryOptimizingPhase(
    state: BatteryUiState,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(modifier = Modifier.height(4.dp))

        BatteryStatusHero(state = state, compact = true)

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = stringResource(R.string.battery_optimizing),
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 10.dp),
            style = MaterialTheme.typography.bodyMedium.copy(
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.surface,
            ),
        )

        BatteryOptimizeStepsSection(steps = state.visibleOptimizeSteps)

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
private fun BatteryCompletePhase(
    state: BatteryUiState,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // Success block stays at the top — nothing above Lottie except app bar
        LottieView(
            animationRes = R.raw.cleaner_success,
            modifier = Modifier.size(168.dp),
        )

        Text(
            text = stringResource(R.string.battery_successful),
            style = MaterialTheme.typography.titleLarge.copy(
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.surface,
            ),
            textAlign = TextAlign.Center,
        )

        Text(
            text = stringResource(R.string.battery_successful_desc),
            style = MaterialTheme.typography.bodySmall.copy(
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                textAlign = TextAlign.Center,
            ),
            modifier = Modifier.padding(top = 6.dp, start = 24.dp, end = 24.dp),
        )

        Spacer(modifier = Modifier.height(20.dp))

        BatteryStatusHero(state = state, compact = true)

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = stringResource(R.string.battery_information),
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp),
            style = MaterialTheme.typography.bodyMedium.copy(
                fontWeight = FontWeight.SemiBold,
                fontSize = 15.sp,
            ),
        )

        BatteryInfoGrid(state = state)

        Spacer(modifier = Modifier.height(20.dp))

        BatteryTipsSection(tips = state.tips)

        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
private fun BatteryOptimizeStepsSection(
    steps: List<BatteryOptimizeStepUi>,
) {
    if (steps.isEmpty()) return

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        steps.forEach { stepUi ->
            AnimatedVisibility(
                visible = true,
                enter = fadeIn() + slideInVertically { it / 2 },
            ) {
                BatteryOptimizeStepRow(stepUi = stepUi)
            }
        }
    }
}

@Composable
private fun BatteryOptimizeStepRow(stepUi: BatteryOptimizeStepUi) {
    val step = stepUi.step

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(MaterialTheme.colorScheme.secondaryContainer)
            .padding(vertical = 12.dp, horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Image(
            painter = painterResource(step.iconRes),
            contentDescription = null,
            modifier = Modifier.size(40.dp),
        )

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(step.titleRes),
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = MaterialTheme.colorScheme.surface,
                ),
            )
            if (stepUi.status == BatteryOptimizeStepStatus.SKIPPED) {
                Text(
                    text = stringResource(R.string.battery_step_skipped),
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.55f),
                    ),
                )
            }
        }

        when (stepUi.status) {
            BatteryOptimizeStepStatus.RUNNING -> {
                CircularProgressIndicator(
                    modifier = Modifier.size(22.dp),
                    strokeWidth = 2.dp,
                    color = AppMainColor,
                )
            }

            BatteryOptimizeStepStatus.COMPLETED -> {
                Checkbox(
                    checked = true,
                    onCheckedChange = null,
                    checkmarkStroke = Stroke(5f),
                    outlineStroke = Stroke(5f),
                    modifier = Modifier.size(22.dp),
                    colors = CheckboxDefaults.colors(
                        checkmarkColor = Color.White,
                        checkedColor = AppMainColor,
                        disabledCheckedColor = AppMainColor,
                        disabledUncheckedColor = MaterialTheme.colorScheme.outline,
                    ),
                )
            }

            BatteryOptimizeStepStatus.SKIPPED -> {
                Text(
                    text = "!",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFF59E0B),
                    ),
                )
            }

            BatteryOptimizeStepStatus.HIDDEN -> Unit
        }
    }
}

@Composable
private fun BatteryInfoGrid(state: BatteryUiState) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            BatteryInfoCard(
                modifier = Modifier.weight(1f),
                iconRes = R.drawable.ic_battery_health,
                value = state.health.ifBlank { "—" },
                labelRes = R.string.battery_health,
            )
            BatteryInfoCard(
                modifier = Modifier.weight(1f),
                iconRes = R.drawable.ic_battery_temp,
                value = state.temperatureLabel,
                labelRes = R.string.battery_temperature,
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            BatteryInfoCard(
                modifier = Modifier.weight(1f),
                iconRes = R.drawable.ic_battery_voltage,
                value = state.voltageLabel,
                labelRes = R.string.battery_voltage,
            )
            BatteryInfoCard(
                modifier = Modifier.weight(1f),
                iconRes = R.drawable.ic_battery_capacity,
                value = state.capacityLabel,
                labelRes = R.string.battery_capacity,
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            BatteryInfoCard(
                modifier = Modifier.weight(1f),
                iconRes = R.drawable.ic_battery_health,
                value = state.chargeStatus,
                labelRes = R.string.battery_status,
            )
            BatteryInfoCard(
                modifier = Modifier.weight(1f),
                iconRes = R.drawable.ic_battery_capacity,
                value = state.technology,
                labelRes = R.string.battery_technology,
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            BatteryInfoCard(
                modifier = Modifier.weight(1f),
                iconRes = R.drawable.ic_battery_voltage,
                value = state.powerStatus,
                labelRes = R.string.battery_power,
            )
            BatteryInfoCard(
                modifier = Modifier.weight(1f),
                iconRes = R.drawable.ic_battery_temp,
                value = state.currentLabel,
                labelRes = R.string.battery_current,
            )
        }
    }
}

@Composable
private fun BatteryTipsSection(tips: List<BatteryTip>) {
    if (tips.isEmpty()) return

    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = stringResource(R.string.battery_tips_title),
            modifier = Modifier.padding(bottom = 10.dp),
            style = MaterialTheme.typography.bodyMedium.copy(
                fontWeight = FontWeight.SemiBold,
                fontSize = 15.sp,
            ),
        )

        tips.take(3).forEach { tip ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.secondaryContainer)
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.Top,
            ) {
                Text(
                    text = "•",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = AppMainColor,
                        fontWeight = FontWeight.Bold,
                    ),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(tip.stringRes),
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.75f),
                        fontSize = 12.sp,
                        lineHeight = 16.sp,
                    ),
                )
            }
        }
    }
}

private val BatteryTip.stringRes: Int
    get() = when (this) {
        BatteryTip.LOW_BATTERY -> R.string.battery_tip_low
        BatteryTip.HIGH_TEMPERATURE -> R.string.battery_tip_high_temp
        BatteryTip.LOW_TEMPERATURE -> R.string.battery_tip_low_temp
        BatteryTip.ENABLE_POWER_SAVING -> R.string.battery_tip_power_saving
        BatteryTip.REDUCE_BRIGHTNESS -> R.string.battery_tip_brightness
        BatteryTip.LIMIT_BACKGROUND -> R.string.battery_tip_background
    }

@Composable
private fun BatteryInfoCard(
    modifier: Modifier = Modifier,
    @DrawableRes iconRes: Int,
    value: String,
    @StringRes labelRes: Int,
) {
    Card(
        modifier = modifier.height(112.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer,
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 10.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Image(
                painter = painterResource(iconRes),
                contentDescription = null,
                modifier = Modifier.size(24.dp),
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.surface,
                ),
                textAlign = TextAlign.Center,
                maxLines = 2,
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = stringResource(labelRes),
                style = MaterialTheme.typography.labelSmall.copy(
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.55f),
                ),
                textAlign = TextAlign.Center,
            )
        }
    }
}
