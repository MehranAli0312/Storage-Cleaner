package com.phone.cleaner.junk.remover.storage.boost.ui.screens.dialog

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.ui.common.AnimatedButton
import com.phone.cleaner.junk.remover.storage.boost.ui.common.bounceClick

@Composable
fun RateUsDialog(
    maxStars: Int = 5,
    rating: Float,
    openFullDialogCustom: MutableState<Boolean>,
    onRatingChanged: (Float) -> Unit,
    onRatingCallback: () -> Unit
) {
    if (openFullDialogCustom.value) {

        val density = LocalDensity.current.density
        val starSize = (12f * density).dp
        val starSpacing = (6f * density).dp


        Dialog(onDismissRequest = {
            openFullDialogCustom.value = false
        }) {

            Column(
                modifier = Modifier
                    .background(
                        MaterialTheme.colorScheme.secondaryContainer, MaterialTheme.shapes.medium
                    )
                    .padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally
            ) {

                Box(
                    modifier = Modifier
                        .fillMaxWidth(),
                    contentAlignment = Alignment.CenterEnd
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_close),
                        contentDescription = stringResource(R.string.clear_selection),
                        tint = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.bounceClick {
                            openFullDialogCustom.value = false
                        },
                    )
                }

                Image(painter = painterResource(R.drawable.vector_rate_us), "")


                Spacer(modifier = Modifier.height(20.dp))

                Text(
                    text = stringResource(R.string.rate_us_description),
                    style = MaterialTheme.typography.titleSmall.copy(
                        color = MaterialTheme.colorScheme.onBackground,
                    ),
                    textAlign = TextAlign.Center,
                )

                Row(
                    modifier = Modifier
                        .selectableGroup()
                        .padding(vertical = 30.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    for (i in 1..maxStars) {
                        val isSelected = i <= rating
                        val icon =
                            if (isSelected) painterResource(R.drawable.ic_rate_star) else painterResource(
                                R.drawable.ic_rate
                            )
                        Image(
                            painter = icon,
                            contentDescription = null,
                            modifier = Modifier
                                .selectable(
                                    selected = isSelected,
                                    onClick = {
                                        onRatingChanged(i.toFloat())
                                    }
                                )
                                .width(starSize)
                                .height(starSize)
                        )

                        if (i < maxStars) {
                            Spacer(modifier = Modifier.width(starSpacing))
                        }
                    }
                }

                AnimatedButton(onClick = {
                    onRatingCallback()
                }, contentBlock = {
                    Text(
                        text = stringResource(R.string.please_rate),
                        style = MaterialTheme.typography.titleMedium.copy(
                            color = MaterialTheme.colorScheme.onPrimary,
                        ),
                        textAlign = TextAlign.Center
                    )
                })

            }
        }
    }
}