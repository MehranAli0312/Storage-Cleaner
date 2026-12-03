package com.phone.cleaner.junk.remover.storage.boost.ui.screens.tools

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.analytics.AppAnalytics
import com.phone.cleaner.junk.remover.storage.boost.permission.LocalAppPermissionManager
import com.phone.cleaner.junk.remover.storage.boost.ui.common.AppBarMixTitle
import com.phone.cleaner.junk.remover.storage.boost.ui.common.bounceClick
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.NavRoute
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.acceptNavigationClick
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.navigateOnClick
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.tools.components.ToolWideCard
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.tools.model.toolMenuItems

@Composable
fun ToolsScreen(
    navController: NavHostController,
) {
    val permissionManager = LocalAppPermissionManager.current

    fun openFeature(route: String, featureName: String) {
        if (route.isNotEmpty() && navController.acceptNavigationClick()) {
            AppAnalytics.feature(featureName)
            permissionManager.requestForRoute(route) {
                navController.navigate(route)
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
    ) {
        AppBarMixTitle(
            text = AnnotatedString(stringResource(R.string.item_tool)),
            navItem = {
                Icon(
                    painter = painterResource(R.drawable.ic_menu_drawer),
                    contentDescription = stringResource(R.string.item_settings),
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.bounceClick {
                        navController.navigateOnClick(NavRoute.SettingScreenRoute.route)
                    },
                )
            },
            menuItems = {},
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            items(toolMenuItems, key = { it.route }) { item ->
                ToolWideCard(
                    item = item,
                    onClick = { openFeature(item.route, item.featureName) },
                )
            }
        }
    }
}
