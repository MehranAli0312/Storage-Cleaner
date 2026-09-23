package com.phone.cleaner.junk.remover.storage.boost.ui.screens.success

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.permission.LocalAppPermissionManager
import com.phone.cleaner.junk.remover.storage.boost.ui.common.AnimatedButton
import com.phone.cleaner.junk.remover.storage.boost.ui.common.RateUsPrompt
import com.phone.cleaner.junk.remover.storage.boost.ui.common.bounceClick
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.NavRoute
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.acceptNavigationClick
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.navigateFromHomeClearingBackStack
import com.phone.cleaner.junk.remover.storage.boost.ui.models.Icon3DPalette
import com.phone.cleaner.junk.remover.storage.boost.ui.models.successItems
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.success.components.SuccessCelebration
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.success.components.SuccessNextCard
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.success.components.SuccessStatTile
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.AppTheme
import com.phone.cleaner.junk.remover.storage.boost.util.formatStorageSize
import java.text.NumberFormat

private const val HALO_ALPHA = 0.18f

@Composable
fun SuccessScreen(
    navController: NavHostController,
    deletedCount: Int,
    freedBytes: Long,
    callerRoute: String = "",
) {
    val permissionManager = LocalAppPermissionManager.current
    val returnRoute = callerRoute.ifBlank { NavRoute.HomeScreenRoute.route }
    val nextItems = remember(returnRoute) {
        successItems.filterNot { it.route == returnRoute }
    }
    val halo = AppTheme.extendedColors.accentGreen.copy(alpha = HALO_ALPHA)

    fun leaveSuccess() {
        navController.navigateFromHomeClearingBackStack(returnRoute)
    }

    BackHandler {
        leaveSuccess()
    }

    RateUsPrompt(cleanedItems = deletedCount, freedBytes = freedBytes)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(halo, Color.Transparent), endY = 1200f))
            .navigationBarsPadding(),
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_close),
            contentDescription = stringResource(R.string.back),
            tint = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier
                .padding(top = 30.dp, start = 20.dp)
                .size(26.dp)
                .bounceClick { leaveSuccess() },
        )

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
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

            if (nextItems.isNotEmpty()) {
                item(key = "success_next_title") {
                    Text(
                        text = stringResource(R.string.success_next_title),
                        modifier = Modifier.padding(top = 6.dp),
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontSize = 16.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onBackground,
                        ),
                    )
                }
                item(key = "success_next") {
                    SuccessNextCard(
                        items = nextItems,
                        onItemClick = { item ->
                            if (navController.acceptNavigationClick()) {
                                permissionManager.runWithRoute(item.route) {
                                    navController.navigateFromHomeClearingBackStack(item.route)
                                }
                            }
                        },
                    )
                }
            }
        }

        AnimatedButton(horizontal = 16.dp, onClick = ::leaveSuccess) {
            Text(
                text = stringResource(R.string.done),
                style = MaterialTheme.typography.titleMedium.copy(
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                ),
            )
        }
    }
}
