package com.phone.cleaner.junk.remover.storage.boost.ui.screens.filecleaner.components

import android.os.Environment
import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.os.ConfigurationCompat
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.domain.models.AllDocumentEntity
import com.phone.cleaner.junk.remover.storage.boost.ui.common.AppCheckbox
import com.phone.cleaner.junk.remover.storage.boost.ui.common.bounceClick
import com.phone.cleaner.junk.remover.storage.boost.ui.common.tileCardSurface
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.filecleaner.models.style
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.wacleaner.components.DocBadge
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.wacleaner.components.MAX_EXTENSION_LENGTH
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.wacleaner.components.shape
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.wacleaner.models.WaListPosition
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.wacleaner.models.shortDateLabel
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.AppTheme
import com.phone.cleaner.junk.remover.storage.boost.util.formatStorageSize
import java.io.File
import java.util.Locale

private val CardShape = RoundedCornerShape(24.dp)
private val RowHighlightShape = RoundedCornerShape(18.dp)

private val AllDocumentEntity.badgeLabel: String
    get() = fileExtension.trimStart('.').uppercase(Locale.ROOT).take(MAX_EXTENSION_LENGTH)

private val storageRootPath: String by lazy { Environment.getExternalStorageDirectory().absolutePath }

private val AllDocumentEntity.folderName: String?
    get() = File(path).parentFile
        ?.takeIf { it.absolutePath != storageRootPath }
        ?.name
        ?.takeIf { it.isNotBlank() }

@Composable
private fun AllDocumentEntity.locationMeta(locale: Locale): String {
    val date = shortDateLabel(dateModifiedRaw, locale)
    return folderName?.let { stringResource(R.string.wa_group_meta, it, date) } ?: date
}

@Composable
private fun currentLocale(): Locale =
    ConfigurationCompat.getLocales(LocalConfiguration.current)[0] ?: Locale.getDefault()

@Composable
internal fun FileLargestCard(
    items: List<AllDocumentEntity>,
    onOpen: (AllDocumentEntity) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (items.isEmpty()) return
    val locale = currentLocale()
    Column(
        modifier = modifier
            .fillMaxWidth()
            .tileCardSurface(CardShape)
            .padding(vertical = 4.dp),
    ) {
        items.forEachIndexed { index, doc ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .bounceClick { onOpen(doc) }
                    .padding(horizontal = 12.dp, vertical = 11.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                DocBadge(extension = doc.badgeLabel)
                Spacer(modifier = Modifier.width(12.dp))
                FileTexts(
                    name = doc.name,
                    meta = stringResource(
                        R.string.wa_group_meta,
                        stringResource(doc.documentType.style.titleRes),
                        doc.locationMeta(locale),
                    ),
                    modifier = Modifier.weight(1f),
                )
                Spacer(modifier = Modifier.width(10.dp))
                FileSize(bytes = doc.sizeInBytes)
            }
            if (index < items.lastIndex) {
                HorizontalDivider(
                    modifier = Modifier.padding(start = 68.dp, end = 16.dp),
                    color = AppTheme.extendedColors.stroke,
                )
            }
        }
    }
}

@Composable
internal fun FileSelectableRow(
    doc: AllDocumentEntity,
    position: WaListPosition,
    isSelected: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(position.shape())
            .background(MaterialTheme.colorScheme.secondaryContainer)
            .padding(horizontal = 6.dp, vertical = 3.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RowHighlightShape)
                .background(if (isSelected) AppTheme.extendedColors.softAccent else Color.Transparent)
                .combinedClickable(onClick = onToggle, onLongClick = onToggle)
                .padding(horizontal = 10.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            DocBadge(extension = doc.badgeLabel)
            Spacer(modifier = Modifier.width(12.dp))
            FileTexts(
                name = doc.name,
                meta = doc.locationMeta(currentLocale()),
                modifier = Modifier.weight(1f),
            )
            Spacer(modifier = Modifier.width(10.dp))
            FileSize(bytes = doc.sizeInBytes)
            Spacer(modifier = Modifier.width(12.dp))
            AppCheckbox(checked = isSelected, onCheckedChange = onToggle)
        }
    }
}

@Composable
private fun FileTexts(
    name: String,
    meta: String,
    modifier: Modifier = Modifier,
) {
    val colorScheme = MaterialTheme.colorScheme
    Column(modifier = modifier) {
        Text(
            text = name,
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
}

@Composable
private fun FileSize(bytes: Long) {
    Text(
        text = bytes.formatStorageSize(),
        style = MaterialTheme.typography.labelLarge.copy(
            fontSize = 12.5.sp,
            fontWeight = FontWeight.ExtraBold,
            color = MaterialTheme.colorScheme.onBackground,
        ),
        maxLines = 1,
    )
}
