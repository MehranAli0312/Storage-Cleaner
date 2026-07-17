package com.example.alldoccompose.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.example.alldoccompose.R
import com.example.alldoccompose.ui.common.AppBar
import com.example.alldoccompose.ui.common.LottieView
import com.example.alldoccompose.ui.common.bounceClick
import com.example.alldoccompose.ui.graph.NavRoute
import com.example.alldoccompose.ui.models.successItems
import com.example.alldoccompose.ui.screens.components.CleanerCard
import com.example.alldoccompose.ui.theme.AppTheme

@Composable
fun MoreFeatureSuccessScreen(
    navController: NavHostController,
    callerRoute: String,
) {
    val splashColors = AppTheme.extendedColors

    val filteredSuccessItems = remember(callerRoute) {
        successItems.filter { it.route != callerRoute }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        splashColors.splashGradientTop,
                        splashColors.splashGradientBottom,
                    ),
                ),
            )
            .navigationBarsPadding(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        AppBar(
            text = "",
            mContainerColor = Color.Transparent,
            navItem = {
                Icon(
                    painter = painterResource(R.drawable.ic_back),
                    contentDescription = stringResource(R.string.back),
                    tint = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.bounceClick {
                        navController.popBackStack(
                            route = NavRoute.HomeScreenRoute.route,
                            inclusive = false,
                        )
                    },
                )
            },
            menuItems = null,
        )

        LottieView(
            animationRes = R.raw.cleaner_success,
            modifier = Modifier.size(200.dp),
        )

        Spacer(modifier = Modifier.height(20.dp))

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            items(filteredSuccessItems) { item ->
                CleanerCard(item = item) {
                    navController.navigate(item.route) {
                        popUpTo(NavRoute.MoreFeatureSuccessScreenRoute.route) { inclusive = true }
                    }
                }
            }
        }
    }
}
