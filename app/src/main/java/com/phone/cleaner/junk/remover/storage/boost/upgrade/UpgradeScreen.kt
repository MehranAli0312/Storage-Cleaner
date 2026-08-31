package com.phone.cleaner.junk.remover.storage.boost.upgrade

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.topLevel.MyApp
import com.phone.cleaner.junk.remover.storage.boost.ui.common.AnimatedButton
import com.phone.cleaner.junk.remover.storage.boost.ui.common.getActivity
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.AppMainColor
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.AppTheme
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.Red
import com.phone.cleaner.junk.remover.storage.boost.upgrade.components.BillingTimeline
import com.phone.cleaner.junk.remover.storage.boost.upgrade.components.FeatureChecklist
import com.phone.cleaner.junk.remover.storage.boost.upgrade.components.FooterLink
import com.phone.cleaner.junk.remover.storage.boost.upgrade.components.FreeTrialToggle
import com.phone.cleaner.junk.remover.storage.boost.upgrade.components.PlanOptionCard
import com.phone.cleaner.junk.remover.storage.boost.upgrade.components.ProValueCard
import com.phone.cleaner.junk.remover.storage.boost.upgrade.components.StorageUrgencySection
import com.phone.cleaner.junk.remover.storage.boost.upgrade.components.UpgradeTopBar
import com.phone.cleaner.junk.remover.storage.boost.upgrade.data.UrgencyOrange
import com.phone.cleaner.junk.remover.storage.boost.upgrade.data.formatCurrencyAmount
import com.phone.cleaner.junk.remover.storage.boost.upgrade.data.formatTrialEndDate
import com.phone.cleaner.junk.remover.storage.boost.upgrade.data.readMediaBadgeCounts
import com.phone.cleaner.junk.remover.storage.boost.upgrade.data.readStorageStats
import com.phone.cleaner.junk.remover.storage.boost.util.PRIVACY_POLICY
import com.phone.cleaner.junk.remover.storage.boost.util.TERMS_OF_USE
import com.example.common.showToast
import org.koin.androidx.compose.koinViewModel

@Composable
fun UpgradeScreen(
    navController: NavHostController,
    upgradeViewModel: UpgradeViewModel = koinViewModel(),
) {
    val context = LocalContext.current
    val uriHandler = LocalUriHandler.current
    val activity = getActivity() ?: return
    val colors = MaterialTheme.colorScheme
    val extended = AppTheme.extendedColors

    val purchased by MyApp.appPurchased.collectAsState()
    val weeklyPrice by upgradeViewModel.proWeeklyPrice.collectAsState()
    val yearlyPrice by upgradeViewModel.proYearlyPrice.collectAsState()

    var freeTrialEnabled by remember { mutableStateOf(true) }
    var selectedPlan by remember { mutableStateOf(ProVersionTypeEnum.YEARLY) }

    val storageStats = remember { readStorageStats(context) }
    val mediaCounts = remember { readMediaBadgeCounts(context) }

    val trialDays = when {
        freeTrialEnabled && weeklyPrice.trialPeriodDays > 0 -> weeklyPrice.trialPeriodDays
        freeTrialEnabled && yearlyPrice.trialPeriodDays > 0 -> yearlyPrice.trialPeriodDays
        freeTrialEnabled -> 3
        else -> 0
    }

    val selectedPrice = when (selectedPlan) {
        ProVersionTypeEnum.WEEKLY -> weeklyPrice
        ProVersionTypeEnum.YEARLY -> yearlyPrice
        ProVersionTypeEnum.MONTHLY -> yearlyPrice
    }

    val trialEndLabel = remember(trialDays) {
        formatTrialEndDate(trialDays.coerceAtLeast(3))
    }

    LaunchedEffect(purchased) {
        if (purchased) {
            context.showToast(context.getString(R.string.welcome_to_pro_version))
            navController.popBackStack()
        }
    }

    LaunchedEffect(freeTrialEnabled) {
        if (freeTrialEnabled) {
            selectedPlan = ProVersionTypeEnum.WEEKLY
        } else if (selectedPlan == ProVersionTypeEnum.WEEKLY) {
            selectedPlan = ProVersionTypeEnum.YEARLY
        }
    }

    BackHandler { navController.popBackStack() }

    val progressColor = when {
        storageStats.usedPercent >= 80 -> Red
        storageStats.usedPercent >= 50 -> UrgencyOrange
        else -> AppMainColor
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        colors.background,
                        extended.mutedBackground,
                        colors.background,
                    )
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
        ) {
            UpgradeTopBar(
                onRestore = {
                    upgradeViewModel.restorePurchase { restored ->
                        context.showToast(
                            context.getString(
                                if (restored) R.string.upgrade_restore_success
                                else R.string.upgrade_restore_empty
                            )
                        )
                    }
                },
                onClose = { navController.popBackStack() },
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = stringResource(R.string.upgrade_title),
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 26.sp,
                    ),
                    color = colors.surface,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = stringResource(R.string.upgrade_subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.onSurface,
                    textAlign = TextAlign.Center,
                )

                Spacer(Modifier.height(22.dp))

                StorageUrgencySection(
                    photoCount = mediaCounts.photos,
                    fileCount = mediaCounts.files,
                    usedPercent = storageStats.usedPercent,
                    progressColor = progressColor,
                )

                Spacer(Modifier.height(22.dp))

                FeatureChecklist()

                Spacer(Modifier.height(18.dp))

                ProValueCard(
                    weeklyPrice = weeklyPrice,
                    yearlyPrice = yearlyPrice,
                    freeTrialEnabled = freeTrialEnabled,
                    trialDays = trialDays,
                )

                Spacer(Modifier.height(12.dp))

                FreeTrialToggle(
                    enabled = freeTrialEnabled,
                    onToggle = { freeTrialEnabled = it },
                )

                Spacer(Modifier.height(14.dp))

                AnimatedVisibility(
                    visible = freeTrialEnabled,
                    enter = fadeIn(),
                    exit = fadeOut(),
                ) {
                    BillingTimeline(
                        trialDays = trialDays.coerceAtLeast(3),
                        trialEndLabel = trialEndLabel,
                        priceLabel = selectedPrice.displayPrice().ifEmpty {
                            weeklyPrice.displayPrice().ifEmpty { yearlyPrice.displayPrice() }
                        },
                    )
                }

                Spacer(Modifier.height(14.dp))

                PlanOptionCard(
                    title = stringResource(R.string.upgrade_yearly_access),
                    primaryPrice = stringResource(
                        R.string.upgrade_just_per_year,
                        yearlyPrice.displayPrice().ifEmpty { "â€”" },
                    ),
                    secondaryPrice = if (yearlyPrice.isAvailable) {
                        stringResource(
                            R.string.upgrade_per_week,
                            formatCurrencyAmount(
                                yearlyPrice.currencyCode,
                                yearlyPrice.weeklyEquivalent(),
                            ),
                        )
                    } else null,
                    selected = selectedPlan == ProVersionTypeEnum.YEARLY,
                    showBestOffer = true,
                    onClick = { selectedPlan = ProVersionTypeEnum.YEARLY },
                )

                Spacer(Modifier.height(10.dp))

                if (freeTrialEnabled) {
                    PlanOptionCard(
                        title = stringResource(
                            R.string.upgrade_trial_plan_title,
                            trialDays.coerceAtLeast(3),
                        ),
                        primaryPrice = stringResource(
                            R.string.upgrade_then_per_week,
                            weeklyPrice.displayPrice().ifEmpty { "â€”" },
                        ),
                        secondaryPrice = null,
                        selected = selectedPlan == ProVersionTypeEnum.WEEKLY,
                        showBestOffer = false,
                        accentPrice = true,
                        onClick = { selectedPlan = ProVersionTypeEnum.WEEKLY },
                    )
                } else {
                    PlanOptionCard(
                        title = stringResource(R.string.upgrade_weekly_access),
                        primaryPrice = weeklyPrice.displayPrice().ifEmpty { "â€”" },
                        secondaryPrice = stringResource(R.string.weekly),
                        selected = selectedPlan == ProVersionTypeEnum.WEEKLY,
                        showBestOffer = false,
                        onClick = { selectedPlan = ProVersionTypeEnum.WEEKLY },
                    )
                }

                Spacer(Modifier.height(14.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_check_mark),
                        contentDescription = null,
                        tint = colors.surface,
                        modifier = Modifier.size(14.dp),
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.upgrade_auto_renew),
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.onSurface,
                    )
                }

                Spacer(Modifier.height(8.dp))
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp)
                    .padding(bottom = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                AnimatedButton(
                    cornerRadius = 16.dp,
                    horizontal = 8.dp,
                    vertical = 4.dp,
                    onClick = {
                        upgradeViewModel.makePurchase(
                            selectedPlan,
                            activity,
                            preferFreeTrial = freeTrialEnabled,
                        )
                    },
                ) {
                    Text(
                        text = stringResource(
                            if (freeTrialEnabled) R.string.upgrade_start_free_trial
                            else R.string.upgrade_continue
                        ),
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                        ),
                        textAlign = TextAlign.Center,
                    )
                }

                Spacer(Modifier.height(8.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    FooterLink(stringResource(R.string.upgrade_privacy)) {
                        if (PRIVACY_POLICY.isNotEmpty()) uriHandler.openUri(PRIVACY_POLICY)
                    }
                    Text(
                        text = stringResource(R.string.upgrade_cancel_anytime),
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.onSurface.copy(alpha = 0.7f),
                    )
                    FooterLink(stringResource(R.string.upgrade_terms)) {
                        if (TERMS_OF_USE.isNotEmpty()) uriHandler.openUri(TERMS_OF_USE)
                    }
                }
            }
        }
    }
}
