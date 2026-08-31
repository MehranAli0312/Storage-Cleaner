package com.phone.cleaner.junk.remover.storage.boost.ui.screens.compress

enum class CompressDashboardKind {
    Photos,
    Videos,
}

data class ContentModel(
    val title: String,
    val kind: CompressDashboardKind,
)
