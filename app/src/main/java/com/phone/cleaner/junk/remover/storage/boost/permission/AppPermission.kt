package com.phone.cleaner.junk.remover.storage.boost.permission

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.phone.cleaner.junk.remover.storage.boost.R

sealed class AppPermission(
    @param:StringRes @get:StringRes val noticeTitleRes: Int,
    @param:StringRes @get:StringRes val noticeMessageRes: Int,
    @param:DrawableRes @get:DrawableRes val noticeIconRes: Int,
) {
    data object MediaAccess : AppPermission(
        noticeTitleRes = R.string.permission_media_title,
        noticeMessageRes = R.string.permission_media_message,
        noticeIconRes = R.drawable.ic_permission_bell,
    )

    data object AudioAccess : AppPermission(
        noticeTitleRes = R.string.permission_audio_title,
        noticeMessageRes = R.string.permission_audio_message,
        noticeIconRes = R.drawable.ic_permission_bell,
    )

    data object ReadContacts : AppPermission(
        noticeTitleRes = R.string.permission_contacts_title,
        noticeMessageRes = R.string.permission_contacts_message,
        noticeIconRes = R.drawable.ic_red_info,
    )

    companion object {
        val allPermissions: List<AppPermission> = listOf(
            MediaAccess,
            AudioAccess,
            ReadContacts,
        )
    }
}
