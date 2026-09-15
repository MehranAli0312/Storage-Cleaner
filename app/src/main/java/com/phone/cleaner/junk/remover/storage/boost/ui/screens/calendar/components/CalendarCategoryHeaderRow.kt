package com.phone.cleaner.junk.remover.storage.boost.ui.screens.calendar.components

import androidx.annotation.StringRes
import androidx.compose.animation.core.animateFloatAsState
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.domain.models.CalendarJunkCategory
import com.phone.cleaner.junk.remover.storage.boost.ui.common.AppRadioButton
import com.phone.cleaner.junk.remover.storage.boost.ui.common.bounceClick
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.AppMainColor

@get:StringRes
private val CalendarJunkCategory.titleRes: Int
    get() = when (this) {
        CalendarJunkCategory.UNTITLED -> R.string.calendar_category_untitled
        CalendarJunkCategory.REPEATING -> R.string.calendar_category_repeating
        CalendarJunkCategory.PAST -> R.string.calendar_category_past
    }

@get:StringRes
private val CalendarJunkCategory.descriptionRes: Int
    get() = when (this) {
        CalendarJunkCategory.UNTITLED -> R.string.calendar_category_untitled_desc
        CalendarJunkCategory.REPEATING -> R.string.calendar_category_repeating_desc
        CalendarJunkCategory.PAST -> R.string.calendar_category_past_desc
    }

@Composable
internal fun CalendarCategoryHeaderRow(
    category: CalendarJunkCategory,
    count: Int,
    isExpanded: Boolean,
    isAllSelected: Boolean,
    onExpandClick: () -> Unit,
    onSelectAllClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val canExpand = count > 0
    val arrowRotation by animateFloatAsState(
        targetValue = if (isExpanded) 180f else 0f,
        label = "calendarCategoryArrowRotation",
    )

    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .then(if (canExpand) Modifier.bounceClick(onClick = onExpandClick) else Modifier),
            verticalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            Text(
                text = stringResource(category.titleRes),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onBackground,
                ),
            )

            Text(
                text = stringResource(category.descriptionRes),
                style = MaterialTheme.typography.labelSmall.copy(
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = FontWeight.Normal,
                    fontSize = 11.sp,
                ),
            )
        }

        if (canExpand) {
            Icon(
                painter = painterResource(R.drawable.ic_arrow_down),
                contentDescription = stringResource(category.titleRes),
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier
                    .size(24.dp)
                    .graphicsLayer { rotationZ = arrowRotation }
                    .bounceClick(onClick = onExpandClick),
            )
        }

        AppRadioButton(
            checked = isAllSelected,
            onCheckedChange = onSelectAllClick,
            enabled = canExpand,
        )
    }
}
