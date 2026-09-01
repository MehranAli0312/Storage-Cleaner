package com.phone.cleaner.junk.remover.storage.boost.ui.screens.calendar.components

import androidx.annotation.StringRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.domain.models.CalendarJunk
import com.phone.cleaner.junk.remover.storage.boost.domain.models.CalendarJunkCategory
import com.phone.cleaner.junk.remover.storage.boost.ui.common.bounceClick
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.AppMainColor

/** What each category is called and what it is, so the hub never has to classify anything. */
@get:StringRes
internal val CalendarJunkCategory.titleRes: Int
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

/**
 * The hub: one card per category that actually holds something.
 *
 * A category with nothing in it is left out rather than shown as a zero, because a card the
 * user can tap into an empty list is a dead end the count already ruled out.
 */
@Composable
internal fun CalendarCategoryCards(
    junk: CalendarJunk,
    onCategoryClick: (CalendarJunkCategory) -> Unit,
    modifier: Modifier = Modifier,
) {
    val categories = junk.byCategory.keys.toList()

    LazyColumn(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        items(categories, key = { it.name }) { category ->
            CalendarCategoryCard(
                category = category,
                count = junk.count(category),
                onClick = { onCategoryClick(category) },
            )
        }
    }
}

@Composable
private fun CalendarCategoryCard(
    category: CalendarJunkCategory,
    count: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(MaterialTheme.colorScheme.secondaryContainer)
            .bounceClick(onClick = onClick)
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Image(
            painter = painterResource(R.drawable.calendar_cleaner),
            contentDescription = null,
            modifier = Modifier.size(40.dp),
        )

        Spacer(Modifier.width(14.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(category.titleRes),
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = MaterialTheme.colorScheme.onBackground,
                ),
            )
            Text(
                text = stringResource(category.descriptionRes),
                modifier = Modifier.padding(top = 3.dp),
                style = MaterialTheme.typography.labelSmall.copy(
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f),
                    fontSize = 12.sp,
                ),
            )
        }

        Spacer(Modifier.width(10.dp))

        Text(
            text = stringResource(R.string.n_items, count),
            style = MaterialTheme.typography.labelLarge.copy(
                fontWeight = FontWeight.Medium,
                fontSize = 12.sp,
                color = AppMainColor,
            ),
        )

        Spacer(Modifier.width(8.dp))

        Icon(
            painter = painterResource(R.drawable.ic_arrow_forward),
            contentDescription = null,
            tint = AppMainColor,
            modifier = Modifier.size(16.dp),
        )
    }
}
