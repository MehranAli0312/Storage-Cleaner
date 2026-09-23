package com.phone.cleaner.junk.remover.storage.boost.ui.screens.contacts.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.domain.contact.model.ContactHubCounts
import com.phone.cleaner.junk.remover.storage.boost.ui.common.ShimmerBlock
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.AppMainColor
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.AppSecondaryColor
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.Icon3DAmberStart
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.Icon3DRoseStart
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.OrbIndigo
import com.valentinilk.shimmer.shimmer
import java.text.NumberFormat

private val SummaryShape = RoundedCornerShape(24.dp)
private val SummaryBrush = Brush.linearGradient(listOf(AppMainColor, OrbIndigo, AppSecondaryColor))
private val SummaryMutedText = Color.White.copy(alpha = 0.82f)
private val SummaryDecoration = Color.White.copy(alpha = 0.08f)

@Composable
fun ContactSummaryCard(
    counts: ContactHubCounts,
    isLoading: Boolean,
    modifier: Modifier = Modifier,
) {
    val totalContacts = remember(counts.allContactsCount) {
        NumberFormat.getIntegerInstance().format(counts.allContactsCount)
    }
    Box(
        modifier = modifier
            .fillMaxWidth()
            .shadow(
                elevation = 14.dp,
                shape = SummaryShape,
                ambientColor = AppMainColor,
                spotColor = AppMainColor,
            )
            .clip(SummaryShape)
            .background(SummaryBrush)
            .summaryDecorations(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                SummaryHeadline(
                    totalContacts = totalContacts,
                    isLoading = isLoading,
                    modifier = Modifier.weight(1f),
                )
                Spacer(Modifier.width(12.dp))
                Image(
                    painter = painterResource(R.drawable.ic_contact_address_book_3d),
                    contentDescription = null,
                    modifier = Modifier.size(width = 90.dp, height = 96.dp),
                )
            }
            Spacer(Modifier.height(12.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                SummaryChip(
                    text = stringResource(R.string.contact_summary_duplicates, counts.duplicateGroupTotal),
                    dotColor = Icon3DRoseStart,
                )
                SummaryChip(
                    text = stringResource(R.string.contact_summary_incomplete, counts.incompleteContactTotal),
                    dotColor = Icon3DAmberStart,
                )
            }
        }
    }
}

@Composable
private fun SummaryHeadline(
    totalContacts: String,
    isLoading: Boolean,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier) {
        Text(
            text = stringResource(R.string.contact_summary_title),
            style = MaterialTheme.typography.bodyMedium.copy(
                fontWeight = FontWeight.Medium,
                fontSize = 13.sp,
                color = SummaryMutedText,
            ),
        )
        if (isLoading) {
            ShimmerBlock(
                modifier = Modifier
                    .padding(vertical = 8.dp)
                    .width(110.dp)
                    .height(34.dp)
                    .shimmer(),
                corner = 8.dp,
                alpha = 0.5f,
            )
        } else {
            Text(
                text = totalContacts,
                style = MaterialTheme.typography.headlineLarge.copy(
                    fontWeight = FontWeight.Black,
                    fontSize = 38.sp,
                    lineHeight = 46.sp,
                    color = Color.White,
                ),
            )
        }
        Text(
            text = stringResource(R.string.contact_summary_subtitle),
            style = MaterialTheme.typography.bodyMedium.copy(
                fontWeight = FontWeight.Medium,
                fontSize = 13.sp,
                color = SummaryMutedText,
            ),
        )
    }
}

private fun Modifier.summaryDecorations(): Modifier = drawBehind {
    val centerFromEnd = 36.dp.toPx()
    val centerX = if (layoutDirection == LayoutDirection.Rtl) centerFromEnd else size.width - centerFromEnd
    val center = Offset(centerX, 52.dp.toPx())
    drawCircle(color = SummaryDecoration, radius = 110.dp.toPx(), center = center)
    drawCircle(color = SummaryDecoration, radius = 65.dp.toPx(), center = center)
}

@Composable
private fun SummaryChip(
    text: String,
    dotColor: Color,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .clip(CircleShape)
            .background(Color.White.copy(alpha = 0.2f))
            .padding(horizontal = 10.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(dotColor),
        )
        Spacer(Modifier.width(6.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.SemiBold,
                fontSize = 12.sp,
                color = Color.White,
            ),
        )
    }
}
