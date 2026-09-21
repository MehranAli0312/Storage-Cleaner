package com.phone.cleaner.junk.remover.storage.boost.ui.screens.tools

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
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
import com.phone.cleaner.junk.remover.storage.boost.permission.LocalAppPermissionManager
import com.phone.cleaner.junk.remover.storage.boost.ui.common.AppBarMixTitle
import com.phone.cleaner.junk.remover.storage.boost.ui.common.bounceClick
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.NavRoute
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.acceptNavigationClick
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.navigateOnClick
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.fix.components.FixMyPhoneCard
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.tools.components.ToolMenuCard
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.tools.components.ToolSectionHeader
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.tools.model.toolMenuSections

private const val TOOL_GRID_COLUMNS = 2

@Composable
fun ToolsScreen(
    navController: NavHostController,
) {
    val permissionManager = LocalAppPermissionManager.current

    Column(
        modifier = Modifier
            .fillMaxSize()
    ) {
        AppBarMixTitle(
            text = AnnotatedString(stringResource(R.string.item_tool)),
            subTitle = stringResource(R.string.tools_subtitle),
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

        LazyVerticalGrid(
            columns = GridCells.Fixed(TOOL_GRID_COLUMNS),
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item(
                key = "section_header_fix",
                span = { GridItemSpan(maxLineSpan) },
            ) {
                FixMyPhoneCard(
                    onClick = {
                        val route = NavRoute.FixMyPhoneScreenRoute.route
                        if (navController.acceptNavigationClick()) {
                            permissionManager.runWithRoute(route) {
                                navController.navigate(route)
                            }
                        }
                    },
                )

                Spacer(modifier = Modifier.size(20.dp))
            }
            toolMenuSections.forEach { section ->
                item(
                    key = "section_header_${section.titleRes}",
                    span = { GridItemSpan(maxLineSpan) },
                ) {
                    ToolSectionHeader(titleRes = section.titleRes)
                }

                items(
                    items = section.items,
                    key = { item -> item.route },
                ) { item ->
                    ToolMenuCard(
                        item = item,
                        onClick = {
                            if (item.route.isNotEmpty() && navController.acceptNavigationClick()) {
                                permissionManager.runWithRoute(item.route) {
                                    navController.navigate(item.route)
                                }
                            }
                        },
                    )
                }
            }
        }
    }
}
