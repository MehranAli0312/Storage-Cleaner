package com.phone.cleaner.junk.remover.storage.boost.ui.screens.tools

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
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
import com.phone.cleaner.junk.remover.storage.boost.ads.rememberInnerInterstitial
import com.phone.cleaner.junk.remover.storage.boost.analytics.AppAnalytics
import com.phone.cleaner.junk.remover.storage.boost.permission.LocalAppPermissionManager
import com.phone.cleaner.junk.remover.storage.boost.ui.common.AppBarMixTitle
import com.phone.cleaner.junk.remover.storage.boost.ui.common.bounceClick
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.NavRoute
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.acceptNavigationClick
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.navigateOnClick
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.fix.components.FixMyPhoneCard
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.tools.components.ToolMenuRowContent
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.tools.components.ToolSectionHeader
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.tools.model.toRows
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.tools.model.toolMenuSections

private const val FIX_MY_PHONE_FEATURE = "fix_my_phone"

@Composable
fun ToolsScreen(
    navController: NavHostController,
) {
    val permissionManager = LocalAppPermissionManager.current
    val innerInterstitial = rememberInnerInterstitial()

    fun openFeature(route: String, featureName: String) {
        if (route.isNotEmpty() && navController.acceptNavigationClick()) {
            AppAnalytics.feature(featureName)
            permissionManager.runWithRoute(route) {
                innerInterstitial.showThen { navController.navigate(route) }
            }
        }
    }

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

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        ) {
            item(key = "fix_my_phone") {
                FixMyPhoneCard(
                    modifier = Modifier.padding(bottom = 16.dp),
                    onClick = {
                        openFeature(NavRoute.FixMyPhoneScreenRoute.route, FIX_MY_PHONE_FEATURE)
                    },
                )
            }
            toolMenuSections.forEach { section ->
                val rows = section.toRows()
                item(key = "section_header_${section.titleRes}") {
                    ToolSectionHeader(titleRes = section.titleRes)
                }
                itemsIndexed(
                    items = rows,
                    key = { _, row -> row.key },
                ) { index, row ->
                    ToolMenuRowContent(
                        row = row,
                        onItemClick = { item -> openFeature(item.route, item.featureName) },
                        modifier = Modifier.padding(bottom = if (index == rows.lastIndex) 16.dp else 10.dp),
                    )
                }
            }
        }
    }
}
