package com.phone.cleaner.junk.remover.storage.boost.ui.screens.wacleaner.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.snapshots.SnapshotStateSet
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
import com.phone.cleaner.junk.remover.storage.boost.domain.models.WhatsAppMediaEntity
import com.phone.cleaner.junk.remover.storage.boost.ui.common.AppCheckbox
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.wacleaner.data.docIconRes
import com.phone.cleaner.junk.remover.storage.boost.ui.common.shimmerBlockColor
import com.phone.cleaner.junk.remover.storage.boost.util.formatStorageSize
import com.phone.cleaner.junk.remover.storage.boost.ui.common.ShimmerBlock
import com.phone.cleaner.junk.remover.storage.boost.ui.common.rememberAppShimmer
import com.valentinilk.shimmer.ShimmerBounds
import com.valentinilk.shimmer.shimmer
import java.io.File

private val DocCardShape = RoundedCornerShape(12.dp)

@Composable
internal fun WaDocList(
    modifier: Modifier = Modifier,
    items: List<WhatsAppMediaEntity>,
    selectedPaths: SnapshotStateSet<String>,
    onToggle: (String) -> Unit,
) {
    LazyColumn(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(15.dp),
    ) {
        items(items = items, key = { it.path }, contentType = { "wa_doc" }) { entity ->
            WaDocListItem(
                entity = entity,
                isSelected = entity.path in selectedPaths,
                onToggle = { onToggle(entity.path) },
            )
        }
    }
}

@Composable
internal fun WaDocListItem(
    entity: WhatsAppMediaEntity,
    isSelected: Boolean,
    onToggle: () -> Unit,
) {
    val ext = File(entity.path).extension.lowercase()
    val iconRes = docIconRes(ext)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(DocCardShape)
            .background(MaterialTheme.colorScheme.secondaryContainer)
            .clickable(onClick = onToggle)
            .padding(13.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Image(
            painter = painterResource(iconRes),
            contentDescription = ext,
            modifier = Modifier.size(30.dp),
        )

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            Text(
                text = entity.name,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onBackground,
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = "${entity.readableDate}   ${entity.sizeInBytes.formatStorageSize()}",
                style = MaterialTheme.typography.labelSmall.copy(
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = FontWeight.Normal,
                    fontSize = 11.sp,
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }

        AppCheckbox(
            checked = isSelected,
            onCheckedChange = onToggle,
        )
    }
}

@Composable
internal fun WaDocListShimmer(modifier: Modifier = Modifier) {
    // Window bounds keep one highlight travelling across every placeholder in the list.
    val shimmer = rememberAppShimmer(ShimmerBounds.Window)
    LazyColumn(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(15.dp),
        userScrollEnabled = false,
    ) {
        items(10) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(DocCardShape)
                    .background(MaterialTheme.colorScheme.secondaryContainer)
                    .padding(13.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                ShimmerBlock(
                    modifier = Modifier
                        .size(30.dp)
                        .shimmer(shimmer),
                )
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .shimmer(shimmer),
                    verticalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    ShimmerBlock(
                        modifier = Modifier
                            .fillMaxWidth(0.6f)
                            .height(13.dp),
                    )
                    ShimmerBlock(
                        modifier = Modifier
                            .fillMaxWidth(0.4f)
                            .height(11.dp),
                    )
                }
                ShimmerBlock(
                    modifier = Modifier
                        .size(16.dp)
                        .shimmer(shimmer),
                    corner = 5.dp,
                )
            }
        }
    }
}

@Composable
internal fun WaDocEmptyHint(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(20.dp),
        contentAlignment = Alignment.TopCenter,
    ) {
        EmptyMediaHint(stringResource(R.string.files))
    }
}
