package com.example.alldoccompose.ui.common

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.alldoccompose.ui.theme.AppTheme

/**
 * Shared “keep option” toggle card (Keep Best Shots, Keep one per group, etc.).
 * Pass [title] / optional [description] from the caller so copy stays dynamic.
 */
@Composable
fun KeepOptionCard(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    description: String? = null,
    shape: Shape = RoundedCornerShape(12.dp),
) {
    val accent = AppTheme.extendedColors
    val hasDescription = !description.isNullOrBlank()

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(accent.softAccent)
            .bounceClick { onCheckedChange(!checked) }
            .padding(
                horizontal = 16.dp,
                vertical = if (hasDescription) 18.dp else 14.dp,
            ),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = if (hasDescription) FontWeight.SemiBold else FontWeight.Medium,
                    color = accent.onSoftAccent,
                ),
            )
            if (hasDescription) {
                Text(
                    text = description.orEmpty(),
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = accent.onSoftAccentMuted,
                    ),
                    modifier = Modifier.padding(top = 4.dp),
                )
            }
        }

        Checkbox(
            checked = checked,
            onCheckedChange = onCheckedChange,
            checkmarkStroke = Stroke(5f),
            outlineStroke = Stroke(5f),
            modifier = Modifier.size(22.dp),
            colors = CheckboxDefaults.colors(
                checkmarkColor = Color.White,
                checkedColor = MaterialTheme.colorScheme.primary,
                uncheckedColor = accent.checkboxUnchecked,
            ),
        )
    }
}
