package com.phone.cleaner.junk.remover.storage.boost.ui.screens.calendar.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.ui.common.InfoTipCard
import com.phone.cleaner.junk.remover.storage.boost.domain.models.CalendarJunkCategory
import com.phone.cleaner.junk.remover.storage.boost.ui.common.AnimatedButton
import com.phone.cleaner.junk.remover.storage.boost.ui.common.bounceClick
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.calendar.models.CalendarRowStatus
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.states.CalendarCleanerUiState
import java.text.NumberFormat

private val SecondaryButtonShape = RoundedCornerShape(27.dp)
private const val SECONDARY_BORDER_ALPHA = 0.35f

@Composable
internal fun CalendarHubContent(
    uiState: CalendarCleanerUiState,
    showSmartClean: Boolean,
    onCategoryClick: (CalendarJunkCategory) -> Unit,
    onSmartCleanClick: () -> Unit,
    onScanAgainClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val categories = CalendarJunkCategory.entries.sortedByDescending { uiState.junk.count(it) }
    val isClean = !uiState.isLoading && uiState.totalCount == 0
    val pastCount = uiState.junk.count(CalendarJunkCategory.PAST)

    Column(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item(key = "calendar_hub_hero", contentType = "hero") {
                CalendarHubHero(uiState = uiState)
            }
            item(key = "calendar_hub_header", contentType = "header") {
                CalendarSectionTitle(
                    title = stringResource(R.string.calendar_hub_section),
                    trailing = if (uiState.totalCount > 0) stringResource(R.string.calendar_hub_sort_hint) else null,
                    modifier = Modifier.padding(top = 8.dp),
                )
            }
            items(
                items = categories,
                key = { "calendar_row_${it.name}" },
                contentType = { "calendar_row" },
            ) { category ->
                CalendarCategoryRow(
                    category = category,
                    status = rememberRowStatus(uiState = uiState, category = category),
                    onClick = { onCategoryClick(category) },
                )
            }
            item(key = "calendar_hub_tip", contentType = "tip") {
                when {
                    uiState.isLoading -> InfoTipCard(
                        iconRes = R.drawable.ic_hero_glyph_lock,
                        title = stringResource(R.string.calendar_tip_scan_title),
                        body = stringResource(R.string.calendar_tip_scan_body),
                    )

                    isClean -> InfoTipCard(
                        iconRes = R.drawable.ic_hero_sparkle,
                        title = stringResource(R.string.calendar_clean_tip_title),
                        body = stringResource(R.string.calendar_clean_tip_body),
                    )

                    else -> InfoTipCard(
                        iconRes = R.drawable.ic_hero_sparkle,
                        title = stringResource(R.string.calendar_tip_peek_title),
                        body = stringResource(R.string.calendar_tip_peek_body),
                    )
                }
            }
        }

        AnimatedVisibility(
            visible = showSmartClean && pastCount > 0,
            enter = fadeIn() + slideInVertically { it },
            exit = fadeOut() + slideOutVertically { it },
        ) {
            AnimatedButton(horizontal = 16.dp, onClick = onSmartCleanClick) {
                SmartCleanLabel(pastCount = pastCount)
            }
        }

        if (isClean) {
            ScanAgainButton(onClick = onScanAgainClick)
        }
    }
}

@Composable
private fun rememberRowStatus(
    uiState: CalendarCleanerUiState,
    category: CalendarJunkCategory,
): CalendarRowStatus {
    val count = uiState.junk.count(category)
    return when {
        uiState.isLoading && count == 0 -> CalendarRowStatus.Scanning
        count == 0 -> CalendarRowStatus.Clean
        else -> CalendarRowStatus.Found(count = count, hint = categoryHint(uiState, category))
    }
}

@Composable
private fun categoryHint(uiState: CalendarCleanerUiState, category: CalendarJunkCategory): String =
    when (category) {
        CalendarJunkCategory.PAST -> {
            val oldestMs = uiState.junk.events(category).minOf { it.startMs }
            stringResource(R.string.calendar_hint_past, rememberShortMonthYearLabel(oldestMs))
        }

        CalendarJunkCategory.REPEATING -> stringResource(R.string.calendar_hint_repeating)
        CalendarJunkCategory.UNTITLED -> stringResource(R.string.calendar_hint_untitled)
    }

@Composable
private fun SmartCleanLabel(pastCount: Int) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            painter = painterResource(R.drawable.ic_hero_sparkle),
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier
                .padding(end = 8.dp)
                .size(16.dp),
        )
        Text(
            text = pluralStringResource(
                R.plurals.calendar_smart_clean,
                pastCount,
                NumberFormat.getIntegerInstance().format(pastCount),
            ),
            style = MaterialTheme.typography.titleMedium.copy(
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
            ),
            maxLines = 1,
        )
    }
}

@Composable
private fun ScanAgainButton(onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .padding(horizontal = 16.dp, vertical = 10.dp)
            .fillMaxWidth()
            .height(54.dp)
            .border(
                width = 1.2.dp,
                color = MaterialTheme.colorScheme.primary.copy(alpha = SECONDARY_BORDER_ALPHA),
                shape = SecondaryButtonShape,
            )
            .bounceClick(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = stringResource(R.string.calendar_scan_again),
            style = MaterialTheme.typography.titleMedium.copy(
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
            ),
        )
    }
}

@Composable
internal fun CalendarSectionTitle(
    title: String,
    modifier: Modifier = Modifier,
    trailing: String? = null,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = title,
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.titleMedium.copy(
                fontSize = 16.sp,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onBackground,
            ),
            maxLines = 1,
        )
        if (trailing != null) {
            Text(
                text = trailing,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                ),
                maxLines = 1,
            )
        }
    }
}
