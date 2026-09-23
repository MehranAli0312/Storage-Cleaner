package com.phone.cleaner.junk.remover.storage.boost.ui.screens.calendar.components

import com.phone.cleaner.junk.remover.storage.boost.ui.common.GradientHeroSurface
import com.phone.cleaner.junk.remover.storage.boost.ui.common.heroTextStyle
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.duplicate.components.pressTilt
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.ui.common.InfoTipCard
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.duplicate.components.pressTilt
import com.phone.cleaner.junk.remover.storage.boost.domain.models.CalendarJunkCategory
import com.phone.cleaner.junk.remover.storage.boost.ui.common.bounceClick
import com.phone.cleaner.junk.remover.storage.boost.ui.models.Icon3DGlyphFit
import com.phone.cleaner.junk.remover.storage.boost.ui.models.Icon3DPalette
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.calendar.models.CalendarRowStatus
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.AppMainColor

private val AllowButtonShape = RoundedCornerShape(17.dp)

@Composable
internal fun CalendarAccessContent(
    onAllowClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item(key = "calendar_access_hero", contentType = "hero") {
            GradientHeroSurface(gradient = CalendarHubGradient, modifier = Modifier.pressTilt()) {
                Box(modifier = Modifier.padding(18.dp)) {
                    HeroHeadline(
                        caption = stringResource(R.string.calendar_access_caption),
                        title = stringResource(R.string.calendar_access_title),
                        body = stringResource(R.string.calendar_access_body),
                        iconRes = R.drawable.ic_tool_glyph_calendar_cleaner,
                        palette = Icon3DPalette.Indigo,
                        glyphFit = Icon3DGlyphFit.FullFace,
                        action = { AllowAccessButton(onClick = onAllowClick) },
                    )
                }
            }
        }
        item(key = "calendar_access_header", contentType = "header") {
            CalendarSectionTitle(
                title = stringResource(R.string.calendar_access_section),
                modifier = Modifier.padding(top = 8.dp),
            )
        }
        items(
            items = CalendarJunkCategory.entries,
            key = { "calendar_access_${it.name}" },
            contentType = { "calendar_row" },
        ) { category ->
            CalendarCategoryRow(
                category = category,
                status = CalendarRowStatus.Locked(hint = stringResource(category.accessHintRes)),
                onClick = onAllowClick,
            )
        }
        item(key = "calendar_access_tip", contentType = "tip") {
            InfoTipCard(
                iconRes = R.drawable.ic_hero_glyph_lock,
                title = stringResource(R.string.calendar_privacy_title),
                body = stringResource(R.string.calendar_privacy_body),
            )
        }
    }
}

private val CalendarJunkCategory.accessHintRes: Int
    get() = when (this) {
        CalendarJunkCategory.PAST -> R.string.calendar_hint_past_access
        CalendarJunkCategory.REPEATING -> R.string.calendar_hint_repeating
        CalendarJunkCategory.UNTITLED -> R.string.calendar_hint_untitled
    }

@Composable
private fun AllowAccessButton(onClick: () -> Unit) {
    Text(
        text = stringResource(R.string.calendar_access_button),
        modifier = Modifier
            .clip(AllowButtonShape)
            .background(Color.White)
            .bounceClick(onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 9.dp),
        style = heroTextStyle(fontSize = 13.sp, fontWeight = FontWeight.ExtraBold).copy(color = AppMainColor),
        maxLines = 1,
    )
}
