package com.phone.cleaner.junk.remover.storage.boost.ui.screens.onboard.data

import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.onboard.models.OnboardIllustration
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.onboard.models.OnboardPageType
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.onboard.models.OnboardSlide
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.onboard.models.OnboardStat
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.onboard.models.OnboardStatTone

private const val AD_PAGE_INDEX = 2

private val onboardSlides = listOf(
    OnboardSlide(
        titleRes = R.string.onboard_clean_title,
        highlightRes = R.string.onboard_clean_highlight,
        descriptionRes = R.string.onboard_clean_description,
        illustration = OnboardIllustration.CleanOrb,
        leadingStat = OnboardStat(
            iconRes = R.drawable.ic_onboard_trash,
            labelRes = R.string.onboard_clean_stat_junk,
            valueRes = R.string.onboard_clean_stat_junk_value,
            tone = OnboardStatTone.Orange,
        ),
        trailingStat = OnboardStat(
            iconRes = R.drawable.ic_onboard_bolt,
            labelRes = R.string.onboard_clean_stat_cache,
            valueRes = R.string.onboard_clean_stat_cache_value,
            tone = OnboardStatTone.Green,
        ),
    ),
    OnboardSlide(
        titleRes = R.string.onboard_boost_title,
        highlightRes = R.string.onboard_boost_highlight,
        descriptionRes = R.string.onboard_boost_description,
        illustration = OnboardIllustration.SpeedGauge,
        leadingStat = OnboardStat(
            iconRes = R.drawable.ic_onboard_memory,
            labelRes = R.string.onboard_boost_stat_ram,
            valueRes = R.string.onboard_boost_stat_ram_value,
            tone = OnboardStatTone.Purple,
        ),
        trailingStat = OnboardStat(
            iconRes = R.drawable.ic_onboard_speed,
            labelRes = R.string.onboard_boost_stat_performance,
            valueRes = R.string.onboard_boost_stat_performance_value,
            tone = OnboardStatTone.Blue,
        ),
    ),
    OnboardSlide(
        titleRes = R.string.onboard_privacy_title,
        highlightRes = R.string.onboard_privacy_highlight,
        descriptionRes = R.string.onboard_privacy_description,
        illustration = OnboardIllustration.Shield,
        leadingStat = OnboardStat(
            iconRes = R.drawable.ic_onboard_device_check,
            labelRes = R.string.onboard_privacy_stat_scan,
            valueRes = R.string.onboard_privacy_stat_scan_value,
            tone = OnboardStatTone.Blue,
        ),
        trailingStat = OnboardStat(
            iconRes = R.drawable.ic_onboard_lock,
            labelRes = R.string.onboard_privacy_stat_shared,
            valueRes = R.string.onboard_privacy_stat_shared_value,
            tone = OnboardStatTone.Green,
        ),
    ),
)

internal fun buildOnboardPages(showAdPage: Boolean): List<OnboardPageType> {
    val contentPages = onboardSlides.map { OnboardPageType.Content(it) }
    if (!showAdPage) return contentPages
    return contentPages.toMutableList<OnboardPageType>().apply {
        add(AD_PAGE_INDEX, OnboardPageType.Ad)
    }
}
