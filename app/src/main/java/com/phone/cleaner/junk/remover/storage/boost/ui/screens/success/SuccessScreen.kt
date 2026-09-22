package com.phone.cleaner.junk.remover.storage.boost.ui.screens.success

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.permission.LocalAppPermissionManager
import com.phone.cleaner.junk.remover.storage.boost.ui.common.LottieView
import com.phone.cleaner.junk.remover.storage.boost.ui.common.RateUsPrompt
import com.phone.cleaner.junk.remover.storage.boost.ui.common.bounceClick
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.NavRoute
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.acceptNavigationClick
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.navigateFromHomeClearingBackStack
import com.phone.cleaner.junk.remover.storage.boost.ui.models.successItems
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.components.CleanerCard
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.success.components.DeletionStatCard
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.AppMainColor
import com.phone.cleaner.junk.remover.storage.boost.util.formatStorageSize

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

    fun leaveSuccess() {
        navController.navigateFromHomeClearingBackStack(returnRoute)
    }

    BackHandler {
        leaveSuccess()
    }

    RateUsPrompt(cleanedItems = deletedCount, freedBytes = freedBytes)

    Column(
        modifier = Modifier.fillMaxSize(),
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
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            item(key = "success_animation") {
                LottieView(
                    animationRes = R.raw.cleaner_success,
                    modifier = Modifier.size(120.dp),
                )
            }

            item(key = "success_stats") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(20.dp),
                ) {
                    DeletionStatCard(
                        iconRes = R.drawable.ic_delete,
                        label = pluralStringResource(
                            R.plurals.deletion_success_deleted_items,
                            deletedCount,
                        ),
                        value = "($deletedCount)",
                        accentColor = MaterialTheme.colorScheme.error,
                        modifier = Modifier.weight(1f),
                    )
                    DeletionStatCard(
                        iconRes = R.drawable.ic_free_files,
                        label = stringResource(R.string.deletion_success_freed),
                        value = freedBytes.formatStorageSize(),
                        accentColor = AppMainColor,
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            items(
                items = nextItems,
                key = { it.route },
                contentType = { "cleaner_card" },
            ) { item ->
                CleanerCard(item = item) {
                    if (navController.acceptNavigationClick()) {
                        permissionManager.runWithRoute(item.route) {
                            navController.navigateFromHomeClearingBackStack(item.route)
                        }
                    }
                }
            }
        }
    }
}
