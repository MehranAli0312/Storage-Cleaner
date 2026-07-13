package com.example.alldoccompose.ui.screens

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.Image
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.example.alldoccompose.R
import com.example.alldoccompose.ui.common.AppBar
import com.example.alldoccompose.ui.common.bounceClick
import com.example.alldoccompose.ui.screens.states.BatteryOptimizeStepStatus
import com.example.alldoccompose.ui.screens.states.BatteryOptimizeStepUi
import com.example.alldoccompose.ui.screens.states.BatteryUiState
import com.example.alldoccompose.ui.theme.AppMainColor
import com.example.alldoccompose.ui.vm.BatteryViewModel
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun BatteryInfoScreen(
    navController: NavHostController,
    viewModel: BatteryViewModel = koinViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.startOptimizationIfNeeded()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .navigationBarsPadding(),
    ) {
        AppBar(
            text = stringResource(R.string.tool_battery_manager),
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
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(Modifier.height(24.dp))

            // steps of completion for showing in ui here.
            BatteryOptimizeStepsSection(
                steps = state.visibleOptimizeSteps,
                isComplete = state.isOptimizationComplete,
            )

            Spacer(Modifier.height(36.dp))

            AnimatedVisibility(
                visible = state.isOptimizationComplete,
                enter = fadeIn() + slideInVertically { it / 4 },
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = stringResource(R.string.battery_information),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp),
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = FontWeight.Medium,
                            fontSize = 15.sp,
                        ),
                    )

                    BatteryInfoGrid(state = state)

                    Spacer(Modifier.height(24.dp))
                }
            }
        }
    }
}

@Composable
private fun BatteryOptimizeStepsSection(
    steps: List<BatteryOptimizeStepUi>,
    isComplete: Boolean,
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        AnimatedVisibility(
            visible = isComplete,
            enter = fadeIn() + slideInVertically { -it / 3 },
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Image(
                    painter = painterResource(R.drawable.ic_battery_success),
                    contentDescription = null,
                    modifier = Modifier.size(110.dp),
                )
                Spacer(Modifier.height(16.dp))
                Text(
                    text = stringResource(R.string.battery_successful),
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 22.sp,
                    ),
                )
                Spacer(Modifier.height(28.dp))
            }
        }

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
}

@Composable
private fun BatteryOptimizeStepRow(stepUi: BatteryOptimizeStepUi) {
    val step = stepUi.step

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp, horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(R.string.battery_step_number, step.number),
            style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = FontWeight.Bold,
                color = AppMainColor,
                fontSize = 13.sp,
            ),
            modifier = Modifier.width(28.dp),
        )

        Image(
            painter = painterResource(step.iconRes),
            contentDescription = null,
            modifier = Modifier.size(44.dp),
        )

        Spacer(Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(step.titleRes),
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                ),
            )
            Text(
                text = stringResource(step.subtitleRes),
                style = MaterialTheme.typography.labelSmall.copy(
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.55f),
                    fontSize = 12.sp,
                ),
            )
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
    }
}

@Composable
private fun BatteryInfoCard(
    modifier: Modifier = Modifier,
    @DrawableRes iconRes: Int,
    value: String,
    @StringRes labelRes: Int,
) {
    Card(
        modifier = modifier.height(140.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Image(
                painter = painterResource(iconRes),
                contentDescription = null,
            )

            Spacer(Modifier.height(12.dp))

            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Normal,
                ),
                textAlign = TextAlign.Center,
                maxLines = 1,
            )

            Spacer(Modifier.height(6.dp))

            Text(
                text = stringResource(labelRes),
                style = MaterialTheme.typography.labelSmall,
                textAlign = TextAlign.Center,
            )
        }
    }
}
