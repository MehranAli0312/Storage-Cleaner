package com.phone.cleaner.junk.remover.storage.boost.ui.screens.junkcleaner.models

import androidx.compose.runtime.Immutable
import com.phone.cleaner.junk.remover.storage.boost.domain.models.CleanableItem
import com.phone.cleaner.junk.remover.storage.boost.domain.models.JunkCategory
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.states.JunkCleanerUiState

@Immutable
sealed interface JunkListEntry {
    val key: String

    data class Category(val category: JunkCategory) : JunkListEntry {
        override val key: String get() = "junk_category_${category.type.name}"
    }

    data class Item(val category: JunkCategory, val item: CleanableItem) : JunkListEntry {
        override val key: String get() = "junk_item_${category.type.name}_${item.id}"
    }
}

fun JunkCleanerUiState.entriesFor(
    categories: List<JunkCategory>,
    isPro: Boolean,
): List<JunkListEntry> =
    categories.flatMap { category ->
        val showItems = category.isExpanded &&
            category.type.isExpandable &&
            category.items.isNotEmpty() &&
            !isLocked(category.type) &&
            !category.type.isProLocked(isPro)
        buildList {
            add(JunkListEntry.Category(category))
            if (showItems) category.items.forEach { add(JunkListEntry.Item(category, it)) }
        }
    }
