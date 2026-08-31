package com.phone.cleaner.junk.remover.storage.boost.ui.screens.appcleaner.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.drawable.toBitmap
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.domain.models.AppInfo
import com.phone.cleaner.junk.remover.storage.boost.ui.common.AnimatedButton
import com.phone.cleaner.junk.remover.storage.boost.ui.common.AppCheckbox
import com.phone.cleaner.junk.remover.storage.boost.ui.common.ShimmerBlock
import com.phone.cleaner.junk.remover.storage.boost.util.formatStorageSize
import com.phone.cleaner.junk.remover.storage.boost.ui.common.rememberAppShimmer
import com.valentinilk.shimmer.ShimmerBounds
import com.valentinilk.shimmer.shimmer

private val AppCardShape = RoundedCornerShape(12.dp)

@Composable
internal fun ApkList(
    modifier: Modifier = Modifier,
    listState: LazyListState,
    items: List<AppInfo>,
    selectedPath: String?,
    onSelect: (String) -> Unit,
) {
    LazyColumn(
        state = listState,
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(15.dp),
    ) {
        items(items = items, key = { it.path }, contentType = { "app" }) { apk ->
            ApkListItem(
                apk = apk,
                isSelected = apk.path == selectedPath,
                onToggle = { onSelect(apk.path) },
            )
        }
    }
}

@Composable
internal fun ApkListItem(
    apk: AppInfo,
    isSelected: Boolean,
    onToggle: () -> Unit,
) {
    val imageBitmap = remember(apk.icon) {
        apk.icon?.toBitmap(width = 128, height = 128)?.asImageBitmap()
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(AppCardShape)
            .background(MaterialTheme.colorScheme.secondaryContainer)
            .clickable(onClick = onToggle)
            .padding(13.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        if (imageBitmap != null) {
            Image(
                bitmap = imageBitmap,
                contentDescription = apk.appName,
                modifier = Modifier.size(30.dp),
            )
        } else {
            Icon(
                painter = painterResource(R.drawable.ic_apk_cache),
                contentDescription = apk.appName,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(30.dp),
            )
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            Text(
                text = apk.appName.ifBlank { apk.path.substringAfterLast("/") },
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onBackground,
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = buildString {
                    append(apk.lastUsedLabel.ifBlank { stringResource(R.string.app_not_in_use) })
                    append("   ")
                    append((apk.sizeKb.toLong() * 1024L).formatStorageSize())
                },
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
internal fun ApkListShimmer(modifier: Modifier = Modifier) {
    // Window bounds so every row's placeholders share one sweep across the screen; with View
    // bounds each small block would run its own highlight and the rows would look out of step.
    val shimmer = rememberAppShimmer(ShimmerBounds.Window)

    LazyColumn(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(15.dp),
        userScrollEnabled = false,
    ) {
        items(10) {
            // The card itself stays static — only its contents shimmer.
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.secondaryContainer, AppCardShape)
                    .padding(13.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                ShimmerBlock(
                    modifier = Modifier
                        .size(30.dp)
                        .shimmer(shimmer),
                    corner = 8.dp,
                )

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .shimmer(shimmer),
                    verticalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    ShimmerBlock(
                        modifier = Modifier
                            .fillMaxWidth(0.5f)
                            .height(13.dp),
                    )
                    ShimmerBlock(
                        modifier = Modifier
                            .fillMaxWidth(0.7f)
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
internal fun UsageAccessRequiredHint(
    modifier: Modifier = Modifier,
    onAllowClick: () -> Unit,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(24.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = stringResource(R.string.usage_access_permission_required),
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                ),
            )
            Spacer(modifier = Modifier.size(16.dp))
            AnimatedButton(
                cornerRadius = 40.dp,
                onClick = onAllowClick,
            ) {
                Text(
                    text = stringResource(R.string.go),
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = Color.White,
                        fontWeight = FontWeight.SemiBold,
                    ),
                )
            }
        }
    }
}

@Composable
internal fun ApkEmptyHint(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(20.dp),
        contentAlignment = Alignment.TopCenter,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(AppCardShape)
                .background(MaterialTheme.colorScheme.secondaryContainer)
                .padding(13.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(15.dp),
        ) {
            Image(
                painter = painterResource(R.drawable.no_data),
                contentDescription = null,
                modifier = Modifier.size(34.dp),
            )
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                Text(
                    text = stringResource(R.string.no_data),
                    style = MaterialTheme.typography.titleSmall.copy(
                        color = MaterialTheme.colorScheme.onBackground,
                    ),
                )
                Text(
                    text = stringResource(
                        R.string.no_media_found,
                        stringResource(R.string.apk_files),
                    ),
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.Normal,
                        fontSize = 11.sp,
                    ),
                )
            }
        }
    }
}
