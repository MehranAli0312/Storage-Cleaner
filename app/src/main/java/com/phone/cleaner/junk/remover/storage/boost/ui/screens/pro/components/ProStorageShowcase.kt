package com.phone.cleaner.junk.remover.storage.boost.ui.screens.pro.components

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.progressSemantics
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.domain.models.StorageSpecs
import com.phone.cleaner.junk.remover.storage.boost.util.bidiIsolate
import java.text.NumberFormat
import kotlin.random.Random

private val ShortcutIconShape = RoundedCornerShape(16.dp)
private val CountBadgeRed = Color(0xFFD82939)
private const val BYTES_PER_GIGABYTE = 1_000_000_000L

@Composable
internal fun ProStorageShowcase(
    storageSpecs: StorageSpecs?,
    modifier: Modifier = Modifier,
) {
    val galleryCount = rememberSaveable { Random.nextInt(110, 191) }
    val driveCount = rememberSaveable { Random.nextInt(110, 191) }
    val colors = MaterialTheme.colorScheme

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 18.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = stringResource(R.string.pro_space_title),
            style = MaterialTheme.typography.headlineSmall.copy(
                fontSize = 27.sp,
                lineHeight = 32.sp,
                fontWeight = FontWeight.ExtraBold,
                color = colors.onBackground,
            ),
            textAlign = TextAlign.Center,
        )

        Spacer(Modifier.height(6.dp))

        Text(
            text = stringResource(R.string.pro_space_subtitle),
            style = MaterialTheme.typography.bodyMedium.copy(
                lineHeight = 19.sp,
                color = colors.onSurfaceVariant,
            ),
            textAlign = TextAlign.Center,
        )

        Spacer(Modifier.height(16.dp))

        Row(
            modifier = Modifier.widthIn(max = 216.dp).fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            ProCleanupShortcut(
                title = stringResource(R.string.pro_gallery),
                imageRes = R.drawable.ic_pro_gallery,
                finalCount = galleryCount,
                modifier = Modifier.weight(1f),
            )
            ProCleanupShortcut(
                title = stringResource(R.string.pro_drive),
                imageRes = R.drawable.ic_pro_drive,
                finalCount = driveCount,
                modifier = Modifier.weight(1f),
            )
        }

        Spacer(Modifier.height(16.dp))

        ProStorageProgress(storageSpecs = storageSpecs)
    }
}

@Composable
private fun ProCleanupShortcut(
    title: String,
    @DrawableRes imageRes: Int,
    finalCount: Int,
    modifier: Modifier = Modifier,
) {
    val count = remember { Animatable(1f) }
    LaunchedEffect(finalCount) {
        count.snapTo(1f)
        count.animateTo(
            targetValue = finalCount.toFloat(),
            animationSpec = tween(durationMillis = 1_150, easing = FastOutSlowInEasing),
        )
    }

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(7.dp),
    ) {
        Box(modifier = Modifier.size(76.dp)) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(Color.White, ShortcutIconShape),
                contentAlignment = Alignment.Center,
            ) {
                Image(
                    painter = painterResource(imageRes),
                    contentDescription = null,
                    modifier = Modifier.size(62.dp),
                )
            }

            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = 8.dp)
                    .size(24.dp)
                    .background(CountBadgeRed, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = count.value.toInt().coerceAtLeast(1).toString(),
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 10.sp,
                        lineHeight = 12.sp,
                        fontWeight = FontWeight.ExtraBold,
                    ),
                    color = Color.White,
                )
            }
        }

        Text(
            text = title,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun ProStorageProgress(storageSpecs: StorageSpecs?) {
    val storage = storageSpecs?.takeIf { it.totalBytes > 0L }
    val colors = MaterialTheme.colorScheme
    val darkBackground = colors.background.luminance() < 0.5f
    val fillColors = if (darkBackground) {
        listOf(Color(0xFFFFBC55), Color(0xFFF87455))
    } else {
        listOf(Color(0xFFC36811), Color(0xFFD0493B))
    }
    val targetProgress = storage?.let {
        (it.usedBytes.toDouble() / it.totalBytes).coerceIn(0.0, 1.0).toFloat()
    } ?: 0f
    val animatedProgress = remember { Animatable(0f) }

    LaunchedEffect(targetProgress) {
        animatedProgress.snapTo(0f)
        if (targetProgress > 0f) {
            animatedProgress.animateTo(
                targetValue = targetProgress,
                animationSpec = tween(durationMillis = 1_450, easing = FastOutSlowInEasing),
            )
        }
    }

    Column(
        modifier = Modifier.padding(horizontal = 16.dp).width(IntrinsicSize.Max),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(9.dp),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(17.dp)
                .then(if (storage != null) Modifier.progressSemantics(targetProgress) else Modifier)
                .clip(CircleShape)
                .background(colors.onSurface.copy(alpha = 0.16f))
                .storageFillSweep(targetProgress, fillColors) { animatedProgress.value },
        )

        Text(
            text = proStorageSummary(storage, amountColor = fillColors.last()),
            style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 24.sp),
            color = colors.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun proStorageSummary(
    storage: StorageSpecs?,
    amountColor: Color,
): AnnotatedString {
    if (storage == null) return AnnotatedString(stringResource(R.string.app_usage_unavailable))

    val numberFormat = NumberFormat.getIntegerInstance(LocalConfiguration.current.locales[0])
    val used = numberFormat.format(storage.usedBytes / BYTES_PER_GIGABYTE).bidiIsolate()
    val total = (numberFormat.format(storage.totalBytes / BYTES_PER_GIGABYTE) + "GB").bidiIsolate()
    val summary = stringResource(R.string.pro_storage_size, used, total)
    val amountStyle = SpanStyle(
        color = amountColor,
        fontSize = 18.sp,
        fontWeight = FontWeight.Bold,
    )

    return buildAnnotatedString {
        append(summary)
        val usedStart = summary.indexOf(used)
        val totalStart = summary.lastIndexOf(total)
        if (usedStart >= 0) addStyle(amountStyle, usedStart, usedStart + used.length)
        if (totalStart >= 0) addStyle(amountStyle, totalStart, totalStart + total.length)
    }
}

private fun Modifier.storageFillSweep(
    targetProgress: Float,
    fillColors: List<Color>,
    progress: () -> Float,
): Modifier =
    drawWithCache {
        val radius = CornerRadius(size.height / 2f)
        val fill = Brush.horizontalGradient(fillColors)
        val sweepWidth = 44.dp.toPx()
        val sweep = Brush.horizontalGradient(
            0f to Color.Transparent,
            0.68f to Color.White.copy(alpha = 0.5f),
            1f to Color.White.copy(alpha = 0.12f),
            endX = sweepWidth,
        )
        val fillClip = Path()
        val fillDirection = if (layoutDirection == LayoutDirection.Rtl) -1f else 1f
        val sparkleRadius = 4.4.dp.toPx()
        val sparkleInset = 13.dp.toPx()
        val trailingSparkleInset = 31.dp.toPx()
        val haloRadius = 6.8.dp.toPx()
        val sparkle = Path().apply {
            val waist = sparkleRadius * 0.22f
            moveTo(0f, -sparkleRadius)
            quadraticTo(waist, -waist, sparkleRadius, 0f)
            quadraticTo(waist, waist, 0f, sparkleRadius)
            quadraticTo(-waist, waist, -sparkleRadius, 0f)
            quadraticTo(-waist, -waist, 0f, -sparkleRadius)
            close()
        }
        val sparkleHalo = Brush.radialGradient(
            0f to Color(0xFFFFE4B6).copy(alpha = 0.8f),
            0.6f to Color(0xFFFFE4B6).copy(alpha = 0.26f),
            1f to Color.Transparent,
            center = Offset.Zero,
            radius = haloRadius,
        )

        onDrawBehind {
            val fraction = progress().coerceIn(0f, targetProgress)
            val fillWidth = size.width * fraction
            if (fillWidth <= 0f) return@onDrawBehind

            val fillSize = Size(fillWidth, size.height)
            val reveal = (fraction / targetProgress).coerceIn(0f, 1f)
            val shineAlpha = minOf(reveal * 10f, (1f - reveal) * 12f, 1f)

            scale(scaleX = fillDirection, scaleY = 1f) {
                drawRoundRect(fill, size = fillSize, cornerRadius = radius)
                if (shineAlpha > 0f) {
                    fillClip.reset()
                    fillClip.addRoundRect(RoundRect(Rect(Offset.Zero, fillSize), radius))
                    clipPath(fillClip) {
                        translate(left = fillWidth - sweepWidth) {
                            drawRect(sweep, size = Size(sweepWidth, size.height), alpha = shineAlpha)
                        }
                        translate(left = fillWidth - sparkleInset, top = center.y) {
                            drawCircle(sparkleHalo, radius = haloRadius, center = Offset.Zero, alpha = shineAlpha)
                            drawPath(sparkle, color = Color.White, alpha = shineAlpha)
                        }
                        translate(left = fillWidth - trailingSparkleInset, top = size.height * 0.64f) {
                            scale(scale = 0.58f, pivot = Offset.Zero) {
                                val trailingAlpha = shineAlpha * 0.86f
                                drawCircle(sparkleHalo, radius = haloRadius, center = Offset.Zero, alpha = trailingAlpha)
                                drawPath(sparkle, color = Color.White, alpha = trailingAlpha)
                            }
                        }
                    }
                }
            }
        }
    }
