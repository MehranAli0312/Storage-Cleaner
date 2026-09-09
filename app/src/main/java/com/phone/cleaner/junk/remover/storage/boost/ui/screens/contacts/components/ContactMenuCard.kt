package com.phone.cleaner.junk.remover.storage.boost.ui.screens.contacts.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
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
import androidx.compose.ui.draw.clip
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.ui.common.ShimmerBlock
import com.phone.cleaner.junk.remover.storage.boost.ui.common.bounceClick
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.contacts.model.ContactMenuItem
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.AppMainColor
import com.valentinilk.shimmer.shimmer

private val ContactIconGradients = listOf(
    listOf(Color(0xFF18C1F8), Color(0xFF0069FB)),
    listOf(Color(0xFFB56CFF), Color(0xFF6A2CFF)),
    listOf(Color(0xFFFF6B9D), Color(0xFFFF2D55)),
    listOf(Color(0xFF35E6A1), Color(0xFF00B878)),
    listOf(Color(0xFFFFD56A), Color(0xFFFF8A00)),
    listOf(Color(0xFFFCAB15), Color(0xFFFD8506)),
)

private fun iconGradientFor(iconRes: Int): Brush {
    val colors = ContactIconGradients[Math.floorMod(iconRes, ContactIconGradients.size)]
    return Brush.linearGradient(colors)
}

@Composable
fun ContactMenuCard(
    item: ContactMenuItem,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isCountLoading: Boolean = false,
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .bounceClick(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer,
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(iconGradientFor(item.iconRes)),
                contentAlignment = Alignment.Center,
            ) {
                Image(
                    painter = painterResource(item.iconRes),
                    contentDescription = null,
                    modifier = Modifier.size(22.dp),
                )
            }

            Spacer(Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(item.titleRes),
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = MaterialTheme.colorScheme.onBackground,
                    ),
                )
                if (isCountLoading) {
                    ShimmerBlock(
                        modifier = Modifier
                            .padding(top = 6.dp)
                            .width(96.dp)
                            .height(14.dp)
                            .shimmer(),
                        corner = 4.dp,
                    )
                } else {
                    Text(
                        text = stringResource(item.countLabel.formatRes, item.count),
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f),
                            fontSize = 13.sp,
                        ),
                    )
                }
            }

            Icon(
                painter = painterResource(R.drawable.ic_arrow_forward),
                contentDescription = null,
                tint = AppMainColor,
                modifier = Modifier.size(18.dp),
            )
        }
    }
}
