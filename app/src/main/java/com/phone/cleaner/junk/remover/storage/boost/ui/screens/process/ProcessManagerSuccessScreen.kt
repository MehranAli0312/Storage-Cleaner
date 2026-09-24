package com.phone.cleaner.junk.remover.storage.boost.ui.screens.process

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.permission.LocalAppPermissionManager
import com.phone.cleaner.junk.remover.storage.boost.ui.common.RateUsPrompt
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.NavRoute
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.acceptNavigationClick
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.navigateClearingBackStack
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.navigateFromHomeClearingBackStack
import com.phone.cleaner.junk.remover.storage.boost.ui.models.Icon3DPalette
import com.phone.cleaner.junk.remover.storage.boost.ui.models.successItems
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.process.data.ProcessManagerSession
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.success.components.SuccessCelebration
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.success.components.SuccessScaffold
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.success.components.SuccessStatTile
import java.text.NumberFormat

@Composable
fun ProcessManagerSuccessScreen(
    navController: NavHostController,
) {
    val permissionManager = LocalAppPermissionManager.current
    val stoppedCount = rememberSaveable { ProcessManagerSession.stoppedCount }
    val skippedCount = rememberSaveable {
        (ProcessManagerSession.state.value.totalCount - ProcessManagerSession.stoppedCount).coerceAtLeast(0)
    }
    val numberFormat = NumberFormat.getIntegerInstance()

    LaunchedEffect(Unit) { ProcessManagerSession.clear() }

    fun leaveSuccess() {
        navController.navigateClearingBackStack(NavRoute.HomeScreenRoute.route)
    }

    BackHandler {
        leaveSuccess()
    }

    RateUsPrompt(cleanedItems = stoppedCount, freedBytes = 0L)

    SuccessScaffold(
        nextItems = successItems,
        onLeave = {
            if (navController.acceptNavigationClick()) leaveSuccess()
        },
        onNextItemClick = { item ->
            if (navController.acceptNavigationClick()) {
                permissionManager.runWithRoute(item.route) {
                    navController.navigateFromHomeClearingBackStack(item.route)
                }
            }
        },
    ) {
        item(key = "success_celebration") {
            SuccessCelebration(
                deletedCount = stoppedCount,
                freedBytes = 0L,
                titleRes = R.string.success_hibernate_title,
                countCaptionRes = R.string.success_hibernate_caption,
                countRes = R.plurals.success_hibernate_count,
                bodyRes = R.string.success_hibernate_body,
            )
        }

        item(key = "success_stats") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                SuccessStatTile(
                    glyphRes = R.drawable.ic_tool_glyph_hibernate_apps,
                    palette = Icon3DPalette.Indigo,
                    value = numberFormat.format(stoppedCount),
                    label = pluralStringResource(R.plurals.success_apps_hibernated, stoppedCount),
                    modifier = Modifier.weight(1f),
                )
                SuccessStatTile(
                    glyphRes = R.drawable.ic_tool_glyph_app_manager,
                    palette = Icon3DPalette.Amber,
                    value = numberFormat.format(skippedCount),
                    label = pluralStringResource(R.plurals.success_apps_skipped, skippedCount),
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}
