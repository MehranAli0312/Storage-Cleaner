package com.example.alldoccompose.ui.screens.process.components

import androidx.annotation.StringRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.drawable.toBitmap
import androidx.compose.runtime.remember
import com.example.alldoccompose.R
import com.example.alldoccompose.domain.models.AppInfo
import com.example.alldoccompose.ui.common.AppCheckbox
import com.example.alldoccompose.ui.common.bounceClick

private val GroupCorner = 12.dp

@Composable
internal fun ProcessManagerAppList(
    installedApps: List<AppInfo>,
    systemApps: List<AppInfo>,
    vitalApps: List<AppInfo>,
    selectedPackages: Set<String>,
    onToggle: (String) -> Unit,
    onMenuClick: (AppInfo) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 16.dp),
    ) {
        processManagerAppGroup(
            keyPrefix = "installed",
            titleRes = R.string.apps,
            apps = installedApps,
            selectedPackages = selectedPackages,
            enabled = true,
            showPackageName = true,
            onToggle = onToggle,
            onMenuClick = onMenuClick,
            showTopSpacing = false,
        )
        processManagerAppGroup(
            keyPrefix = "system",
            titleRes = R.string.system_apps,
            apps = systemApps,
            selectedPackages = selectedPackages,
            enabled = true,
            showPackageName = false,
            onToggle = onToggle,
            onMenuClick = onMenuClick,
            showTopSpacing = installedApps.isNotEmpty(),
        )
        processManagerAppGroup(
            keyPrefix = "vital",
            titleRes = R.string.vital_apps,
            apps = vitalApps,
            selectedPackages = selectedPackages,
            enabled = false,
            showPackageName = false,
            onToggle = onToggle,
            onMenuClick = onMenuClick,
            showTopSpacing = installedApps.isNotEmpty() || systemApps.isNotEmpty(),
        )
    }
}

/**
 * One titled section drawn as a single rounded card. Rows stay separate lazy items — the card
 * look comes from rounding only the first and last row — so long lists still virtualize.
 */
private fun LazyListScope.processManagerAppGroup(
    keyPrefix: String,
    @StringRes titleRes: Int,
    apps: List<AppInfo>,
    selectedPackages: Set<String>,
    enabled: Boolean,
    showPackageName: Boolean,
    onToggle: (String) -> Unit,
    onMenuClick: (AppInfo) -> Unit,
    showTopSpacing: Boolean,
) {
    if (apps.isEmpty()) return

    item(key = "${keyPrefix}_header") {
        Text(
            text = stringResource(titleRes),
            style = MaterialTheme.typography.titleSmall.copy(
                fontSize = 15.sp,
                color = MaterialTheme.colorScheme.onBackground,
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = if (showTopSpacing) 18.dp else 12.dp, bottom = 10.dp),
        )
    }

    itemsIndexed(
        items = apps,
        key = { _, app -> "$keyPrefix:${app.packageName.ifBlank { app.path }}" },
        contentType = { _, _ -> "process_app" },
    ) { index, app ->
        ProcessManagerAppRow(
            app = app,
            isSelected = enabled && app.packageName in selectedPackages,
            enabled = enabled,
            showPackageName = showPackageName,
            showDivider = index != apps.lastIndex,
            onToggle = { onToggle(app.packageName) },
            onMenuClick = { onMenuClick(app) },
            modifier = Modifier.groupCardSurface(
                isFirst = index == 0,
                isLast = index == apps.lastIndex,
            ),
        )
    }
}

@Composable
private fun ProcessManagerAppRow(
    app: AppInfo,
    isSelected: Boolean,
    enabled: Boolean,
    showPackageName: Boolean,
    showDivider: Boolean,
    onToggle: () -> Unit,
    onMenuClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val imageBitmap = remember(app.icon) {
        app.icon?.toBitmap(width = 128, height = 128)?.asImageBitmap()
    }

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .then(if (enabled) Modifier.clickable(onClick = onToggle) else Modifier)
                .padding(horizontal = 13.dp, vertical = 13.dp)
                // Vital apps are shown for context only, so the whole row reads as inactive.
                .alpha(if (enabled) 1f else 0.42f),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AppCheckbox(
                checked = isSelected,
                onCheckedChange = onToggle,
                enabled = enabled,
            )

            Spacer(modifier = Modifier.width(14.dp))

            if (imageBitmap != null) {
                Image(
                    bitmap = imageBitmap,
                    contentDescription = app.appName,
                    modifier = Modifier
                        .size(30.dp)
                        .clip(RoundedCornerShape(6.dp)),
                )
            } else {
                Icon(
                    painter = painterResource(R.drawable.ic_junk_installed_apk),
                    contentDescription = app.appName,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(30.dp),
                )
            }

            Spacer(modifier = Modifier.width(10.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = app.appName.ifBlank { app.packageName },
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onBackground,
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (showPackageName && app.packageName.isNotBlank()) {
                    Text(
                        text = app.packageName,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Normal,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(top = 3.dp),
                    )
                }
            }

            Icon(
                painter = painterResource(R.drawable.ic_more_vert),
                contentDescription = stringResource(R.string.more_options),
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.bounceClick(onClick = onMenuClick),
            )
        }

        if (showDivider) {
            HorizontalDivider(
                modifier = Modifier.padding(horizontal = 13.dp),
                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
                thickness = 0.5.dp,
            )
        }
    }
}

@Composable
private fun Modifier.groupCardSurface(isFirst: Boolean, isLast: Boolean): Modifier {
    val topRadius = if (isFirst) GroupCorner else 0.dp
    val bottomRadius = if (isLast) GroupCorner else 0.dp
    return this
        .clip(
            RoundedCornerShape(
                topStart = topRadius,
                topEnd = topRadius,
                bottomStart = bottomRadius,
                bottomEnd = bottomRadius,
            ),
        )
        .background(MaterialTheme.colorScheme.secondaryContainer)
}
