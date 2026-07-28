package com.example.alldoccompose.ui.screens.contacts.components.duplicate

import com.example.alldoccompose.ui.theme.AppTheme

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.res.stringResource
import com.example.alldoccompose.domain.contact.model.ContactRecord
import com.example.alldoccompose.ui.theme.AppMainColor
import com.example.alldoccompose.R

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
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        val title = contactDisplayTitle(contact)
        ContactAvatar(label = title)

        Spacer(Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp,
                    color = MaterialTheme.colorScheme.surface,
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            val subtitle = contactSubtitle(contact, title)
            if (subtitle.isNotBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                        fontSize = 12.sp,
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }

        Spacer(Modifier.width(8.dp))

        Checkbox(
            checked = isSelected,
            onCheckedChange = { onToggle() },
            modifier = Modifier.size(22.dp),
            checkmarkStroke = Stroke(5f),
            outlineStroke = Stroke(5f),
            colors = CheckboxDefaults.colors(
                checkmarkColor = Color.White,
                checkedColor = MaterialTheme.colorScheme.primary,
                uncheckedColor = AppTheme.extendedColors.checkboxUnchecked,
            ),
        )
    }
}

@Composable
fun ContactAvatar(
    label: String,
    modifier: Modifier = Modifier,
) {
    val initial = label.trim().firstOrNull { it.isLetterOrDigit() }?.uppercaseChar()?.toString() ?: "?"
    Box(
        modifier = modifier
            .size(46.dp)
            .clip(CircleShape)
            .background(AppMainColor.copy(alpha = 0.85f)),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = initial,
            style = MaterialTheme.typography.titleMedium.copy(
                color = Color.White,
                fontWeight = FontWeight.Bold,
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
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 12.dp),
        style = MaterialTheme.typography.bodyMedium.copy(
            fontWeight = FontWeight.Bold,
            fontSize = 15.sp,
            color = MaterialTheme.colorScheme.surface,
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

fun contactGroupCardShape() = RoundedCornerShape(20.dp)
