package com.phone.cleaner.junk.remover.storage.boost.permission

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.ui.common.bounceClick
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.GrayGeneric
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.brandGradientBackground

@Composable
fun PermissionNoticeCard(
    permission: AppPermission,
    pulseTrigger: Int,
    onGoClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val scale = remember { Animatable(1f) }
    val colorScheme = MaterialTheme.colorScheme

    LaunchedEffect(pulseTrigger) {
        if (pulseTrigger == 0) return@LaunchedEffect
        scale.snapTo(1f)
        scale.animateTo(1.06f, tween(120))
        scale.animateTo(0.97f, tween(120))
        scale.animateTo(1.04f, tween(100))
        scale.animateTo(1f, tween(100))
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .graphicsLayer {
                scaleX = scale.value
                scaleY = scale.value
            },
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = colorScheme.secondaryContainer,
            contentColor = colorScheme.onSecondaryContainer,
        ),
        border = BorderStroke(
            width = 1.dp,
            color = GrayGeneric.copy(alpha = 0.35f),
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = stringResource(permission.noticeTitleRes),
                    style = MaterialTheme.typography.titleSmall,
                )
                Text(
                    text = stringResource(permission.noticeMessageRes),
                    style = MaterialTheme.typography.labelMedium.copy(
                        color = GrayGeneric,
                        fontSize = 10.sp
                    ),
                )
            }

            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .brandGradientBackground(CircleShape)
                    .bounceClick(onClick = onGoClick)
                    .padding(horizontal = 20.dp, vertical = 9.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = stringResource(R.string.allow),
                    style = MaterialTheme.typography.titleSmall.copy(
                        color = colorScheme.onPrimary,
                        fontSize = 13.sp,
                    ),
                )
            }
        }
    }
}
