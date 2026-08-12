package com.example.alldoccompose.ui.screens.home.models

sealed interface HomeFeatureCardState {
    data class Loading(
        val type: HomeFeatureEmptyType = HomeFeatureEmptyType.Photo,
    ) : HomeFeatureCardState
    data class Empty(
        val type: HomeFeatureEmptyType = HomeFeatureEmptyType.Photo,
    ) : HomeFeatureCardState

    data class Ready(
        val sizeLabel: String,
        val thumbnailPath: String? = null,
        val iconRes: Int? = null,
    ) : HomeFeatureCardState
}

enum class HomeFeatureEmptyType {
    Photo,
    Video,
    Audio,
    File,
}
