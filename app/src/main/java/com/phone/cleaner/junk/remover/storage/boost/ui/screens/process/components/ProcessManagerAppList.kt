package com.phone.cleaner.junk.remover.storage.boost.ui.screens.process.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.drawable.toBitmap
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.domain.models.AppInfo
import com.phone.cleaner.junk.remover.storage.boost.ui.common.AppCheckbox
import com.phone.cleaner.junk.remover.storage.boost.ui.common.bounceClick
import com.phone.cleaner.junk.remover.storage.boost.util.formatStorageSize

private val AppCardShape = RoundedCornerShape(12.dp)

@Composable
internal fun ProcessManagerAppList(
    apps: List<AppInfo>,
    selectedPackages: Set<String>,
    onToggle: (String) -> Unit,
    onMenuClick: (AppInfo) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(15.dp),
    ) {
        items(
            items = apps,
            key = { app -> app.packageName.ifBlank { app.path } },
            contentType = { "process_app" },
        ) { app ->
            ProcessManagerAppRow(
                app = app,
                isSelected = app.packageName in selectedPackages,
                onToggle = { onToggle(app.packageName) },
                onMenuClick = { onMenuClick(app) },
            )
        }
    }
}

@Composable
private fun ProcessManagerAppRow(
    app: AppInfo,
    isSelected: Boolean,
    onToggle: () -> Unit,
    onMenuClick: () -> Unit,
) {
    val imageBitmap = remember(app.icon) {
        app.icon?.toBitmap(width = 128, height = 128)?.asImageBitmap()
    }
    val notInUseLabel = stringResource(R.string.app_not_in_use)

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
                contentDescription = app.appName,
                modifier = Modifier.size(30.dp),
            )
        } else {
            Icon(
                painter = painterResource(R.drawable.ic_junk_installed_apk),
                contentDescription = app.appName,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(30.dp),
            )
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            Text(
                text = app.appName.ifBlank { app.packageName },
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onBackground,
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = buildString {
                    append(app.lastUsedLabel.ifBlank { notInUseLabel })
                    append("   ")
                    append((app.sizeKb.toLong() * 1024L).formatStorageSize())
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

        Icon(
            painter = painterResource(R.drawable.ic_more_vert),
            contentDescription = stringResource(R.string.more_options),
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.bounceClick(onClick = onMenuClick),
        )

        AppCheckbox(
            checked = isSelected,
            onCheckedChange = onToggle,
        )
    }
}
