package com.phone.cleaner.junk.remover.storage.boost.ui.screens.duplicate.models

internal sealed interface DuplicateCopyScreenState {
    data object Loading : DuplicateCopyScreenState
    data object PermissionRequired : DuplicateCopyScreenState
    data class Error(val message: String) : DuplicateCopyScreenState
    data class Content(val groups: List<DuplicateCopyGroupItem>) : DuplicateCopyScreenState
}
