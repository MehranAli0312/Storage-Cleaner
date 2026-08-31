package com.example.alldoccompose.ui.screens.process.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.drawable.toBitmap
import com.example.alldoccompose.R
import com.example.alldoccompose.domain.models.AppInfo
import com.example.alldoccompose.ui.common.bounceClick
import com.example.alldoccompose.ui.screens.process.data.ProcessManagerPropertyAction
import com.example.alldoccompose.ui.screens.process.data.ProcessManagerPropertyInfoRow
import com.example.alldoccompose.ui.screens.process.data.formattedChangedLabel
import com.example.alldoccompose.ui.screens.process.data.formattedSizeParts
import com.example.alldoccompose.ui.screens.process.data.formattedVersionName
import com.example.alldoccompose.ui.theme.topRound

private val CardShape = RoundedCornerShape(12.dp)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun ProcessManagerPropertiesSheet(
    app: AppInfo?,
    onDismiss: () -> Unit,
    onAction: (ProcessManagerPropertyAction) -> Unit,
) {
    if (app == null) return

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val imageBitmap = remember(app.icon) {
        app.icon?.toBitmap(width = 128, height = 128)?.asImageBitmap()
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = topRound,
        containerColor = MaterialTheme.colorScheme.background,
        dragHandle = null,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 20.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.properties),
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground,
                    ),
                    modifier = Modifier.weight(1f),
                )
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.onSurfaceVariant)
                        .bounceClick(onClick = onDismiss),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_close),
                        contentDescription = stringResource(R.string.close),
                        tint = Color.White,
                        modifier = Modifier.size(16.dp),
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (imageBitmap != null) {
                    Image(
                        bitmap = imageBitmap,
                        contentDescription = app.appName,
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(8.dp)),
                    )
                } else {
                    Icon(
                        painter = painterResource(R.drawable.ic_junk_installed_apk),
                        contentDescription = app.appName,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(36.dp),
                    )
                }

                Spacer(modifier = Modifier.width(14.dp))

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
                    if (app.packageName.isNotBlank()) {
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
            }

            Spacer(modifier = Modifier.height(16.dp))
            ProcessManagerPropertiesInfoCard(app = app)
            Spacer(modifier = Modifier.height(10.dp))
            ProcessManagerPropertiesActionCard(onAction = onAction)
            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
private fun ProcessManagerPropertiesInfoCard(
    app: AppInfo,
    modifier: Modifier = Modifier,
) {
    val unavailable = stringResource(R.string.value_unavailable)
    val hasVersion = app.versionName.isNotBlank() || app.versionCode > 0L
    val sizeParts = app.formattedSizeParts()
    val rows = listOf(
        ProcessManagerPropertyInfoRow(
            iconRes = R.drawable.ic_type_bg,
            titleRes = R.string.property_type,
            value = stringResource(
                if (app.isSystemApp) {
                    R.string.property_system_app_type
                } else {
                    R.string.property_app_type
                },
            ),
        ),
        ProcessManagerPropertyInfoRow(
            iconRes = R.drawable.app_version,
            titleRes = R.string.property_version,
            value = if (hasVersion) {
                stringResource(
                    R.string.property_version_value,
                    app.formattedVersionName(unavailable),
                    app.versionCode,
                )
            } else {
                unavailable
            },
        ),
        ProcessManagerPropertyInfoRow(
            iconRes = R.drawable.ic_size_bg,
            titleRes = R.string.property_size,
            value = stringResource(
                R.string.property_size_value,
                sizeParts.first,
                sizeParts.second,
            ),
        ),
        ProcessManagerPropertyInfoRow(
            iconRes = R.drawable.ic_changed_bg,
            titleRes = R.string.property_changed,
            value = app.formattedChangedLabel(unavailable),
        ),
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(CardShape)
            .background(MaterialTheme.colorScheme.secondaryContainer),
    ) {
        rows.forEachIndexed { index, row ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    painter = painterResource(row.iconRes),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                )

                Spacer(modifier = Modifier.width(16.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(row.titleRes),
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onBackground,
                        ),
                    )
                    Spacer(Modifier.height(5.dp))
                    Text(
                        text = row.value,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Normal,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        ),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            if (index < rows.lastIndex) {
                PropertyRowDivider()
            }
        }
    }
}

@Composable
private fun ProcessManagerPropertiesActionCard(
    onAction: (ProcessManagerPropertyAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    val actions = ProcessManagerPropertyAction.entries
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(CardShape)
            .background(MaterialTheme.colorScheme.secondaryContainer),
    ) {
        actions.forEachIndexed { index, action ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .bounceClick { onAction(action) }
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    painter = painterResource(action.iconRes),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                )
                Spacer(modifier = Modifier.width(16.dp))
                Text(
                    text = stringResource(action.titleRes),
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onBackground,
                    ),
                    modifier = Modifier.weight(1f),
                )
                Icon(
                    painter = painterResource(R.drawable.ic_setting_chevron),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            if (index < actions.lastIndex) {
                PropertyRowDivider()
            }
        }
    }
}

@Composable
private fun PropertyRowDivider() {
    HorizontalDivider(
        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
        thickness = 0.5.dp,
    )
}
