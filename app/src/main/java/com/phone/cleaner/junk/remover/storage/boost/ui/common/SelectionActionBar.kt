package com.phone.cleaner.junk.remover.storage.boost.ui.common

import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.AppTheme
import com.phone.cleaner.junk.remover.storage.boost.util.formatStorageSize
import java.text.NumberFormat

private val BarShape = RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp)
private const val DISABLED_ALPHA = 0.5f

@Composable
fun SelectionActionBar(
    visible: Boolean,
    title: String,
    actionLabel: String,
    onAction: () -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    @DrawableRes actionIcon: Int? = R.drawable.ic_delete,
    actionColor: Color = MaterialTheme.colorScheme.error,
    enabled: Boolean = true,
) {
    var lastTitle by remember { mutableStateOf(title) }
    var lastSubtitle by remember { mutableStateOf(subtitle) }
    SideEffect {
        if (visible) {
            lastTitle = title
            lastSubtitle = subtitle
        }
    }
    AnimatedVisibility(
        visible = visible,
        modifier = modifier,
        enter = slideInVertically(initialOffsetY = { it }),
        exit = slideOutVertically(targetOffsetY = { it }),
    ) {
        SelectionActionBarContent(
            title = if (visible) title else lastTitle,
            subtitle = if (visible) subtitle else lastSubtitle,
            actionLabel = actionLabel,
            actionIcon = actionIcon,
            actionColor = actionColor,
            enabled = enabled,
            onAction = onAction,
        )
    }
}

@Composable
fun SelectionDeleteBar(
    visible: Boolean,
    count: Int,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
    freedBytes: Long? = null,
    enabled: Boolean = true,
) {
    SelectionActionBar(
        visible = visible,
        title = selectedItemsTitle(count),
        subtitle = freedBytes?.let { freesSizeLabel(it) },
        actionLabel = stringResource(R.string.delete),
        onAction = onDelete,
        modifier = modifier,
        enabled = enabled,
    )
}

@Composable
fun selectedItemsTitle(count: Int): String = pluralStringResource(
    R.plurals.selection_items_selected,
    count,
    NumberFormat.getIntegerInstance().format(count),
)

@Composable
fun freesSizeLabel(bytes: Long): String =
    stringResource(R.string.selection_frees_size, bytes.formatStorageSize())

@Composable
private fun SelectionActionBarContent(
    title: String,
    subtitle: String?,
    actionLabel: String,
    @DrawableRes actionIcon: Int?,
    actionColor: Color,
    enabled: Boolean,
    onAction: () -> Unit,
) {
    val colorScheme = MaterialTheme.colorScheme
    val colors = AppTheme.extendedColors
    val throttledAction = rememberThrottledClick(onAction)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(
                elevation = 16.dp,
                shape = BarShape,
                ambientColor = colors.contactShadow,
                spotColor = colors.contactShadow,
            )
            .clip(BarShape)
            .background(colorScheme.secondaryContainer)
            .padding(start = 24.dp, end = 16.dp, top = 16.dp, bottom = 20.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontSize = 14.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = colorScheme.onBackground,
                ),
                maxLines = 1,
                modifier = Modifier.basicMarquee()
            )
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    modifier = Modifier
                        .padding(top = 3.dp)
                        .basicMarquee(),
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.accentGreen,
                    ),
                    maxLines = 1
                )
            }
        }
        Spacer(modifier = Modifier.width(12.dp))
        Row(
            modifier = Modifier
                .height(50.dp)
                .alpha(if (enabled) 1f else DISABLED_ALPHA)
                .shadow(
                    elevation = 8.dp,
                    shape = CircleShape,
                    spotColor = actionColor,
                    ambientColor = actionColor
                )
                .clip(CircleShape)
                .background(actionColor)
                .then(if (enabled) Modifier.bounceClick(onClick = throttledAction) else Modifier)
                .padding(horizontal = 26.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            if (actionIcon != null) {
                Icon(
                    painter = painterResource(actionIcon),
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(18.dp),
                )
            }
            Text(
                text = actionLabel,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontSize = 14.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White,
                ),
                maxLines = 1,
            )
        }
    }
}
