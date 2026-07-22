package com.example.alldoccompose.ui.screens.compress

enum class CompressDashboardKind {
    Photos,
    Videos,
}

data class ContentModel(
    val title: String,
    val kind: CompressDashboardKind,
)
