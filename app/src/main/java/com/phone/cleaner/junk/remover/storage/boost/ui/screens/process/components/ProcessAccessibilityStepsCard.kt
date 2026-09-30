package com.phone.cleaner.junk.remover.storage.boost.ui.screens.process.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.fromHtml
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.ui.common.appicon.AppIcon
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.process.models.ProcessAccessibilityStep
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.AppTheme
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.brandGradientBackground
import java.text.NumberFormat

private val CardShape = RoundedCornerShape(24.dp)
private val BadgeSize = 28.dp
private val ConnectorStart = 13.dp
private val AppIconSize = 36.dp
private val AppIconShape = RoundedCornerShape(10.dp)
private val ToggleWidth = 38.dp
private val ToggleHeight = 22.dp
private val ToggleThumbSize = 18.dp
private const val ALLOW_CHIP_ALPHA = 0.12f

@Composable
internal fun ProcessAccessibilityStepsCard(
    steps: List<ProcessAccessibilityStep>,
    modifier: Modifier = Modifier,
) {
    val colors = AppTheme.extendedColors
    Column(
        modifier = modifier
            .fillMaxWidth()
            .shadow(
                elevation = 12.dp,
                shape = CardShape,
                ambientColor = colors.contactShadow,
                spotColor = colors.contactShadow,
            )
            .clip(CardShape)
            .background(colors.glassSurface)
            .border(1.dp, colors.glassBorder, CardShape)
            .padding(16.dp),
    ) {
        steps.forEachIndexed { index, step ->
            StepRow(number = index + 1, step = step)
            if (index < steps.lastIndex) {
                StepConnector(modifier = Modifier.padding(start = ConnectorStart, top = 4.dp, bottom = 4.dp))
            }
        }
    }
}

@Composable
private fun StepRow(number: Int, step: ProcessAccessibilityStep) {
    val appName = stringResource(R.string.app_name)
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        StepNumberBadge(number = number)
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = highlightedStepText(stringResource(step.textRes, appName)),
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.bodyMedium.copy(
                fontSize = 14.sp,
                lineHeight = 20.sp,
                color = MaterialTheme.colorScheme.onBackground,
            ),
        )
        Spacer(modifier = Modifier.width(12.dp))
        StepPreview(step = step)
    }
}

@Composable
private fun StepNumberBadge(number: Int) {
    Box(
        modifier = Modifier
            .size(BadgeSize)
            .clip(CircleShape)
            .brandGradientBackground(CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = NumberFormat.getIntegerInstance().format(number),
            style = MaterialTheme.typography.labelMedium.copy(
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
            ),
        )
    }
}

@Composable
private fun StepPreview(step: ProcessAccessibilityStep) {
    when (step) {
        ProcessAccessibilityStep.FIND_APP -> OwnAppIconPreview()
        ProcessAccessibilityStep.TOGGLE_ON -> ToggleOnPreview()
        ProcessAccessibilityStep.ALLOW -> AllowChipPreview()
    }
}

@Composable
private fun OwnAppIconPreview() {
    AppIcon(
        packageName = LocalContext.current.packageName,
        contentDescription = null,
        modifier = Modifier
            .size(AppIconSize)
            .shadow(elevation = 4.dp, shape = AppIconShape)
            .clip(AppIconShape),
        fallbackRes = R.drawable.app_icon,
    )
}

@Composable
private fun ToggleOnPreview() {
    Box(
        modifier = Modifier
            .size(width = ToggleWidth, height = ToggleHeight)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.primary)
            .padding(2.dp),
        contentAlignment = Alignment.CenterEnd,
    ) {
        Box(
            modifier = Modifier
                .size(ToggleThumbSize)
                .clip(CircleShape)
                .background(Color.White),
        )
    }
}

@Composable
private fun AllowChipPreview() {
    val primary = MaterialTheme.colorScheme.primary
    Text(
        text = stringResource(R.string.allow),
        modifier = Modifier
            .clip(CircleShape)
            .background(primary.copy(alpha = ALLOW_CHIP_ALPHA))
            .padding(horizontal = 10.dp, vertical = 4.dp),
        style = MaterialTheme.typography.labelSmall.copy(
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = primary,
        ),
        maxLines = 1,
    )
}

@Composable
private fun highlightedStepText(html: String): AnnotatedString {
    val highlight = MaterialTheme.colorScheme.primary
    return remember(html, highlight) {
        val parsed = AnnotatedString.fromHtml(html)
        buildAnnotatedString {
            append(parsed)
            parsed.spanStyles
                .filter { it.item.fontWeight == FontWeight.Bold }
                .forEach { addStyle(SpanStyle(color = highlight), it.start, it.end) }
        }
    }
}
