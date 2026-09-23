package com.phone.cleaner.junk.remover.storage.boost.ui.screens.dataUsage.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.domain.models.AppDataUsage
import com.phone.cleaner.junk.remover.storage.boost.ui.common.AppButton
import com.phone.cleaner.junk.remover.storage.boost.ui.common.appicon.AppIcon
import com.phone.cleaner.junk.remover.storage.boost.ui.common.applist.AppDetailActionRow
import com.phone.cleaner.junk.remover.storage.boost.ui.common.tileCardSurface
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.AppTheme
import com.phone.cleaner.junk.remover.storage.boost.util.formatStorageSize

private val CardShape = RoundedCornerShape(28.dp)
private val IconShape = RoundedCornerShape(18.dp)
private val ShareBarHeight = 10.dp

@Composable
internal fun DataUsageAppBody(
    usage: AppDataUsage,
    totalBytes: Long,
    onLimitClick: () -> Unit,
    onOpenClick: () -> Unit,
    onAppInfoClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colorScheme = MaterialTheme.colorScheme
    val shareFraction = if (totalBytes > 0L) (usage.bytes.toFloat() / totalBytes).coerceIn(0f, 1f) else 0f
    val animatedShare by animateFloatAsState(
        targetValue = shareFraction,
        animationSpec = tween(durationMillis = 900, easing = FastOutSlowInEasing),
        label = "dataUsageAppShare",
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .tileCardSurface(CardShape)
                .padding(horizontal = 18.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            AppIcon(
                packageName = usage.app.packageName,
                contentDescription = usage.app.appName,
                fallbackRes = R.drawable.ic_apk_cache,
                modifier = Modifier
                    .size(68.dp)
                    .clip(IconShape),
            )
            Text(
                text = usage.app.appName.ifBlank { usage.app.packageName },
                modifier = Modifier.padding(top = 14.dp),
                style = MaterialTheme.typography.titleMedium.copy(
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = colorScheme.onSurfaceVariant,
                ),
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = usage.bytes.formatStorageSize(),
                modifier = Modifier.padding(top = 4.dp),
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontSize = 32.sp,
                    lineHeight = 38.sp,
                    fontWeight = FontWeight.Black,
                    color = colorScheme.onBackground,
                ),
                maxLines = 1,
            )
            val share = sharePercentText(bytes = usage.bytes, totalBytes = totalBytes)
            if (share != null) {
                Spacer(Modifier.height(16.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(ShareBarHeight)
                        .clip(CircleShape)
                        .background(AppTheme.extendedColors.pedestalShade),
                ) {
                    if (animatedShare > 0f) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(animatedShare)
                                .height(ShareBarHeight)
                                .clip(CircleShape)
                                .background(colorScheme.primary),
                        )
                    }
                }
                Text(
                    text = share,
                    modifier = Modifier.padding(top = 8.dp),
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = colorScheme.onSurfaceVariant,
                    ),
                )
            }
        }

        AppDetailActionRow(
            onOpenClick = onOpenClick,
            onAppInfoClick = onAppInfoClick,
            modifier = Modifier.padding(top = 14.dp),
        )

        AppButton(
            text = stringResource(R.string.data_usage_limit_in_settings),
            onClick = onLimitClick,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 24.dp),
        )
    }
}
