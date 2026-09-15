package com.phone.cleaner.junk.remover.storage.boost.ui.screens.compress.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.ui.common.LottieView
import com.phone.cleaner.junk.remover.storage.boost.ui.common.bounceClick
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.AppMainColor
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.AppTheme
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.BrandGradient

@Composable
internal fun CompressSuccessContent(
    savedLabel: String,
    isSaving: Boolean,
    deleteOriginalLabel: String,
    preview: @Composable () -> Unit,
    onKeepBoth: () -> Unit,
    onDeleteOriginal: () -> Unit,
    back: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {

        Icon(
            modifier = Modifier
                .padding(vertical = 14.dp)
                .bounceClick {
                    back()
                },
            painter = painterResource(id = R.drawable.ic_close),
            contentDescription = "",
            tint = MaterialTheme.colorScheme.onBackground

        )

        preview()

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(MaterialTheme.colorScheme.secondaryContainer)
                .padding(13.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            LottieView(
                animationRes = R.raw.cleaner_success,
                modifier = Modifier.size(60.dp),
            )

            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                Text(
                    text = stringResource(R.string.compression_complete),
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = MaterialTheme.colorScheme.onBackground,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 18.sp,
                    ),
                    textAlign = TextAlign.Center,
                )
                Text(
                    text = stringResource(R.string.save_now, savedLabel),
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold,
                    ),
                    textAlign = TextAlign.Center,
                )
                Text(
                    text = stringResource(R.string.compress_success_hint),
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    ),
                    textAlign = TextAlign.Center,
                )
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        CompressSuccessActions(
            isSaving = isSaving,
            deleteOriginalLabel = deleteOriginalLabel,
            onKeepBoth = onKeepBoth,
            onDeleteOriginal = onDeleteOriginal,
        )
    }
}

@Composable
private fun CompressSuccessActions(
    isSaving: Boolean,
    deleteOriginalLabel: String,
    onKeepBoth: () -> Unit,
    onDeleteOriginal: () -> Unit,
) {
    if (isSaving) {
        Box(modifier = Modifier.fillMaxWidth()) {
            CircularProgressIndicator(
                color = AppMainColor,
                modifier = Modifier
                    .padding(vertical = 24.dp)
                    .align(Alignment.Center),
            )
        }
        return
    }

    CompressSuccessButton(
        text = stringResource(R.string.keep_both),
        textColor = MaterialTheme.colorScheme.onBackground,
        onClick = onKeepBoth,
        modifier = Modifier.background(
            color = AppTheme.extendedColors.mutedBackground,
            shape = RoundedCornerShape(40.dp),
        ),
    )

    CompressSuccessButton(
        text = deleteOriginalLabel,
        textColor = Color.White,
        onClick = onDeleteOriginal,
        modifier = Modifier.background(
            brush = BrandGradient.brush,
            shape = RoundedCornerShape(40.dp),
        ),
    )
}

@Composable
private fun CompressSuccessButton(
    text: String,
    textColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
            .clip(RoundedCornerShape(40.dp))
            .then(modifier)
            .bounceClick(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.titleMedium.copy(
                color = textColor,
                fontWeight = FontWeight.SemiBold,
            ),
            textAlign = TextAlign.Center,
        )
    }
}
