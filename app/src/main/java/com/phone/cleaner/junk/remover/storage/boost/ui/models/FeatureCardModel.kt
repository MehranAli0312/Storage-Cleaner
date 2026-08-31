package com.phone.cleaner.junk.remover.storage.boost.ui.models

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.tools.model.toolMenuSections

data class FeatureCardModel(
    @param:DrawableRes @get:DrawableRes val icon: Int,
    @param:StringRes @get:StringRes val title: Int,
    @param:StringRes @get:StringRes val subtitle: Int,
    val route: String = "",
)

val featureCardList = toolMenuSections.flatMap { it.items }
