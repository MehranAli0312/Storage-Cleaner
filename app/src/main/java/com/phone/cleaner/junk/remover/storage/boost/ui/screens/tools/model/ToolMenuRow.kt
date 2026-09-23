package com.phone.cleaner.junk.remover.storage.boost.ui.screens.tools.model

private const val TOOL_GRID_COLUMNS = 2

sealed interface ToolMenuRow {
    val key: String

    data class Wide(val item: ToolMenuItem) : ToolMenuRow {
        override val key: String get() = item.route
    }

    data class Grid(val items: List<ToolMenuItem>) : ToolMenuRow {
        override val key: String get() = items.joinToString(separator = "|") { it.route }
    }
}

fun ToolMenuSection.toRows(): List<ToolMenuRow> {
    val hasOddItemCount = items.size % TOOL_GRID_COLUMNS == 1
    val wideRow = if (hasOddItemCount) listOf(ToolMenuRow.Wide(items.first())) else emptyList()
    val gridItems = if (hasOddItemCount) items.drop(1) else items
    return wideRow + gridItems.chunked(TOOL_GRID_COLUMNS).map { ToolMenuRow.Grid(it) }
}
