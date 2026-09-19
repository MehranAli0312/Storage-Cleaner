package com.phone.cleaner.junk.remover.storage.boost.ui.common.junk

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.domain.models.JunkCategory
import com.phone.cleaner.junk.remover.storage.boost.ui.common.AppRadioButton
import com.phone.cleaner.junk.remover.storage.boost.ui.common.bounceClick
import com.phone.cleaner.junk.remover.storage.boost.util.formatStorageSize

@Composable
fun JunkCategoryHeaderRow(
    category: JunkCategory,
    onExpandClick: () -> Unit,
    onSelectAllClick: () -> Unit,
    modifier: Modifier = Modifier,
    isLocked: Boolean = false,
    showSize: Boolean = true,
    onLockedClick: () -> Unit = {},
) {
    val canExpand = !isLocked && category.type.isExpandable && category.items.isNotEmpty()
    val arrowRotation by animateFloatAsState(
        targetValue = if (category.isExpanded) 180f else 0f,
        label = "categoryArrowRotation",
    )

    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(30.dp),
    ) {
        AppRadioButton(
            checked = category.isAllSelected,
            onCheckedChange = onSelectAllClick,
        )
        Column(
            modifier = Modifier
                .weight(1f)
                .then(
                    when {
                        isLocked -> Modifier.bounceClick(onClick = onLockedClick)
                        canExpand -> Modifier.bounceClick(onClick = onExpandClick)
                        else -> Modifier
                    },
                ),
            verticalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            Text(
                modifier = Modifier.then(
                    if (canExpand) {
                        Modifier.basicMarquee(
                            iterations = Int.MAX_VALUE,
                            initialDelayMillis = 1_500,
                            repeatDelayMillis = 1_500,
                        )
                    } else {
                        Modifier
                    },
                ),
                maxLines = 1,
                textAlign = TextAlign.Start,
                text = stringResource(category.type.titleRes),
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onBackground,
                ),
            )

            val subtitle = when {
                showSize && category.items.isNotEmpty() -> stringResource(
                    R.string.junk_category_summary,
                    category.selectedSizeBytes.formatStorageSize(),
                    category.totalSizeBytes.formatStorageSize(),
                    pluralStringResource(
                        R.plurals.junk_category_item_count,
                        category.items.size,
                        category.selectedIds.size,
                        category.items.size,
                    ),
                )

                else -> category.type.subtitleRes?.let { stringResource(it) }
            }

            if (subtitle != null) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.Normal,
                        fontSize = 11.sp,
                    ),
                )
            }
        }

        if (isLocked) {
            Icon(
                painter = painterResource(R.drawable.ic_warning),
                contentDescription = stringResource(R.string.permission_needed),
                tint = MaterialTheme.colorScheme.error,
                modifier = Modifier
                    .size(24.dp)
                    .bounceClick(onClick = onLockedClick),
            )
        } else if (canExpand) {
            Icon(
                painter = painterResource(R.drawable.ic_arrow_down),
                contentDescription = stringResource(category.type.titleRes),
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier
                    .size(24.dp)
                    .graphicsLayer { rotationZ = arrowRotation }
                    .bounceClick(onClick = onExpandClick),
            )
        }
    }
}
