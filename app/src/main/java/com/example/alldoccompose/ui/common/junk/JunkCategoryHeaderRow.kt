package com.example.alldoccompose.ui.common.junk

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.alldoccompose.R
import com.example.alldoccompose.domain.models.JunkCategory
import com.example.alldoccompose.ui.common.bounceClick
import com.example.alldoccompose.ui.theme.AppTheme

@Composable
fun JunkCategoryHeaderRow(
    category: JunkCategory,
    onExpandClick: () -> Unit,
    onSelectAllClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val canExpand = category.type.isExpandable && category.items.isNotEmpty()
    val arrowRotation by animateFloatAsState(
        targetValue = if (category.isExpanded) 180f else 0f,
        label = "categoryArrowRotation",
    )

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .fillMaxWidth()
            .padding(start = 10.dp),
    ) {
        Checkbox(
            checked = category.isAllSelected,
            onCheckedChange = { onSelectAllClick() },
            checkmarkStroke = Stroke(5f),
            outlineStroke = Stroke(5f),
            modifier = Modifier.size(20.dp),
            colors = CheckboxDefaults.colors(
                checkmarkColor = Color.White,
                checkedColor = MaterialTheme.colorScheme.primary,
                uncheckedColor = AppTheme.extendedColors.checkboxUnchecked,
            ),
        )

        Spacer(modifier = Modifier.width(8.dp))

        Row(
            modifier = Modifier
                .weight(1f)
                .padding(end = 10.dp)
                .then(
                    if (canExpand) {
                        Modifier.bounceClick(onClick = onExpandClick)
                    } else {
                        Modifier
                    },
                ),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                modifier = Modifier
                    .weight(1f, fill = false)
                    .then(
                        if (canExpand) {
                            Modifier.basicMarquee(
                                iterations = Int.MAX_VALUE,
                                initialDelayMillis = 1_500,
                                repeatDelayMillis = 1_500,
                            )
                        } else {
                            Modifier
                        },
                    ),
                maxLines = 1,
                textAlign = TextAlign.Start,
                text = stringResource(category.type.titleRes),
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
            )

            if (canExpand) {
                Icon(
                    painter = painterResource(R.drawable.ic_arrow_down),
                    contentDescription = stringResource(category.type.titleRes),
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier
                        .size(30.dp)
                        .graphicsLayer { rotationZ = arrowRotation },
                )
            }
        }

        JunkSizeText(sizeBytes = category.totalSizeBytes)
    }
}
