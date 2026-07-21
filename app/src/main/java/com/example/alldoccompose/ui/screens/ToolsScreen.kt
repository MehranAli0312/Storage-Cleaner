package com.example.alldoccompose.ui.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.example.alldoccompose.R
import com.example.alldoccompose.permission.LocalAppPermissionManager
import com.example.alldoccompose.ui.common.AppBar
import com.example.alldoccompose.ui.common.card.FeatureCardGrid
import com.example.alldoccompose.ui.models.featureCardList
import com.example.alldoccompose.util.SmartCleaningButtonHalfHeight

@Composable
fun ToolsScreen(
    navController: NavHostController,
) {

    val permissionManager = LocalAppPermissionManager.current

    Column(modifier = Modifier.fillMaxSize()) {
        AppBar(text = stringResource(R.string.item_tool))
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = stringResource(R.string.item_tool),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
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
