package com.phone.cleaner.junk.remover.storage.boost.permission

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.phone.cleaner.junk.remover.storage.boost.R

/**
 * App-wide permission definitions. Add new entries here when future permissions
 * (e.g. modify system settings) are required.
 */
sealed class AppPermission(
    @param:StringRes @get:StringRes val noticeTitleRes: Int,
    @param:StringRes @get:StringRes val noticeMessageRes: Int,
    @param:DrawableRes @get:DrawableRes val noticeIconRes: Int,
) {
    data object AllFilesAccess : AppPermission(
        noticeTitleRes = R.string.permission_all_files_title,
        noticeMessageRes = R.string.permission_all_files_message,
        noticeIconRes = R.drawable.ic_permission_bell,
    )

    data object ModifySystemSettings : AppPermission(
        noticeTitleRes = R.string.permission_modify_settings_title,
        noticeMessageRes = R.string.permission_modify_settings_message,
        noticeIconRes = R.drawable.ic_red_info,
    )

    data object ReadContacts : AppPermission(
        noticeTitleRes = R.string.permission_contacts_title,
        noticeMessageRes = R.string.permission_contacts_message,
        noticeIconRes = R.drawable.ic_red_info,
    )

    data object UsageAccess : AppPermission(
        noticeTitleRes = R.string.permission_usage_title,
        noticeMessageRes = R.string.permission_usage_access_message,
        noticeIconRes = R.drawable.ic_red_info,
    )

    data object NotificationAccess : AppPermission(
        noticeTitleRes = R.string.permission_notification_title,
        noticeMessageRes = R.string.permission_notification_access_message,
        noticeIconRes = R.drawable.ic_red_info,
    )

    data object CalendarAccess : AppPermission(
        noticeTitleRes = R.string.permission_calendar_title,
        noticeMessageRes = R.string.permission_calendar_message,
        noticeIconRes = R.drawable.ic_red_info,
    )

    companion object {
        val allPermissions: List<AppPermission> = listOf(
            AllFilesAccess,
            ModifySystemSettings,
            ReadContacts,
            UsageAccess,
            NotificationAccess,
            CalendarAccess,
        )
    }
}
