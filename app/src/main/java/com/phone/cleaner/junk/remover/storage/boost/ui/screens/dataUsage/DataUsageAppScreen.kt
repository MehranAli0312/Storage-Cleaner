package com.phone.cleaner.junk.remover.storage.boost.ui.screens.dataUsage

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.drawable.toBitmap
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner
import androidx.navigation.NavHostController
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.domain.models.AppDataUsage
import com.phone.cleaner.junk.remover.storage.boost.permission.AppPermission
import com.phone.cleaner.junk.remover.storage.boost.permission.LocalAppPermissionManager
import com.phone.cleaner.junk.remover.storage.boost.permission.PermissionNoticeCard
import com.phone.cleaner.junk.remover.storage.boost.ui.common.AppBar
import com.phone.cleaner.junk.remover.storage.boost.ui.common.AppButton
import com.phone.cleaner.junk.remover.storage.boost.ui.common.bounceClick
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.NavRoute
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.dataUsage.components.DataUsageFilterChip
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.dataUsage.components.sharePercentText
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.states.DataUsageContent
import com.phone.cleaner.junk.remover.storage.boost.ui.vm.DataUsageViewModel
import com.phone.cleaner.junk.remover.storage.boost.util.formatPreciseStorageSize
import com.phone.cleaner.junk.remover.storage.boost.util.openAppDataUsageSettings
import org.koin.androidx.compose.koinViewModel

private const val ICON_BITMAP_SIZE = 128

/**
 * One app's slice of the period the list was showing.
 *
 * The view model comes from the list's back stack entry, so this reads the report that was
 * already loaded under the filters the user was looking at — no second month-long query, and
 * no chance of quoting a share against a period they never selected.
 *
 * There is no per-app daily chart: the report's daily figures are the device's, not this
 * app's, and drawing them here would label someone else's traffic as this app's.
 */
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
                    modifier = Modifier.bounceClick { navController.popBackStack() },
                )
            },
            menuItems = null,
        )

        // The filters are the list's and are not editable here, so the chip is a label of
        // what these figures cover rather than a control.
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
                    permissionManager.requestAttention(AppPermission.UsageAccess)
                    permissionManager.openPermissionSettings(context)
                },
                modifier = Modifier.fillMaxWidth(),
            )

            content is DataUsageContent.Error -> DataUsageAppMessage(
                messageRes = content.messageRes,
                modifier = Modifier.weight(1f),
            )

            content is DataUsageContent.Loading -> Box(Modifier.weight(1f))

            usage == null -> DataUsageAppMessage(
                messageRes = R.string.data_usage_empty,
                modifier = Modifier.weight(1f),
            )

            else -> DataUsageAppBody(
                usage = usage,
                totalBytes = (content as? DataUsageContent.Ready)?.report?.totalBytes ?: 0L,
                onLimitClick = { context.openAppDataUsageSettings(packageName) },
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun DataUsageAppBody(
    usage: AppDataUsage,
    totalBytes: Long,
    onLimitClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val imageBitmap = remember(usage.app.icon) {
        usage.app.icon?.toBitmap(width = ICON_BITMAP_SIZE, height = ICON_BITMAP_SIZE)
            ?.asImageBitmap()
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(Modifier.height(28.dp))

        Box(
            modifier = Modifier
                .size(64.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.08f)),
            contentAlignment = Alignment.Center,
        ) {
            if (imageBitmap != null) {
                Image(
                    bitmap = imageBitmap,
                    contentDescription = usage.app.appName,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(12.dp)),
                )
            } else {
                Icon(
                    painter = painterResource(R.drawable.ic_junk_installed_apk),
                    contentDescription = usage.app.appName,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(48.dp),
                )
            }
        }

        Spacer(Modifier.height(18.dp))

        Text(
            text = usage.app.appName,
            style = MaterialTheme.typography.labelLarge.copy(
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )

        Spacer(Modifier.height(8.dp))

        Text(
            text = usage.bytes.formatPreciseStorageSize(),
            style = MaterialTheme.typography.titleSmall.copy(
                fontSize = 30.sp,
                color = MaterialTheme.colorScheme.onBackground,
            ),
        )

        val share = sharePercentText(bytes = usage.bytes, totalBytes = totalBytes)
        if (share != null) {
            Spacer(Modifier.height(6.dp))

            Text(
                text = share,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                ),
            )
        }

        Spacer(Modifier.height(32.dp))

        AppButton(
            text = stringResource(R.string.data_usage_limit_in_settings),
            onClick = onLimitClick,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun DataUsageAppMessage(
    messageRes: Int,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = stringResource(messageRes),
            style = MaterialTheme.typography.bodyMedium.copy(
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            ),
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 32.dp),
        )
    }
}
