package com.example.alldoccompose.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.example.alldoccompose.R
import com.example.alldoccompose.ui.common.AppBar
import com.example.alldoccompose.ui.common.bounceClick
import com.example.alldoccompose.ui.theme.AppSecondaryColor
import com.example.alldoccompose.ui.vm.BatteryViewModel
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun BatteryInfoScreen(navController: NavHostController, viewModel: BatteryViewModel = koinViewModel()) {
    Column(modifier = Modifier.fillMaxSize()) {


        val state by viewModel
            .uiState
            .collectAsStateWithLifecycle()


        AppBar(text = stringResource(R.string.item_battery), navItem = {
            Box(
                modifier = Modifier
                    .background(
                        AppSecondaryColor, shape = CircleShape
                    )
                    .padding(5.dp)
                    .bounceClick {
                        navController.popBackStack()
                    }) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_home_setting),
                    contentDescription = "",
                    tint = MaterialTheme.colorScheme.surface
                )
            }
        }, menuItems = {})


        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
        ) {

            Text(
                text =
                    "Battery: ${state.level}%"
            )

            Spacer(
                modifier =
                    Modifier.height(8.dp)
            )

            Text(
                text =
                    "Health: ${state.health}"
            )

            Spacer(
                modifier =
                    Modifier.height(8.dp)
            )

            Text(
                text =
                    "Power Status: ${state.powerStatus}"
            )

            Spacer(
                modifier =
                    Modifier.height(8.dp)
            )

            Text(
                text =
                    "Temperature: ${state.temperature} °C"
            )

            Spacer(
                modifier =
                    Modifier.height(8.dp)
            )

            Text(
                text =
                    "Voltage: ${state.voltage}"
            )

            Spacer(
                modifier =
                    Modifier.height(8.dp)
            )

            Text(
                text =
                    "Capacity: ${state.capacity} mAh"
            )


        }


    }

}