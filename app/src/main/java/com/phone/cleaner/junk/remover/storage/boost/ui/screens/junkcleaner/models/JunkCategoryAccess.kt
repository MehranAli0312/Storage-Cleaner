package com.phone.cleaner.junk.remover.storage.boost.ui.screens.junkcleaner.models

import com.phone.cleaner.junk.remover.storage.boost.domain.models.JunkCategoryType
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.states.JunkCleanerUiState

fun JunkCleanerUiState.isLocked(type: JunkCategoryType): Boolean =
    if (type.requiresAutomationAccess) !hasAutomationAccess else !hasStorageAccess

fun JunkCategoryType.isProLocked(isPro: Boolean): Boolean = requiresPro && !isPro
