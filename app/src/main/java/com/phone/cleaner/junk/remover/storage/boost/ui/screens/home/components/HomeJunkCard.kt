package com.phone.cleaner.junk.remover.storage.boost.ui.screens.home.components

import android.annotation.SuppressLint
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.domain.models.JunkCategoryGroup
import com.phone.cleaner.junk.remover.storage.boost.domain.models.StorageSpecs
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.home.models.homeJunkRingValue
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.home.models.homeJunkTileValue
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.settings.components.SettingDividerVertical
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.states.JunkCleanerUiState
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.AppTheme
import com.phone.cleaner.junk.remover.storage.boost.util.formatStorageSize
import com.phone.cleaner.junk.remover.storage.boost.util.roundedDeviceCapacity

private val CardShape = RoundedCornerShape(20.dp)
private val ButtonShape = RoundedCornerShape(17.dp)

@Composable
fun HomeJunkCard(
    uiState: JunkCleanerUiState,
    storageSpecs: StorageSpecs?,
    hasStorageAccess: Boolean,
    @SuppressLint("ModifierParameter") modifier: Modifier = Modifier,
    onStorageAccessClick: () -> Unit,
    onAutomationAccessClick: () -> Unit,
    onClick: () -> Unit,
) {
    val colorScheme = MaterialTheme.colorScheme
    var scanAttentionTrigger by remember { mutableIntStateOf(0) }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable {
                when {
                    uiState.isScanning -> scanAttentionTrigger++
                    !hasStorageAccess -> onStorageAccessClick()
                    else -> onClick()
                }
            },
        shape = CardShape,
        colors = CardDefaults.cardColors(containerColor = colorScheme.secondaryContainer),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 12.dp, end = 10.dp, top = 14.dp, bottom = 10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                HomeJunkScanRing(
                    value = homeJunkRingValue(
                        hasStorageAccess = hasStorageAccess,
                        isScanning = uiState.isScanning,
                        scanProgress = uiState.scanProgress,
                        sizeLabel = uiState.totalSelectedSizeBytes.formatStorageSize(),
                    ),
                    attentionTrigger = scanAttentionTrigger,
                    modifier = Modifier.weight(1f),
                )

                Spacer(modifier = Modifier.width(12.dp))

                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = stringResource(R.string.smart_cleaning),
                        modifier = Modifier.fillMaxWidth(),
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontSize = 15.sp,
                            lineHeight = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = colorScheme.onBackground,
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )

                    Spacer(modifier = Modifier.height(5.dp))

                    Text(
                        text = storageSpecs.usageLabel(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(14.dp),
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontSize = 12.sp,
                            lineHeight = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = colorScheme.onSurfaceVariant,
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    CleanNowButton(
                        label = if (hasStorageAccess) {
                            stringResource(R.string.clean_now)
                        } else {
                            stringResource(R.string.allow_access)
                        },
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            HorizontalDivider(color = AppTheme.extendedColors.stroke)

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                HomeJunkStatTile(
                    modifier = Modifier.weight(1f),
                    iconRes = R.drawable.ic_junk_tile_safe,
                    title = stringResource(R.string.junk_files),
                    value = homeJunkTileValue(
                        hasAccess = hasStorageAccess,
                        isScanning = uiState.isScanning,
                        sizeBytes = uiState.groupSizeBytes(JunkCategoryGroup.SAFE_TO_CLEAN),
                    ),
                    onPermissionClick = onStorageAccessClick,
                )
                SettingDividerVertical()
                HomeJunkStatTile(
                    modifier = Modifier.weight(1f),
                    iconRes = R.drawable.ic_junk_tile_cache,
                    title = stringResource(R.string.cache_files),
                    value = homeJunkTileValue(
                        hasAccess = uiState.canScanAutomation,
                        isScanning = uiState.isScanning,
                        sizeBytes = uiState.groupSizeBytes(JunkCategoryGroup.AUTO_CLEAN),
                    ),
                    onPermissionClick = onAutomationAccessClick,
                )
                SettingDividerVertical()
                HomeJunkStatTile(
                    modifier = Modifier.weight(1f),
                    iconRes = R.drawable.ic_junk_tile_review,
                    title = stringResource(R.string.junk_group_review_first),
                    value = homeJunkTileValue(
                        hasAccess = hasStorageAccess,
                        isScanning = uiState.isScanning,
                        sizeBytes = uiState.groupSizeBytes(JunkCategoryGroup.REVIEW_FIRST),
                    ),
                    onPermissionClick = onStorageAccessClick,
                )
            }
        }
    }
}

@Composable
private fun CleanNowButton(
    label: String,
    modifier: Modifier = Modifier,
) {
    val colorScheme = MaterialTheme.colorScheme

    val infinite = rememberInfiniteTransition(label = "CleanerCardLux")
    val arrowNudge by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 4f,
        animationSpec = infiniteRepeatable(
            animation = tween(900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "arrow",
    )

    Row(
        modifier = modifier
            .wrapContentSize()
            .height(34.dp)
            .clip(ButtonShape)
            .background(color = colorScheme.primary)
            .padding(horizontal = 20.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge.copy(
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = colorScheme.onPrimary,
            ),
        )

        Spacer(modifier = Modifier.width(14.dp))

        Icon(
            painter = painterResource(R.drawable.ic_arrow_forward),
            contentDescription = null,
            tint = colorScheme.onPrimary,
            modifier = Modifier
                .size(20.dp)
                .offset(x = arrowNudge.dp),
        )
    }
}

@Composable
private fun StorageSpecs?.usageLabel(): String {
    if (this == null || totalBytes <= 0L) {
        return ""
    }
    return stringResource(
        R.string.home_junk_storage_usage,
        usedBytes.formatStorageSize(),
        totalBytes.roundedDeviceCapacity().formatStorageSize(),
    )
}
