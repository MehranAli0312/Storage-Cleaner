package com.phone.cleaner.junk.remover.storage.boost.ui.screens.contacts.components.duplicate

import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.domain.contact.model.ContactRecord
import com.phone.cleaner.junk.remover.storage.boost.ui.common.AppCheckbox
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.AppMainColor

@Composable
fun DuplicateContactListItem(
    contact: ContactRecord,
    isSelected: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onToggle)
            .padding(13.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(15.dp),
    ) {
        val title = contactDisplayTitle(contact)
        ContactAvatar(label = title)

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onBackground,
                ),
                maxLines = 1,
                modifier = Modifier.basicMarquee(),
            )
            val subtitle = contactSubtitle(contact, title)
            if (subtitle.isNotBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.Normal,
                        fontSize = 11.sp,
                    ),
                    maxLines = 1,
                    modifier = Modifier.basicMarquee(),
                )
            }
        }

        AppCheckbox(
            checked = isSelected,
            onCheckedChange = onToggle,
        )
    }
}

@Composable
fun ContactAvatar(
    label: String,
    modifier: Modifier = Modifier,
) {
    val initial =
        label.trim().firstOrNull { it.isLetterOrDigit() }?.uppercaseChar()?.toString() ?: "?"
    Box(
        modifier = modifier
            .size(30.dp)
            .clip(CircleShape)
            .background(AppMainColor),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = initial,
            style = MaterialTheme.typography.titleSmall.copy(
                color = Color.White,
                fontWeight = FontWeight.SemiBold,
            ),
        )
    }
}

@Composable
fun DuplicateContactGroupHeader(
    title: String,
    modifier: Modifier = Modifier,
) {
    Text(
        text = title,
        modifier = modifier.fillMaxWidth(),
        style = MaterialTheme.typography.titleSmall.copy(
            color = MaterialTheme.colorScheme.onBackground,
        ),
    )
}

@Composable
fun contactDisplayTitle(contact: ContactRecord): String {
    val name = contact.displayName.trim()
    if (name.isNotEmpty()) return name
    return contact.primaryPhone?.takeIf { it.isNotBlank() }
        ?: contact.primaryEmail?.takeIf { it.isNotBlank() }
        ?: stringResource(R.string.contact_no_name_placeholder)
}

fun contactSubtitle(contact: ContactRecord, title: String): String {
    val phone = contact.primaryPhone?.takeIf { it.isNotBlank() }
    val email = contact.primaryEmail?.takeIf { it.isNotBlank() }
    return when {
        phone != null && phone != title -> phone
        email != null && email != title -> email
        else -> ""
    }
}

fun commonShape() = RoundedCornerShape(12.dp)
