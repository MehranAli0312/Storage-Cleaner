package com.phone.cleaner.junk.remover.storage.boost.ui.screens.wacleaner.components

import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.os.ConfigurationCompat
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.domain.models.WhatsAppMediaEntity
import com.phone.cleaner.junk.remover.storage.boost.ui.common.AppCheckbox
import com.phone.cleaner.junk.remover.storage.boost.ui.common.Icon3D
import com.phone.cleaner.junk.remover.storage.boost.ui.common.SelectableMediaTile
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.wacleaner.models.WaListPosition
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.wacleaner.models.durationLabel
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.wacleaner.models.shortDate
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.wacleaner.models.style
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.AppTheme
import com.phone.cleaner.junk.remover.storage.boost.util.WhatsAppMediaType
import com.phone.cleaner.junk.remover.storage.boost.util.formatStorageSize
import java.io.File
import java.util.Locale

private val RowHighlightShape = RoundedCornerShape(18.dp)
private val DocBadgeShape = RoundedCornerShape(12.dp)
private val ListCornerRadius = 24.dp
internal const val MAX_EXTENSION_LENGTH = 4

@Composable
internal fun WaMediaTile(
    entity: WhatsAppMediaEntity,
    isSelected: Boolean,
    isSelectionMode: Boolean,
    onToggle: () -> Unit,
    onOpen: () -> Unit,
    modifier: Modifier = Modifier,
) {
    SelectableMediaTile(
        model = entity.previewModel,
        name = entity.name,
        sizeInBytes = entity.sizeInBytes,
        isVideo = entity.mediaType == WhatsAppMediaType.VIDEO,
        durationLabel = entity.durationLabel,
        isSelected = isSelected,
        isSelectionMode = isSelectionMode,
        onToggle = onToggle,
        onOpen = onOpen,
        modifier = modifier,
    )
}

@Composable
internal fun WaFileRow(
    entity: WhatsAppMediaEntity,
    position: WaListPosition,
    isSelected: Boolean,
    isSelectionMode: Boolean,
    onToggle: () -> Unit,
    onOpen: (() -> Unit)?,
    modifier: Modifier = Modifier,
) {
    val colorScheme = MaterialTheme.colorScheme
    val locale = ConfigurationCompat.getLocales(LocalConfiguration.current)[0] ?: Locale.getDefault()
    val extension = File(entity.path).extension.uppercase(Locale.ROOT).take(MAX_EXTENSION_LENGTH)
    val date = entity.shortDate(locale)
    val meta = when (entity.mediaType) {
        WhatsAppMediaType.DOCUMENT -> stringResource(
            R.string.wa_file_meta,
            extension,
            stringResource(if (entity.isSent) R.string.wa_sent else R.string.wa_received),
            date,
        )

        else -> entity.durationLabel?.let { stringResource(R.string.wa_group_meta, it, date) } ?: date
    }
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(position.shape())
            .background(colorScheme.secondaryContainer)
            .padding(horizontal = 6.dp, vertical = 3.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RowHighlightShape)
                .background(if (isSelected) AppTheme.extendedColors.softAccent else Color.Transparent)
                .combinedClickable(
                    onClick = if (isSelectionMode || onOpen == null) onToggle else onOpen,
                    onLongClick = onToggle,
                )
                .padding(horizontal = 10.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (entity.mediaType == WhatsAppMediaType.DOCUMENT) {
                DocBadge(extension = extension)
            } else {
                AudioBadge(entity = entity)
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = entity.name,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = colorScheme.onBackground,
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.MiddleEllipsis,
                )
                Text(
                    text = meta,
                    modifier = Modifier.padding(top = 3.dp).basicMarquee(),
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Medium,
                        color = colorScheme.onSurfaceVariant,
                    ),
                    maxLines = 1,
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = entity.sizeInBytes.formatStorageSize(),
                style = MaterialTheme.typography.labelLarge.copy(
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = colorScheme.onBackground,
                ),
                maxLines = 1,
            )
            Spacer(modifier = Modifier.width(12.dp))
            AppCheckbox(checked = isSelected, onCheckedChange = onToggle)
        }
    }
}

@Composable
private fun AudioBadge(entity: WhatsAppMediaEntity) {
    val style = entity.mediaType.style
    Box(modifier = Modifier.size(width = 50.dp, height = 46.dp)) {
        Icon3D(iconRes = style.glyphRes, palette = style.palette, size = 42.dp)
        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .size(20.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primary)
                .border(2.dp, MaterialTheme.colorScheme.secondaryContainer, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_play_triangle),
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(8.dp),
            )
        }
    }
}

@Composable
internal fun DocBadge(extension: String) {
    val (background, content) = docBadgeColors(extension)
    Box(
        modifier = Modifier
            .size(width = 44.dp, height = 46.dp)
            .clip(DocBadgeShape)
            .background(background),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = extension,
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 10.5.sp,
                fontWeight = FontWeight.Black,
                color = content,
            ),
            maxLines = 1,
        )
    }
}

@Composable
private fun docBadgeColors(extension: String): Pair<Color, Color> {
    val colors = AppTheme.extendedColors
    val error = MaterialTheme.colorScheme.error
    return when (extension) {
        "PDF" -> error.copy(alpha = 0.12f) to error
        "XLS", "XLSX", "CSV" -> colors.softAccentGreen to colors.onSoftAccentGreen
        "DOC", "DOCX", "TXT" -> colors.softAccent to colors.onSoftAccent
        "PPT", "PPTX" -> colors.softAccentOrange to colors.onSoftAccentOrange
        else -> colors.mutedBackground to MaterialTheme.colorScheme.onSurfaceVariant
    }
}

internal fun WaListPosition.shape(): Shape = when (this) {
    WaListPosition.SINGLE -> RoundedCornerShape(ListCornerRadius)
    WaListPosition.FIRST -> RoundedCornerShape(topStart = ListCornerRadius, topEnd = ListCornerRadius)
    WaListPosition.MIDDLE -> RoundedCornerShape(0.dp)
    WaListPosition.LAST -> RoundedCornerShape(bottomStart = ListCornerRadius, bottomEnd = ListCornerRadius)
}
