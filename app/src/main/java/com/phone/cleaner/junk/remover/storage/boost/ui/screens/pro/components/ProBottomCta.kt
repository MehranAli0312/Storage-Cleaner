package com.phone.cleaner.junk.remover.storage.boost.ui.screens.pro.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.StartOffset
import androidx.compose.animation.core.StartOffsetType
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.ui.common.AppButton
import com.phone.cleaner.junk.remover.storage.boost.ui.common.PrivacyNote
import com.phone.cleaner.junk.remover.storage.boost.ui.common.bounceClick
import com.phone.cleaner.junk.remover.storage.boost.ui.common.rememberThrottledClick
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.AppMainColor
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.White
import com.phone.cleaner.junk.remover.storage.boost.ui.vm.ProUiState

@Composable
internal fun ProBottomCta(
    state: ProUiState,
    onContinue: () -> Unit,
    onRetry: () -> Unit,
    onPrivacyPolicy: () -> Unit,
    onTermsAndConditions: () -> Unit,
    onRestore: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        ProBottomNote(state = state)

        Spacer(Modifier.height(12.dp))

        ProContinueButton(
            state = state,
            onClick = if (state.isStoreUnavailable) onRetry else onContinue,
        )

        Spacer(Modifier.height(10.dp))

        ProLegalText(text = stringResource(R.string.pro_auto_renewal_note))

        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterHorizontally),
        ) {
            ProFooterAction(
                text = stringResource(R.string.settings_privacy_policy),
                onClick = onPrivacyPolicy,
            )
            ProFooterAction(
                text = stringResource(R.string.pro_terms_and_conditions),
                onClick = onTermsAndConditions,
            )
            ProFooterAction(
                text = stringResource(R.string.pro_restore),
                onClick = onRestore,
                enabled = state.canRestore,
            )
        }
    }
}

@Composable
private fun ProFooterAction(
    text: String,
    onClick: () -> Unit,
    enabled: Boolean = true,
) {
    val color = MaterialTheme.colorScheme.onSurfaceVariant
    Box(
        modifier = Modifier
            .bounceClick(enabled = enabled, onClick = rememberThrottledClick(onClick))
            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            .padding(horizontal = 4.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium.copy(
                fontSize = 12.sp,
                lineHeight = 16.sp,
                fontWeight = FontWeight.Medium,
                textDecoration = TextDecoration.Underline,
            ),
            color = if (enabled) color else color.copy(alpha = 0.5f),
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun ProBottomNote(state: ProUiState) {
    when {
        state.isStoreUnavailable -> ProLegalText(
            text = stringResource(R.string.pro_store_unavailable),
            color = MaterialTheme.colorScheme.error,
        )

        state.selectedOption.freeTrialDays != null -> PrivacyNote(
            text = stringResource(R.string.pro_no_payment_now),
        )

        else -> PrivacyNote(text = stringResource(R.string.pro_trust_note))
    }
}

@Composable
private fun ProContinueButton(
    state: ProUiState,
    onClick: () -> Unit,
) {
    val enabled = !state.isLoadingProducts && !state.isPurchasing && !state.isRestoring &&
        (state.isStoreUnavailable || state.canPurchase)
    Box(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = Alignment.CenterEnd,
    ) {
        AppButton(
            text = proCtaText(state),
            onClick = onClick,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            cornerRadius = 28.dp,
            verticalPadding = 0.dp,
            horizontalPadding = 56.dp,
            textStyle = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
            enabled = enabled,
            backgroundEffect = if (enabled) purchaseButtonShimmer() else Modifier,
        )
        Box(
            modifier = Modifier
                .padding(end = 8.dp)
                .size(40.dp)
                .clip(CircleShape)
                .background(White),
            contentAlignment = Alignment.Center,
        ) {
            if (state.isPurchasing || state.isLoadingProducts) {
                CircularProgressIndicator(
                    color = AppMainColor,
                    strokeWidth = 2.dp,
                    modifier = Modifier.size(20.dp),
                )
            } else {
                Icon(
                    painter = painterResource(R.drawable.ic_arrow_forward),
                    contentDescription = null,
                    tint = AppMainColor,
                    modifier = Modifier.size(24.dp),
                )
            }
        }
    }
}

@Composable
private fun purchaseButtonShimmer(): Modifier {
    val transition = rememberInfiniteTransition(label = "Premium purchase shimmer")
    val position = transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1_550, delayMillis = 1_800, easing = LinearEasing),
            initialStartOffset = StartOffset(1_450, StartOffsetType.FastForward),
        ),
        label = "Shimmer position",
    )
    return Modifier.drawWithCache {
        val glowWidth = 164.dp.toPx()
        val glowLead = 20.dp.toPx()
        val sweepWidth = 68.dp.toPx()
        val edgeWidth = 64.dp.toPx()
        val edgeLag = 30.dp.toPx()
        val edgeHeight = 1.5.dp.toPx()
        val edgeInset = 3.dp.toPx()
        val overscan = glowWidth / 2f + size.height / 2f + glowLead

        val glow = Brush.linearGradient(
            0f to Color.Transparent,
            0.45f to Color(0xFFD7F4FF).copy(alpha = 0.20f),
            0.68f to Color(0xFFE9D8FF).copy(alpha = 0.12f),
            1f to Color.Transparent,
            start = Offset.Zero,
            end = Offset(glowWidth * 0.8f, glowWidth * 0.4f),
        )
        val sweep = Brush.linearGradient(
            0f to Color.Transparent,
            0.34f to White.copy(alpha = 0.06f),
            0.52f to White.copy(alpha = 0.30f),
            0.65f to White.copy(alpha = 0.13f),
            1f to Color.Transparent,
            start = Offset.Zero,
            end = Offset(sweepWidth * 0.8f, sweepWidth * 0.4f),
        )
        val edge = Brush.horizontalGradient(
            0f to Color.Transparent,
            0.52f to White.copy(alpha = 0.66f),
            1f to Color.Transparent,
            endX = edgeWidth,
        )

        onDrawBehind {
            val progress = position.value
            if (progress > 0f && progress < 1f) {
                val centerX = -overscan + (size.width + overscan * 2f) * progress
                drawShimmerBand(glow, centerX + glowLead, glowWidth)
                drawShimmerBand(sweep, centerX, sweepWidth)
                translate(left = centerX - edgeLag - edgeWidth / 2f, top = edgeInset) {
                    drawRoundRect(
                        brush = edge,
                        size = Size(edgeWidth, edgeHeight),
                        cornerRadius = CornerRadius(edgeHeight / 2f),
                    )
                }
            }
        }
    }
}

private fun DrawScope.drawShimmerBand(brush: Brush, centerX: Float, width: Float) {
    val slant = size.height / 2f
    translate(left = centerX - width / 2f + slant / 2f) {
        drawRect(
            brush = brush,
            topLeft = Offset(-slant, 0f),
            size = Size(width + slant, size.height),
        )
    }
}

@Composable
private fun ProLegalText(
    text: String,
    color: Color = MaterialTheme.colorScheme.onSurfaceVariant,
) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelMedium.copy(
            fontSize = 11.sp,
            lineHeight = 15.sp,
            color = color,
        ),
        textAlign = TextAlign.Center,
    )
}
