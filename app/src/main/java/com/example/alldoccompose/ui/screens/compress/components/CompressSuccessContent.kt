package com.example.alldoccompose.ui.screens.compress.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.alldoccompose.R
import com.example.alldoccompose.ui.common.LottieView
import com.example.alldoccompose.ui.common.bounceClick
import com.example.alldoccompose.ui.theme.AppMainColor
import com.example.alldoccompose.ui.theme.AppSecondaryColor

@Composable
internal fun CompressSuccessContent(
    savedLabel: String,
    isSaving: Boolean,
    deleteOriginalLabel: String,
    preview: @Composable () -> Unit,
    onKeepBoth: () -> Unit,
    onDeleteOriginal: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(modifier = Modifier.height(24.dp))

        preview()

        Spacer(modifier = Modifier.height(28.dp))

        Text(
            text = stringResource(R.string.compression_complete),
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold),
            textAlign = TextAlign.Center,
        )

        Spacer(modifier = Modifier.height(12.dp))

        CompressSuccessSavedHero(savedLabel = savedLabel)

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = stringResource(R.string.compress_success_hint),
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 12.dp),
        )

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
private fun CompressSuccessSavedHero(savedLabel: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(72.dp),
        contentAlignment = Alignment.Center,
    ) {
        LottieView(
            animationRes = R.raw.cleaner_success,
            modifier = Modifier
                .size(140.dp)
                .align(Alignment.Center),
        )
        Text(
            text = stringResource(R.string.save_now, savedLabel),
            style = MaterialTheme.typography.headlineSmall.copy(
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                brush = Brush.linearGradient(
                    colors = listOf(
                        AppMainColor,
                        AppSecondaryColor,
                    ),
                ),
            ),
            textAlign = TextAlign.Center,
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
        CircularProgressIndicator(
            color = AppMainColor,
            modifier = Modifier.padding(vertical = 24.dp),
        )
        return
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
            .padding(horizontal = 10.dp)
            .bounceClick(onClick = onKeepBoth),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        border = BorderStroke(1.5.dp, AppMainColor),
        elevation = CardDefaults.cardElevation(0.dp),
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = stringResource(R.string.keep_both),
                style = MaterialTheme.typography.titleSmall.copy(
                    color = AppMainColor,
                    fontWeight = FontWeight.SemiBold,
                ),
            )
        }
    }
    Spacer(modifier = Modifier.height(10.dp))
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
            .padding(horizontal = 10.dp)
            .bounceClick(onClick = onDeleteOriginal),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        elevation = CardDefaults.cardElevation(0.dp),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    brush = Brush.horizontalGradient(
                        colors = listOf(AppMainColor, AppSecondaryColor),
                    ),
                    shape = RoundedCornerShape(14.dp),
                ),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = deleteOriginalLabel,
                style = MaterialTheme.typography.titleSmall.copy(
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                ),
            )
        }
    }
    Spacer(modifier = Modifier.height(20.dp))
}
