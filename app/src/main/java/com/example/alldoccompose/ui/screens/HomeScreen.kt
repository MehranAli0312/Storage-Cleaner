package com.example.alldoccompose.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.example.alldoccompose.R
import com.example.alldoccompose.ui.common.AppBar
import com.example.alldoccompose.ui.common.bounceClick
import com.example.alldoccompose.ui.graph.NavRoute
import com.example.alldoccompose.ui.theme.AppSecondaryColor

@Composable
fun HomeScreen(navController: NavHostController) {

    Column(modifier = Modifier.fillMaxSize()) {

        AppBar(text = stringResource(R.string.item_home), navItem = {
            Box(
                modifier = Modifier
                    .background(
                        AppSecondaryColor, shape = CircleShape
                    )
                    .padding(5.dp)
                    .bounceClick {
                        navController.navigate(NavRoute.SettingScreenRoute.route)
                    }) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_home_setting),
                    contentDescription = "",
                    tint = MaterialTheme.colorScheme.surface
                )
            }
        }, menuItems = {
            Box(
                modifier = Modifier
                    .background(
                        AppSecondaryColor, shape = CircleShape
                    )
                    .padding(5.dp)
                    .bounceClick {
                        navController.navigate(NavRoute.UpgradeScreenRoute.route)
                    }) {
                Image(
                    painter = painterResource(id = R.drawable.ic_pro),
                    contentDescription = "",
                )
            }

        })


        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
        ) {
            Button(onClick = {
                navController.navigate(NavRoute.BatteryInfoScreen.route)
            }) {
                Text("Battery")
            }
        }


    }
}