package com.phone.cleaner.junk.remover.storage.boost.ui.screens.states

sealed interface JunkCleaningStage {

    data class DeletingFiles(val current: Int, val total: Int) : JunkCleaningStage

    data class ClearingAppCache(val current: Int, val total: Int) : JunkCleaningStage

    data class ClearingBrowserData(val current: Int, val total: Int) : JunkCleaningStage
}
