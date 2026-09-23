package com.phone.cleaner.junk.remover.storage.boost.ui.screens.dataUsage

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner
import androidx.navigation.NavHostController
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.permission.AppPermission
import com.phone.cleaner.junk.remover.storage.boost.permission.LocalAppPermissionManager
import com.phone.cleaner.junk.remover.storage.boost.permission.PermissionNoticeCard
import com.phone.cleaner.junk.remover.storage.boost.ui.common.AppBar
import com.phone.cleaner.junk.remover.storage.boost.ui.common.applist.AppListEmptyHint
import com.phone.cleaner.junk.remover.storage.boost.ui.common.bounceClick
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.NavRoute
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.acceptNavigationClick
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.popBackStackOnClick
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.appcleaner.data.openApp
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.appcleaner.data.openAppDetails
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.dataUsage.components.DataUsageAppBody
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.dataUsage.components.DataUsageFilterChip
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.states.DataUsageContent
import com.phone.cleaner.junk.remover.storage.boost.ui.vm.DataUsageViewModel
import com.phone.cleaner.junk.remover.storage.boost.util.openAppDataUsageSettings
import org.koin.androidx.compose.koinViewModel

@Composable
fun DataUsageAppScreen(
    navController: NavHostController,
    packageName: String,
) {
    val parentEntry = remember(navController.currentBackStackEntry) {
        runCatching {
            navController.getBackStackEntry(NavRoute.DataUsageScreenRoute.route)
        }.getOrNull()
    }
    val storeOwner: ViewModelStoreOwner =
        parentEntry ?: checkNotNull(LocalViewModelStoreOwner.current)
    val viewModel: DataUsageViewModel = koinViewModel(viewModelStoreOwner = storeOwner)

    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val permissionManager = LocalAppPermissionManager.current
    val permissionState by permissionManager.uiState.collectAsStateWithLifecycle()
    val content = state.content

    LifecycleResumeEffect(Unit) {
        if (content is DataUsageContent.PermissionRequired) viewModel.refresh()
        onPauseOrDispose { }
    }

    val usage = remember(content, packageName) {
        (content as? DataUsageContent.Ready)
            ?.report
            ?.apps
            ?.firstOrNull { it.app.packageName == packageName }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .navigationBarsPadding(),
    ) {
        AppBar(
            text = usage?.app?.appName.orEmpty().ifBlank {
                stringResource(R.string.tool_data_usage)
            },
            mContainerColor = Color.Transparent,
            navItem = {
                Icon(
                    painter = painterResource(R.drawable.ic_back),
                    contentDescription = stringResource(R.string.back),
                    tint = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.bounceClick { navController.popBackStackOnClick() },
                )
            },
            menuItems = null,
        )

        DataUsageFilterChip(
            networkType = state.networkType,
            period = state.period,
            modifier = Modifier.padding(start = 16.dp, top = 4.dp, bottom = 8.dp),
        )

        when {
            content is DataUsageContent.PermissionRequired -> PermissionNoticeCard(
                permission = AppPermission.UsageAccess,
                pulseTrigger = permissionState.pulseTrigger,
                onGoClick = {
                    if (navController.acceptNavigationClick()) {
                        permissionManager.requestAttention(AppPermission.UsageAccess)
                        permissionManager.openPermissionSettings(context)
                    }
                },
                modifier = Modifier.fillMaxWidth(),
            )

            content is DataUsageContent.Error -> AppListEmptyHint(
                message = stringResource(content.messageRes),
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            )

            content is DataUsageContent.Loading -> Box(Modifier.weight(1f))

            usage == null -> AppListEmptyHint(
                message = stringResource(R.string.data_usage_empty),
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            )

            else -> DataUsageAppBody(
                usage = usage,
                totalBytes = (content as? DataUsageContent.Ready)?.report?.totalBytes ?: 0L,
                onLimitClick = {
                    if (navController.acceptNavigationClick()) {
                        context.openAppDataUsageSettings(packageName)
                    }
                },
                onOpenClick = {
                    if (navController.acceptNavigationClick()) context.openApp(packageName)
                },
                onAppInfoClick = {
                    if (navController.acceptNavigationClick()) context.openAppDetails(packageName)
                },
                modifier = Modifier.weight(1f),
            )
        }
    }
}
