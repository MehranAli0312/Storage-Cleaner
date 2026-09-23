package com.phone.cleaner.junk.remover.storage.boost.ui.screens.calendar.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import com.phone.cleaner.junk.remover.storage.boost.domain.models.CalendarEvent
import com.phone.cleaner.junk.remover.storage.boost.domain.models.CalendarJunkCategory
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.calendar.models.CalendarPage
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.states.CalendarCleanerUiState

private const val SLIDE_DIVISOR = 4
private const val ENTER_SCALE = 0.96f

@Composable
internal fun CalendarContent(
    page: CalendarPage,
    uiState: CalendarCleanerUiState,
    onAllowAccessClick: () -> Unit,
    onCategoryClick: (CalendarJunkCategory) -> Unit,
    onSmartCleanClick: () -> Unit,
    onScanAgainClick: () -> Unit,
    onEventClick: (Long) -> Unit,
    onEventLongClick: (CalendarEvent) -> Unit,
    onSectionToggle: (List<Long>) -> Unit,
    onAccountSelect: (String?) -> Unit,
    modifier: Modifier = Modifier,
) {
    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    AnimatedContent(
        targetState = page,
        modifier = modifier.fillMaxSize(),
        transitionSpec = { pageTransition(isRtl) },
        contentKey = { it::class },
        label = "calendarPage",
    ) { target ->
        when (target) {
            CalendarPage.Access -> CalendarAccessContent(onAllowClick = onAllowAccessClick)

            CalendarPage.Hub -> CalendarHubContent(
                uiState = uiState,
                showSmartClean = uiState.selectedCount == 0,
                onCategoryClick = onCategoryClick,
                onSmartCleanClick = onSmartCleanClick,
                onScanAgainClick = onScanAgainClick,
            )

            is CalendarPage.Detail -> CalendarCategoryDetail(
                category = target.category,
                uiState = uiState,
                onEventClick = onEventClick,
                onEventLongClick = onEventLongClick,
                onSectionToggle = onSectionToggle,
                onAccountSelect = onAccountSelect,
            )
        }
    }
}

private fun AnimatedContentTransitionScope<CalendarPage>.pageTransition(isRtl: Boolean): ContentTransform {
    val forward = targetState is CalendarPage.Detail
    val direction = if (forward xor isRtl) 1 else -1
    return (slideInHorizontally { width -> direction * width / SLIDE_DIVISOR } + fadeIn() + scaleIn(initialScale = ENTER_SCALE))
        .togetherWith(slideOutHorizontally { width -> -direction * width / SLIDE_DIVISOR } + fadeOut() + scaleOut(targetScale = ENTER_SCALE))
}
