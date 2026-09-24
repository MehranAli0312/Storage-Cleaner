package com.phone.cleaner.junk.remover.storage.boost.ui.screens.success

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.permission.LocalAppPermissionManager
import com.phone.cleaner.junk.remover.storage.boost.ui.common.InfoTipCard
import com.phone.cleaner.junk.remover.storage.boost.ui.common.RateUsPrompt
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.NavRoute
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.acceptNavigationClick
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.navigateFromHomeClearingBackStack
import com.phone.cleaner.junk.remover.storage.boost.ui.models.Icon3DPalette
import com.phone.cleaner.junk.remover.storage.boost.ui.models.successItems
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.success.components.SuccessCelebration
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.success.components.SuccessScaffold
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.success.components.SuccessStatTile
import com.phone.cleaner.junk.remover.storage.boost.util.formatStorageSize
import java.text.NumberFormat

@Composable
fun SuccessScreen(
    navController: NavHostController,
    deletedCount: Int,
    freedBytes: Long,
    callerRoute: String = "",
    failedCount: Int = 0,
) {
    val permissionManager = LocalAppPermissionManager.current
    val returnRoute = callerRoute.ifBlank { NavRoute.HomeScreenRoute.route }
    val nextItems = remember(returnRoute) {
        successItems.filterNot { it.route == returnRoute }
    }

    fun leaveSuccess() {
        navController.navigateFromHomeClearingBackStack(returnRoute)
    }

    BackHandler {
        leaveSuccess()
    }

    RateUsPrompt(cleanedItems = deletedCount, freedBytes = freedBytes)

    SuccessScaffold(
        nextItems = nextItems,
        onLeave = ::leaveSuccess,
        onNextItemClick = { item ->
            if (navController.acceptNavigationClick()) {
                permissionManager.runWithRoute(item.route) {
                    navController.navigateFromHomeClearingBackStack(item.route)
                }
            }
        },
    ) {
        item(key = "success_celebration") {
            SuccessCelebration(deletedCount = deletedCount, freedBytes = freedBytes)
        }

        item(key = "success_stats") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                SuccessStatTile(
                    glyphRes = R.drawable.ic_hero_glyph_junk,
                    palette = Icon3DPalette.Rose,
                    value = NumberFormat.getIntegerInstance().format(deletedCount),
                    label = pluralStringResource(R.plurals.success_items_removed, deletedCount),
                    modifier = Modifier.weight(1f),
                )
                SuccessStatTile(
                    glyphRes = R.drawable.ic_hero_glyph_storage,
                    palette = Icon3DPalette.Sky,
                    value = freedBytes.formatStorageSize(),
                    label = stringResource(R.string.success_space_freed),
                    modifier = Modifier.weight(1f),
                )
            }
        }

        if (failedCount > 0) {
            item(key = "success_failed") {
                InfoTipCard(
                    iconRes = R.drawable.ic_app_action_info,
                    title = pluralStringResource(
                        R.plurals.success_items_not_removed,
                        failedCount,
                        NumberFormat.getIntegerInstance().format(failedCount),
                    ),
                    body = stringResource(R.string.success_items_not_removed_body),
                )
            }
        }
    }
}
