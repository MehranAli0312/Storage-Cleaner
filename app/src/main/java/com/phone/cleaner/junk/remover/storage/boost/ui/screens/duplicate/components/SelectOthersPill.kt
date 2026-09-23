package com.phone.cleaner.junk.remover.storage.boost.ui.screens.duplicate.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.ui.common.bounceClick
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.AppTheme
import java.text.NumberFormat

private val PillShape = RoundedCornerShape(16.dp)

@Composable
internal fun SelectOthersPill(
    selectedOthers: Int,
    totalOthers: Int,
    allSelected: Boolean,
    onClick: () -> Unit,
) {
    val numberFormat = NumberFormat.getIntegerInstance()
    val primary = MaterialTheme.colorScheme.primary
    val colors = AppTheme.extendedColors
    val background by animateColorAsState(if (allSelected) primary else colors.softAccent, label = "pillBg")
    val content by animateColorAsState(if (allSelected) Color.White else colors.onSoftAccent, label = "pillText")
    val label = if (selectedOthers > 0) {
        stringResource(
            R.string.media_group_selected_of,
            numberFormat.format(selectedOthers),
            numberFormat.format(totalOthers),
        )
    } else {
        stringResource(R.string.media_group_select_rest, numberFormat.format(totalOthers))
    }

    Row(
        modifier = Modifier
            .height(32.dp)
            .clip(PillShape)
            .background(background)
            .bounceClick(onClick = onClick)
            .padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        if (allSelected) {
            Icon(
                painter = painterResource(R.drawable.ic_check_mark),
                contentDescription = null,
                tint = content,
                modifier = Modifier.size(14.dp),
            )
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge.copy(
                fontSize = 12.5.sp,
                fontWeight = FontWeight.Bold,
                color = content,
            ),
            maxLines = 1,
        )
    }
}
