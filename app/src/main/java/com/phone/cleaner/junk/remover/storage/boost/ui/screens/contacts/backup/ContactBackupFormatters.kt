package com.phone.cleaner.junk.remover.storage.boost.ui.screens.contacts.backup

import com.phone.cleaner.junk.remover.storage.boost.domain.contact.model.BackedUpContact
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object ContactBackupFormatters {

    private val dateFormat = SimpleDateFormat("d MMMM yyyy", Locale.getDefault())
    private val timeFormat = SimpleDateFormat("HH:mm", Locale.getDefault())

    fun formatBackupDate(millis: Long): String = dateFormat.format(Date(millis))

    fun formatBackupTime(millis: Long): String = timeFormat.format(Date(millis))
}

fun contactDisplayTitleForBackup(contact: BackedUpContact): String {
    val name = contact.displayName.trim()
    if (name.isNotEmpty()) return name
    return contact.phones.firstOrNull()?.takeIf { it.isNotBlank() }
        ?: contact.emails.firstOrNull()?.takeIf { it.isNotBlank() }
        ?: "—"
}
