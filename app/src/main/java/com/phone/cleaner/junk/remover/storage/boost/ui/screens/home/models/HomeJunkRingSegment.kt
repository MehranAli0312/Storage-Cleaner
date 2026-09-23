package com.phone.cleaner.junk.remover.storage.boost.ui.screens.home.models

import com.phone.cleaner.junk.remover.storage.boost.domain.models.JunkCategoryGroup

data class HomeJunkRingSegment(
    val group: JunkCategoryGroup,
    val bytes: Long,
)
