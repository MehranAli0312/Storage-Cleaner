package com.phone.cleaner.junk.remover.storage.boost.ui.screens.calendar.components

import com.phone.cleaner.junk.remover.storage.boost.ui.common.GradientHeroSurface
import com.phone.cleaner.junk.remover.storage.boost.ui.common.HERO_TRACK_ALPHA
import com.phone.cleaner.junk.remover.storage.boost.ui.common.HeroBodyText
import com.phone.cleaner.junk.remover.storage.boost.ui.common.HeroCaptionText
import com.phone.cleaner.junk.remover.storage.boost.ui.common.heroTextStyle
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.duplicate.components.pressTilt
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.duplicate.components.pressTilt
import com.phone.cleaner.junk.remover.storage.boost.domain.models.CalendarEvent
import com.phone.cleaner.junk.remover.storage.boost.domain.models.CalendarJunkCategory
import com.phone.cleaner.junk.remover.storage.boost.ui.common.bounceClick
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.calendar.models.CalendarEventSection
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.calendar.models.CalendarSectionHeader
import com.phone.cleaner.junk.remover.storage.boost.ui.common.listCardPosition
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.calendar.models.descriptionRes
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.calendar.models.palette
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.calendar.models.titleRes
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.calendar.models.toSections
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.states.CalendarCleanerUiState
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.AppTheme
import com.phone.cleaner.junk.remover.storage.boost.util.bidiIsolate
import java.text.NumberFormat
import java.util.Locale

private val ChipShape = RoundedCornerShape(16.dp)
private val RingSize = 60.dp
private const val UNIT_ALPHA = 0.9f
private const val FULL_SWEEP = 360f
private const val START_ANGLE = -90f

@Composable
internal fun CalendarCategoryDetail(
    category: CalendarJunkCategory,
    uiState: CalendarCleanerUiState,
    onEventClick: (Long) -> Unit,
    onEventLongClick: (CalendarEvent) -> Unit,
    onSectionToggle: (List<Long>) -> Unit,
    onAccountSelect: (String?) -> Unit,
    modifier: Modifier = Modifier,
) {
    val accent = category.palette.end
    val visibleEvents = uiState.visibleEvents(category)
    val sections = remember(visibleEvents, category) { visibleEvents.toSections(category) }
    val accounts = remember(uiState.junk, category) { uiState.accountsIn(category) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 24.dp),
    ) {
        item(key = "calendar_detail_hero", contentType = "hero") {
            DetailHero(
                category = category,
                total = uiState.junk.count(category),
                selected = uiState.selectedCount(category),
            )
        }
        if (accounts.size > 1) {
            item(key = "calendar_detail_accounts", contentType = "accounts") {
                AccountChips(
                    total = uiState.junk.count(category),
                    accounts = accounts,
                    selectedAccount = uiState.accountFilter,
                    onAccountSelect = onAccountSelect,
                    modifier = Modifier.padding(top = 16.dp),
                )
            }
        }
        sections.forEach { section ->
            item(key = "calendar_header_${section.key}", contentType = "section_header") {
                SectionHeader(
                    section = section,
                    allSelected = uiState.areAllSelected(section.events),
                    onToggle = { onSectionToggle(section.events.map { it.id }) },
                    modifier = Modifier.padding(top = 20.dp, bottom = 8.dp),
                )
            }
            itemsIndexed(
                items = section.events,
                key = { _, event -> "calendar_event_${event.id}" },
                contentType = { _, _ -> "calendar_event" },
            ) { index, event ->
                CalendarEventRow(
                    event = event,
                    accent = accent,
                    isSelected = event.id in uiState.selectedIds,
                    position = listCardPosition(index, section.events.size),
                    onClick = { onEventClick(event.id) },
                    onLongClick = { onEventLongClick(event) },
                )
            }
        }
    }
}

@Composable
private fun DetailHero(
    category: CalendarJunkCategory,
    total: Int,
    selected: Int,
) {
    val numberFormat = NumberFormat.getIntegerInstance()
    val progress by animateFloatAsState(
        targetValue = if (total > 0) selected.toFloat() / total else 0f,
        label = "calendarDetailProgress",
    )
    GradientHeroSurface(
        gradient = listOf(category.palette.start, category.palette.end),
        modifier = Modifier.pressTilt(),
    ) {
        Row(
            modifier = Modifier.padding(18.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                HeroCaptionText(text = stringResource(category.titleRes))
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        text = numberFormat.format(selected),
                        style = heroTextStyle(fontSize = 30.sp, fontWeight = FontWeight.Black),
                        maxLines = 1,
                    )
                    Text(
                        text = stringResource(R.string.calendar_detail_of_total, numberFormat.format(total)),
                        modifier = Modifier.padding(start = 6.dp, bottom = 6.dp),
                        style = heroTextStyle(fontSize = 14.sp, fontWeight = FontWeight.Bold, alpha = UNIT_ALPHA),
                        maxLines = 1,
                    )
                }
                HeroBodyText(text = stringResource(category.descriptionRes), maxLines = 2)
            }
            SelectionRing(progress = progress)
        }
    }
}

@Composable
private fun SelectionRing(progress: Float) {
    val percent = remember(progress) { NumberFormat.getPercentInstance().format(progress) }
    Box(
        modifier = Modifier
            .padding(start = 12.dp)
            .size(RingSize),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val stroke = 6.dp.toPx()
            drawCircle(
                color = Color.White.copy(alpha = HERO_TRACK_ALPHA),
                radius = (size.minDimension - stroke) / 2f,
                style = Stroke(width = stroke),
            )
            drawArc(
                color = Color.White,
                startAngle = START_ANGLE,
                sweepAngle = FULL_SWEEP * progress,
                useCenter = false,
                topLeft = Offset(stroke / 2f, stroke / 2f),
                size = Size(size.width - stroke, size.height - stroke),
                style = Stroke(width = stroke, cap = StrokeCap.Round),
            )
        }
        Text(
            text = percent,
            style = heroTextStyle(fontSize = 12.sp, fontWeight = FontWeight.ExtraBold),
            maxLines = 1,
        )
    }
}

@Composable
private fun AccountChips(
    total: Int,
    accounts: List<Pair<String, Int>>,
    selectedAccount: String?,
    onAccountSelect: (String?) -> Unit,
    modifier: Modifier = Modifier,
) {
    val numberFormat = NumberFormat.getIntegerInstance()
    LazyRow(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        item(key = "account_all") {
            FilterChip(
                label = stringResource(R.string.calendar_filter_all, numberFormat.format(total)),
                selected = selectedAccount == null,
                onClick = { onAccountSelect(null) },
            )
        }
        items(items = accounts, key = { "account_${it.first}" }) { (account, count) ->
            FilterChip(
                label = stringResource(
                    R.string.calendar_filter_account,
                    account.ifBlank { stringResource(R.string.calendar_device_account) }.bidiIsolate(),
                    numberFormat.format(count),
                ),
                selected = selectedAccount == account,
                onClick = { onAccountSelect(account) },
            )
        }
    }
}

@Composable
private fun FilterChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val colorScheme = MaterialTheme.colorScheme
    Text(
        text = label,
        modifier = Modifier
            .clip(ChipShape)
            .background(if (selected) colorScheme.onBackground else colorScheme.secondaryContainer)
            .border(
                width = 1.dp,
                color = if (selected) Color.Transparent else AppTheme.extendedColors.cardBorder,
                shape = ChipShape,
            )
            .bounceClick(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 8.dp),
        style = MaterialTheme.typography.labelMedium.copy(
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = if (selected) colorScheme.background else colorScheme.onBackground,
        ),
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
    )
}

@Composable
private fun SectionHeader(
    section: CalendarEventSection,
    allSelected: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val title = when (val header = section.header) {
        is CalendarSectionHeader.Month -> rememberMonthYearLabel(header.monthStartMs)
        is CalendarSectionHeader.Frequency -> stringResource(header.frequency.titleRes)
    }
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(
                R.string.calendar_section_count,
                title.uppercase(Locale.getDefault()),
                NumberFormat.getIntegerInstance().format(section.events.size),
            ),
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.labelMedium.copy(
                fontSize = 11.5.sp,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                letterSpacing = 0.8.sp,
            ),
            maxLines = 1,
        )
        Text(
            text = stringResource(if (allSelected) R.string.calendar_deselect_group else R.string.calendar_select_group),
            modifier = Modifier.bounceClick(onClick = onToggle),
            style = MaterialTheme.typography.labelMedium.copy(
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
            ),
            maxLines = 1,
        )
    }
}
