package com.phone.cleaner.junk.remover.storage.boost.upgrade.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.AppTheme
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.Red

@Composable
internal fun StorageUrgencySection(
    photoCount: Int,
    fileCount: Int,
    usedPercent: Int,
    progressColor: Color,
) {
    val colors = MaterialTheme.colorScheme
    val extended = AppTheme.extendedColors

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly,
    ) {
        StorageAppBadge(
            iconRes = R.drawable.ic_duplicate_photos,
            label = stringResource(R.string.upgrade_photos),
            badgeCount = photoCount,
        )
        StorageAppBadge(
            iconRes = R.drawable.ic_files,
            label = stringResource(R.string.upgrade_files),
            badgeCount = fileCount,
        )
    }

    Spacer(Modifier.height(16.dp))

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(10.dp)
            .clip(RoundedCornerShape(50))
            .background(extended.stroke.copy(alpha = 0.55f))
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(usedPercent.coerceIn(0, 100) / 100f)
                .fillMaxHeight()
                .clip(RoundedCornerShape(50))
                .background(progressColor)
        )
    }

    Spacer(Modifier.height(8.dp))

    Text(
        text = buildAnnotatedString {
            withStyle(
                SpanStyle(
                    color = progressColor,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                )
            ) {
                append("$usedPercent")
            }
            withStyle(SpanStyle(color = colors.surface, fontSize = 15.sp)) {
                append(" from 100% ")
            }
            withStyle(
                SpanStyle(
                    color = progressColor,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp,
                )
            ) {
                append("used")
            }
        },
        textAlign = TextAlign.Center,
    )
}

@Composable
private fun StorageAppBadge(
    iconRes: Int,
    label: String,
    badgeCount: Int,
) {
    val colors = MaterialTheme.colorScheme
    val extended = AppTheme.extendedColors

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(MaterialTheme.colorScheme.secondaryContainer)
                    .border(1.dp, extended.cardBorder, RoundedCornerShape(16.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painter = painterResource(iconRes),
                    contentDescription = label,
                    tint = Color.Unspecified,
                    modifier = Modifier.size(34.dp),
                )
            }
            if (badgeCount > 0) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .offset(x = 6.dp, y = (-6).dp)
                        .background(Red, CircleShape)
                        .padding(horizontal = 6.dp, vertical = 2.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = badgeCount.coerceAtMost(999).toString(),
                        color = Color.White,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }
        Spacer(Modifier.height(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = colors.surface,
        )
    }
}
