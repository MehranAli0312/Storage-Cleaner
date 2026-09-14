package com.phone.cleaner.junk.remover.storage.boost.ui.screens.dialog

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.ui.common.LottieView
import com.phone.cleaner.junk.remover.storage.boost.ui.common.bounceClick
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.bottomSheet.ExitDialogButton
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.BrandGradient
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.brandGradientBackground
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.milliseconds

@Composable
fun DeleteConfirmationDialog(
    visible: Boolean,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
    countdownSeconds: Int = 3,
    title: String? = null,
    message: String? = null,
) {
    if (!visible) return

    var remainingSeconds by remember(visible) { mutableIntStateOf(countdownSeconds) }
    var isConfirmed by remember(visible) { mutableStateOf(false) }
    val isDeleteEnabled = remainingSeconds == 0

    LaunchedEffect(true) {
        remainingSeconds = countdownSeconds
        while (remainingSeconds > 0) {
            delay(1_000.milliseconds)
            remainingSeconds--
        }
    }

    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(MaterialTheme.colorScheme.secondaryContainer)
                .padding(horizontal = 24.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {

            LottieView(
                animationRes = R.raw.delete,
                modifier = Modifier.size(70.dp),
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = title ?: stringResource(R.string.delete_dialog_title),
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                ),
                textAlign = TextAlign.Center,
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = message ?: stringResource(R.string.delete_dialog_message),
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.75f),
                ),
                textAlign = TextAlign.Center,
            )

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(20.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                ExitDialogButton(
                    text = stringResource(R.string.no),
                    textColor = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier
                        .weight(1f)
                        .background(
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.3f),
                            shape = RoundedCornerShape(40.dp),
                        ),
                    onClick = { onDismiss() },
                )

                ExitDialogButton(
                    text = if (isDeleteEnabled) {
                        stringResource(R.string.delete_dialog_confirm)
                    } else {
                        stringResource(
                            R.string.delete_dialog_confirm_countdown,
                            remainingSeconds
                        )
                    },
                    textColor = Color.White,
                    modifier = Modifier
                        .weight(1f)
                        .background(
                            brush = BrandGradient.brush,
                            shape = RoundedCornerShape(40.dp),
                        ),
                    onClick = {
                        if (isDeleteEnabled && !isConfirmed) {
                            isConfirmed = true
                            onConfirm()
                        }
                    },
                )
            }
        }
    }
}
