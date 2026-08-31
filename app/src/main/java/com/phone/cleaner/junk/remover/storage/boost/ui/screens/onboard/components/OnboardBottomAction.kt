package com.phone.cleaner.junk.remover.storage.boost.ui.screens.onboard.components

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.phone.cleaner.junk.remover.storage.boost.ui.common.AppButton

@Composable
internal fun OnboardBottomAction(
    isAdPage: Boolean,
    isLastPage: Boolean,
    buttonText: String,
    onFinish: () -> Unit,
    onNext: () -> Unit,
) {
    Spacer(modifier = Modifier.height(20.dp))
    if (!isAdPage) {
        AppButton(
            text = buttonText,
            onClick = {
                if (isLastPage) onFinish() else onNext()
            },
            modifier = Modifier.fillMaxWidth(),
            cornerRadius = 14.dp,
        )
    } else {
        // Keep bottom spacing so dots don't jump when ad page hides the button.
        Spacer(modifier = Modifier.height(48.dp))
    }
}
