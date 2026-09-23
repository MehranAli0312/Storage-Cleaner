package com.phone.cleaner.junk.remover.storage.boost.ui.screens.compress.components

import android.text.format.DateUtils
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridItemSpanScope
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.domain.models.MediaFile
import com.phone.cleaner.junk.remover.storage.boost.ui.common.Icon3D
import com.phone.cleaner.junk.remover.storage.boost.ui.common.bounceClick
import com.phone.cleaner.junk.remover.storage.boost.ui.common.tileCardSurface
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.compress.models.CompressDashboardKind
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.compress.models.style
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.wacleaner.components.SortChip
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.wacleaner.models.WaSortOrder
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.Green
import com.phone.cleaner.junk.remover.storage.boost.util.estimatedCompressionSavings
import com.phone.cleaner.junk.remover.storage.boost.util.formatStorageSize
import java.io.File
import java.text.NumberFormat

private const val GRID_COLUMNS = 2
private const val MILLIS_PER_SECOND = 1000L
private const val BADGE_SCRIM_ALPHA = 0.45f
private const val BOTTOM_SCRIM_ALPHA = 0.55f
private val TileShape = RoundedCornerShape(20.dp)
private val SummaryShape = RoundedCornerShape(24.dp)
private val BadgeShape = RoundedCornerShape(11.dp)
private val FullSpan: LazyGridItemSpanScope.() -> GridItemSpan = { GridItemSpan(maxLineSpan) }

private fun List<MediaFile>.sortedFor(order: WaSortOrder): List<MediaFile> = when (order) {
    WaSortOrder.LARGEST -> sortedByDescending { it.sizeInBytes }
    WaSortOrder.NEWEST -> sortedByDescending { it.dateModified }
    WaSortOrder.OLDEST -> sortedBy { it.dateModified }
}

@Composable
internal fun CompressMediaGrid(
    kind: CompressDashboardKind,
    items: List<MediaFile>,
    onItemClick: (MediaFile) -> Unit,
    modifier: Modifier = Modifier,
) {
    var sortOrder by rememberSaveable { mutableStateOf(WaSortOrder.LARGEST) }
    val sortedItems = remember(items, sortOrder) { items.sortedFor(sortOrder) }
    val gridState = rememberLazyGridState()

    LaunchedEffect(sortOrder) {
        gridState.scrollToItem(0)
    }

    LazyVerticalGrid(
        columns = GridCells.Fixed(GRID_COLUMNS),
        state = gridState,
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 24.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        item(key = "compress_summary", span = FullSpan) {
            CompressPickerSummary(kind = kind, items = items)
        }
        item(key = "compress_sort", span = FullSpan) {
            Column(modifier = Modifier.padding(top = 4.dp, bottom = 4.dp)) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(WaSortOrder.entries, key = { it.name }) { order ->
                        SortChip(
                            label = stringResource(order.labelRes),
                            isSelected = order == sortOrder,
                            onClick = { sortOrder = order },
                        )
                    }
                }
                Text(
                    text = stringResource(kind.style.pickHintRes),
                    modifier = Modifier.padding(start = 4.dp, top = 12.dp),
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    ),
                )
            }
        }
        items(items = sortedItems, key = { it.path }) { file ->
            CompressMediaTile(
                file = file,
                showDuration = kind == CompressDashboardKind.Videos,
                onClick = { onItemClick(file) },
            )
        }
    }
}

@Composable
private fun CompressPickerSummary(
    kind: CompressDashboardKind,
    items: List<MediaFile>,
) {
    val style = kind.style
    val colorScheme = MaterialTheme.colorScheme
    val totalBytes = items.sumOf { it.sizeInBytes }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .tileCardSurface(SummaryShape)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon3D(iconRes = style.glyphRes, palette = style.palette, size = 46.dp)
        Spacer(modifier = Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = pluralStringResource(style.countRes, items.size, NumberFormat.getIntegerInstance().format(items.size)),
                style = MaterialTheme.typography.titleMedium.copy(
                    fontSize = 16.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = colorScheme.onBackground,
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = stringResource(
                    R.string.compress_save_up_to,
                    totalBytes.estimatedCompressionSavings().formatStorageSize(),
                ),
                modifier = Modifier.padding(top = 3.dp),
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = Green,
                ),
                maxLines = 1,
            )
        }
        Spacer(modifier = Modifier.width(10.dp))
        Text(
            text = totalBytes.formatStorageSize(),
            style = MaterialTheme.typography.titleMedium.copy(
                fontSize = 18.sp,
                fontWeight = FontWeight.Black,
                color = colorScheme.onBackground,
            ),
            maxLines = 1,
        )
    }
}

@Composable
private fun CompressMediaTile(
    file: MediaFile,
    showDuration: Boolean,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .clip(TileShape)
            .background(MaterialTheme.colorScheme.secondaryContainer)
            .bounceClick(onClick = onClick),
    ) {
        AsyncImage(
            model = ImageRequest.Builder(LocalContext.current)
                .data(File(file.path))
                .crossfade(true)
                .build(),
            contentDescription = file.name,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.45f to Color.Transparent,
                        1f to Color.Black.copy(alpha = BOTTOM_SCRIM_ALPHA),
                    ),
                ),
        )
        ScrimBadge(
            text = file.sizeInBytes.formatStorageSize(),
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(10.dp),
        )
        if (showDuration && file.durationMs > 0L) {
            Row(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(10.dp)
                    .clip(BadgeShape)
                    .background(Color.Black.copy(alpha = BADGE_SCRIM_ALPHA))
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_play_triangle),
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(8.dp),
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = DateUtils.formatElapsedTime(file.durationMs / MILLIS_PER_SECOND),
                    style = badgeTextStyle(),
                    maxLines = 1,
                )
            }
        }
        Text(
            text = stringResource(
                R.string.compress_save_approx,
                file.sizeInBytes.estimatedCompressionSavings().formatStorageSize(),
            ),
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(10.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Green)
                .padding(horizontal = 10.dp, vertical = 5.dp),
            style = badgeTextStyle(),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun ScrimBadge(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        modifier = modifier
            .clip(BadgeShape)
            .background(Color.Black.copy(alpha = BADGE_SCRIM_ALPHA))
            .padding(horizontal = 8.dp, vertical = 4.dp),
        style = badgeTextStyle(),
        maxLines = 1,
    )
}

@Composable
private fun badgeTextStyle() = MaterialTheme.typography.labelSmall.copy(
    fontSize = 11.sp,
    fontWeight = FontWeight.ExtraBold,
    color = Color.White,
)
