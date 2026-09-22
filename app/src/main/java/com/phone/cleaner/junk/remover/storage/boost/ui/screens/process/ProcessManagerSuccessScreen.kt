package com.phone.cleaner.junk.remover.storage.boost.ui.screens.process

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.permission.LocalAppPermissionManager
import com.phone.cleaner.junk.remover.storage.boost.ui.common.LottieView
import com.phone.cleaner.junk.remover.storage.boost.ui.common.RateUsPrompt
import com.phone.cleaner.junk.remover.storage.boost.ui.common.bounceClick
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.NavRoute
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.acceptNavigationClick
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.navigateClearingBackStack
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.navigateFromHomeClearingBackStack
import com.phone.cleaner.junk.remover.storage.boost.ui.models.successItems
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.components.CleanerCard
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.process.data.ProcessManagerSession

@Composable
fun ProcessManagerSuccessScreen(
    navController: NavHostController,
) {
    val permissionManager = LocalAppPermissionManager.current
    val stoppedCount = remember { ProcessManagerSession.stoppedCount }

    LaunchedEffect(Unit) { ProcessManagerSession.clear() }

    BackHandler {
        navController.navigateClearingBackStack(NavRoute.HomeScreenRoute.route)
    }

    RateUsPrompt(cleanedItems = stoppedCount, freedBytes = 0L)

    Column(
        modifier = Modifier.fillMaxSize(),
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_close),
            contentDescription = stringResource(R.string.close),
            tint = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier
                .padding(top = 30.dp, start = 20.dp)
                .size(26.dp)
                .bounceClick {
                    if (navController.acceptNavigationClick()) {
                        navController.navigateClearingBackStack(NavRoute.HomeScreenRoute.route)
                    }
                },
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

            item(key = "success_message") {
                Text(
                    text = stringResource(R.string.process_manager_success_message, stoppedCount),
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontSize = 18.sp,
                        color = MaterialTheme.colorScheme.onBackground,
                    ),
                    textAlign = TextAlign.Center,
                )
            }

            items(
                items = successItems,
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
