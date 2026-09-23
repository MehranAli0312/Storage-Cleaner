package com.phone.cleaner.junk.remover.storage.boost.ui.screens.duplicate.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.domain.models.MediaFile
import com.phone.cleaner.junk.remover.storage.boost.ui.common.bounceCombinedClick
import com.phone.cleaner.junk.remover.storage.boost.ui.common.tileCardSurface
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.duplicate.models.MediaGroupItem
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.duplicate.models.MediaGroupKind
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.duplicate.models.durationLabel
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.duplicate.models.shortDate
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.AppTheme
import com.phone.cleaner.junk.remover.storage.boost.util.formatStorageSize
import java.text.NumberFormat

private val CardShape = RoundedCornerShape(22.dp)
private val FrontShape = RoundedCornerShape(18.dp)
private val LayerShape = RoundedCornerShape(16.dp)
private val BadgeShape = RoundedCornerShape(11.dp)
private val StackWidth = 150.dp
private val StackHeight = 124.dp
private val FrontWidth = 142.dp
private val FrontHeight = 114.dp
private const val LAYER_ALPHA = 0.9f
private const val DURATION_CHIP_ALPHA = 0.5f

@Composable
internal fun MediaGroupCard(
    item: MediaGroupItem,
    kind: MediaGroupKind,
    selectedPaths: Set<String>,
    onToggle: (String) -> Unit,
    onSetSelection: (Collection<String>, Boolean) -> Unit,
    onOpen: (MediaFile) -> Unit,
    onPeek: (MediaFile) -> Unit,
    modifier: Modifier = Modifier,
) {
    val selectedOthers = remember(item, selectedPaths) { item.others.count { it.path in selectedPaths } }
    val selectedBytes = remember(item, selectedPaths) {
        item.files.filter { it.path in selectedPaths }.sumOf { it.sizeInBytes }
    }
    val allOthersSelected = item.others.isNotEmpty() && selectedOthers == item.others.size

    Column(
        modifier = modifier
            .fillMaxWidth()
            .pressTilt()
            .tileCardSurface(CardShape)
            .padding(16.dp),
    ) {
        GroupHeader(
            item = item,
            kind = kind,
            selectedOthers = selectedOthers,
            allOthersSelected = allOthersSelected,
            onPillClick = { onSetSelection(item.otherPaths, !allOthersSelected) },
        )
        Spacer(modifier = Modifier.height(14.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            BestShotStack(
                item = item,
                kind = kind,
                onOpen = { onOpen(item.best) },
                onPeek = { onPeek(item.best) },
            )
            Spacer(modifier = Modifier.width(14.dp))
            BestShotDetails(
                item = item,
                kind = kind,
                selectedBytes = selectedBytes,
                modifier = Modifier.weight(1f),
            )
        }
        Spacer(modifier = Modifier.height(14.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            item.files.forEach { file ->
                MediaGroupThumbnail(
                    file = file,
                    kind = kind,
                    isBest = file.path == item.best.path,
                    isSelected = file.path in selectedPaths,
                    onClick = { onToggle(file.path) },
                    onLongClick = { onPeek(file) },
                )
            }
        }
    }
}

@Composable
private fun GroupHeader(
    item: MediaGroupItem,
    kind: MediaGroupKind,
    selectedOthers: Int,
    allOthersSelected: Boolean,
    onPillClick: () -> Unit,
) {
    val numberFormat = NumberFormat.getIntegerInstance()
    val fileCount = item.others.size + 1
    Row(verticalAlignment = Alignment.CenterVertically) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = pluralStringResource(kind.itemCountRes, fileCount, numberFormat.format(fileCount)),
                style = MaterialTheme.typography.titleSmall.copy(
                    fontSize = 15.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onBackground,
                ),
                maxLines = 1,
            )
            Text(
                text = stringResource(
                    R.string.media_group_file_meta,
                    item.best.shortDate,
                    item.totalBytes.formatStorageSize(),
                ),
                modifier = Modifier.padding(top = 2.dp),
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                ),
                maxLines = 1,
            )
        }
        if (item.others.isNotEmpty()) {
            SelectOthersPill(
                selectedOthers = selectedOthers,
                totalOthers = item.others.size,
                allSelected = allOthersSelected,
                onClick = onPillClick,
            )
        }
    }
}

@Composable
private fun BestShotStack(
    item: MediaGroupItem,
    kind: MediaGroupKind,
    onOpen: () -> Unit,
    onPeek: () -> Unit,
) {
    Box(modifier = Modifier.size(width = StackWidth, height = StackHeight)) {
        item.others.take(2).reversed().forEachIndexed { index, file ->
            val isOuter = index == 0 && item.others.size > 1
            Box(
                modifier = Modifier
                    .offset(x = if (isOuter) 6.dp else 18.dp, y = if (isOuter) 4.dp else 0.dp)
                    .size(width = 124.dp, height = 102.dp)
                    .graphicsLayer {
                        rotationZ = if (isOuter) -7f else 5f
                        alpha = LAYER_ALPHA
                    }
                    .clip(LayerShape),
            ) {
                MediaThumbnailImage(file = file, modifier = Modifier.fillMaxSize())
            }
        }
        Box(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .size(width = FrontWidth, height = FrontHeight)
                .bounceCombinedClick(onClick = onOpen, onLongClick = onPeek)
                .shadow(elevation = 10.dp, shape = FrontShape, ambientColor = AppTheme.extendedColors.contactShadow)
                .clip(FrontShape)
                .background(MaterialTheme.colorScheme.secondaryContainer)
                .padding(4.dp),
        ) {
            MediaThumbnailImage(
                file = item.best,
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(15.dp)),
            )
            if (kind == MediaGroupKind.VIDEO) {
                MediaPlayBadge(size = 36.dp, modifier = Modifier.align(Alignment.Center))
                item.best.durationLabel?.let { duration ->
                    Text(
                        text = duration,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(6.dp)
                            .clip(BadgeShape)
                            .background(Color.Black.copy(alpha = DURATION_CHIP_ALPHA))
                            .padding(horizontal = 8.dp, vertical = 2.dp),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                        ),
                    )
                }
            }
            BestBadge(modifier = Modifier.align(Alignment.BottomStart).padding(8.dp))
        }
    }
}

@Composable
private fun BestBadge(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .clip(BadgeShape)
            .background(AppTheme.extendedColors.accentGreen)
            .padding(horizontal = 8.dp, vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_rate_star),
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(10.dp),
        )
        Text(
            text = stringResource(R.string.media_group_best_badge),
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 10.5.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White,
            ),
        )
    }
}

@Composable
private fun BestShotDetails(
    item: MediaGroupItem,
    kind: MediaGroupKind,
    selectedBytes: Long,
    modifier: Modifier = Modifier,
) {
    val colors = AppTheme.extendedColors
    val hasSelection = selectedBytes > 0L
    val amountColor by animateColorAsState(
        if (hasSelection) colors.accentGreen else MaterialTheme.colorScheme.primary,
        label = "amountColor",
    )
    val secondary = when (kind) {
        MediaGroupKind.VIDEO -> item.best.durationLabel ?: item.best.shortDate
        MediaGroupKind.PHOTO -> item.best.shortDate
    }
    val mutedStyle = MaterialTheme.typography.labelSmall.copy(
        fontSize = 12.sp,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )

    Column(modifier = modifier) {
        Text(
            text = stringResource(R.string.media_group_best_kept),
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = colors.accentGreen,
            ),
            maxLines = 1,
        )
        Text(
            text = item.best.name,
            modifier = Modifier.padding(top = 6.dp),
            style = MaterialTheme.typography.bodyMedium.copy(
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground,
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = stringResource(
                R.string.media_group_file_meta,
                item.best.sizeInBytes.formatStorageSize(),
                secondary,
            ),
            modifier = Modifier.padding(top = 2.dp),
            style = mutedStyle,
            maxLines = 1,
        )
        Box(
            modifier = Modifier
                .padding(vertical = 10.dp)
                .fillMaxWidth()
                .height(1.dp)
                .background(colors.stroke),
        )
        Text(
            text = stringResource(
                if (hasSelection) R.string.media_group_selected_to_free else R.string.media_group_can_free,
            ),
            style = mutedStyle.copy(fontSize = 11.sp),
            maxLines = 1,
        )
        Text(
            text = (if (hasSelection) selectedBytes else item.reclaimableBytes).formatStorageSize(),
            style = MaterialTheme.typography.titleLarge.copy(
                fontSize = 22.sp,
                fontWeight = FontWeight.Black,
                color = amountColor,
            ),
            maxLines = 1,
        )
    }
}
