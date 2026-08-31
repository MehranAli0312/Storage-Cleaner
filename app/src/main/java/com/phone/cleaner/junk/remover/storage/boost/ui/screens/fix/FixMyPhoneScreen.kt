package com.phone.cleaner.junk.remover.storage.boost.ui.screens.fix

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.domain.models.FixMyPhoneAction
import com.phone.cleaner.junk.remover.storage.boost.domain.models.FixMyPhoneProblem
import com.phone.cleaner.junk.remover.storage.boost.permission.LocalAppPermissionManager
import com.phone.cleaner.junk.remover.storage.boost.ui.common.AppBar
import com.phone.cleaner.junk.remover.storage.boost.ui.common.OnResumeEffect
import com.phone.cleaner.junk.remover.storage.boost.ui.common.bounceClick
import com.phone.cleaner.junk.remover.storage.boost.ui.common.click
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.fix.components.FixMyPhoneFindingCard
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.fix.components.FixMyPhonePlanStepCard
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.fix.components.FixMyPhoneProblemCard
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.fix.components.FixMyPhoneShimmer
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.fix.components.FixMyPhoneVerifySection
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.fix.data.fixMyPhoneProblemItems
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.fix.data.problemItemOf
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.fix.data.runFixMyPhoneAction
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.states.FixMyPhoneUiState
import com.phone.cleaner.junk.remover.storage.boost.ui.vm.FixMyPhoneViewModel
import org.koin.androidx.compose.koinViewModel

/**
 * The one screen behind Fix My Phone: pick a problem, see what the device says about it, and
 * work through the plan.
 *
 * The screen itself asks for no permission — each step inherits the gate its own destination
 * already declares — and it starts nothing until the user has named the problem, so opening it
 * costs a list of nine cards and nothing else.
 */
@Composable
fun FixMyPhoneScreen(
    navController: NavHostController,
    viewModel: FixMyPhoneViewModel = koinViewModel(),
) {
    val context = LocalContext.current
    val permissionManager = LocalAppPermissionManager.current
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    // A step sends the user away and the answer only arrives when they come back, so the
    // re-read is hung off resume rather than off the tap that started it.
    OnResumeEffect { viewModel.verifyAfterReturn() }

    val hasDiagnosis = uiState !is FixMyPhoneUiState.SelectingProblem

    // Back out of a diagnosis to the problem list first: the readings behind it are the only
    // "before" there is, and leaving the screen is what throws them away.
    BackHandler(enabled = hasDiagnosis) { viewModel.backToProblems() }

    val onAction: (FixMyPhoneAction) -> Unit = { action ->
        runFixMyPhoneAction(
            action = action,
            context = context,
            navController = navController,
            permissionManager = permissionManager,
            onOpened = viewModel::onActionOpened,
        )
    }

    Column(modifier = Modifier.fillMaxSize()) {
        AppBar(
            text = stringResource(R.string.fix_my_phone),
            navItem = {
                Icon(
                    painter = painterResource(R.drawable.ic_back),
                    contentDescription = stringResource(R.string.back),
                    tint = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.bounceClick {
                        if (hasDiagnosis) {
                            viewModel.backToProblems()
                        } else {
                            navController.popBackStack()
                        }
                    },
                )
            },
            menuItems = {},
        )

        when (val state = uiState) {
            is FixMyPhoneUiState.SelectingProblem -> ProblemPicker(
                onSelect = viewModel::selectProblem,
            )

            is FixMyPhoneUiState.Diagnosing -> FixMyPhoneShimmer(Modifier.weight(1f))

            is FixMyPhoneUiState.Ready -> DiagnosisResult(
                state = state,
                onAction = onAction,
                onChangeProblem = viewModel::backToProblems,
            )
        }
    }
}

@Composable
private fun ColumnScope.ProblemPicker(
    onSelect: (FixMyPhoneProblem) -> Unit,
) {
    LazyColumn(
        modifier = Modifier
            .weight(1f)
            .fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item(key = "prompt") {
            SectionText(
                title = stringResource(R.string.fix_pick_title),
                subtitle = stringResource(R.string.fix_pick_subtitle),
            )
        }

        items(
            items = fixMyPhoneProblemItems,
            key = { it.problem.name },
            contentType = { "fix_problem" },
        ) { item ->
            FixMyPhoneProblemCard(item = item, onClick = { onSelect(item.problem) })
        }
    }
}

@Composable
private fun ColumnScope.DiagnosisResult(
    state: FixMyPhoneUiState.Ready,
    onAction: (FixMyPhoneAction) -> Unit,
    onChangeProblem: () -> Unit,
) {
    val diagnosis = state.diagnosis

    LazyColumn(
        modifier = Modifier
            .weight(1f)
            .fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item(key = "headline") {
            SectionText(
                title = stringResource(problemItemOf(diagnosis.problem).title),
                subtitle = stringResource(
                    if (diagnosis.hasMeasuredCause) {
                        R.string.fix_result_measured
                    } else {
                        R.string.fix_result_unmeasured
                    },
                ),
            )
        }

        if (state.hasVerifySection) {
            item(key = "verify") {
                FixMyPhoneVerifySection(
                    verifications = state.verifications,
                    isVerifying = state.isVerifying,
                )
            }
        }

        item(key = "findings_header") {
            SectionText(title = stringResource(R.string.fix_findings_title))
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
                SectionText(
                    title = stringResource(R.string.fix_plan_title),
                    subtitle = stringResource(R.string.fix_plan_subtitle),
                )
            }

            items(
                items = diagnosis.plan,
                key = { it.order },
                contentType = { "fix_plan_step" },
            ) { step ->
                FixMyPhonePlanStepCard(step = step, onAction = onAction)
            }
        }

        item(key = "change_problem") {
            Text(
                text = stringResource(R.string.fix_change_problem),
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .click(onClick = onChangeProblem)
                    .padding(vertical = 12.dp),
            )
        }
    }
}

@Composable
private fun SectionText(title: String, subtitle: String? = null) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall.copy(
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = MaterialTheme.colorScheme.onBackground,
            ),
        )
        if (subtitle != null) {
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall.copy(
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                    fontSize = 13.sp,
                ),
                modifier = Modifier.padding(top = 4.dp),
            )
        }
    }
}
