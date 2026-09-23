package com.phone.cleaner.junk.remover.storage.boost.ui.screens.fix.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.domain.models.FixMyPhoneAction
import com.phone.cleaner.junk.remover.storage.boost.ui.common.bounceClick
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.states.FixMyPhoneUiState

private val ChangeProblemShape = RoundedCornerShape(26.dp)

@Composable
fun FixMyPhoneResultContent(
    state: FixMyPhoneUiState.Ready,
    onAction: (FixMyPhoneAction) -> Unit,
    onChangeProblem: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val diagnosis = state.diagnosis
    val listState = rememberLazyListState()

    LaunchedEffect(state.hasVerifySection) {
        if (state.hasVerifySection) listState.animateScrollToItem(0)
    }

    LazyColumn(
        modifier = modifier,
        state = listState,
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (state.hasVerifySection) {
            item(key = "verify") {
                FixMyPhoneVerifySection(
                    verifications = state.verifications,
                    isVerifying = state.isVerifying,
                )
            }
        }

        item(key = "result_hero") {
            FixMyPhoneResultHero(diagnosis = diagnosis)
        }

        item(key = "findings_header") {
            FixMyPhoneSectionHeader(title = stringResource(R.string.fix_findings_title))
        }

        items(
            items = diagnosis.findings,
            key = { it.id.name },
            contentType = { "fix_finding" },
        ) { finding ->
            FixMyPhoneFindingCard(finding = finding)
        }

        if (diagnosis.plan.isNotEmpty()) {
            item(key = "plan_header") {
                FixMyPhoneSectionHeader(
                    title = stringResource(R.string.fix_plan_title),
                    subtitle = stringResource(R.string.fix_plan_subtitle),
                )
            }

            item(key = "plan_steps") {
                Column {
                    diagnosis.plan.forEachIndexed { index, step ->
                        FixMyPhonePlanStepCard(
                            step = step,
                            isLast = index == diagnosis.plan.lastIndex,
                            onAction = onAction,
                        )
                    }
                }
            }
        }

        item(key = "change_problem") {
            ChangeProblemButton(
                onClick = onChangeProblem,
                modifier = Modifier.padding(top = 8.dp),
            )
        }
    }
}

@Composable
private fun ChangeProblemButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val accent = fixAccentColor()

    Text(
        text = stringResource(R.string.fix_change_problem),
        textAlign = TextAlign.Center,
        modifier = modifier
            .fillMaxWidth()
            .bounceClick(onClick = onClick)
            .clip(ChangeProblemShape)
            .background(accent.copy(alpha = 0.08f))
            .padding(vertical = 16.dp),
        style = MaterialTheme.typography.labelLarge.copy(
            fontWeight = FontWeight.Bold,
            fontSize = 14.5.sp,
            color = accent,
        ),
    )
}
