package com.example.alldoccompose.upgrade

import android.content.Context
import android.os.Environment
import android.os.StatFs
import android.provider.MediaStore
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.example.alldoccompose.R
import com.example.alldoccompose.topLevel.MyApp
import com.example.alldoccompose.ui.common.AnimatedButton
import com.example.alldoccompose.ui.common.bounceClick
import com.example.alldoccompose.ui.common.getActivity
import com.example.alldoccompose.ui.theme.AppMainColor
import com.example.alldoccompose.ui.theme.AppTheme
import com.example.alldoccompose.ui.theme.Red
import com.example.alldoccompose.util.PRIVACY_POLICY
import com.example.alldoccompose.util.TERMS_OF_USE
import com.example.common.showToast
import org.koin.androidx.compose.koinViewModel
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import kotlin.math.roundToInt

private val UrgencyOrange = Color(0xFFFF8A3D)
private val BestOfferGreen = Color(0xFF22C55E)
private val TrialBadgeGreen = Color(0xFF16A34A)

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
                .statusBarsPadding()
                .navigationBarsPadding()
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
                        yearlyPrice.displayPrice().ifEmpty { "—" },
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
                            weeklyPrice.displayPrice().ifEmpty { "—" },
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
                        primaryPrice = weeklyPrice.displayPrice().ifEmpty { "—" },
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

@Composable
private fun UpgradeTopBar(
    onRestore: () -> Unit,
    onClose: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = stringResource(R.string.upgrade_restore),
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.bounceClick(onClick = onRestore),
        )
        Icon(
            painter = painterResource(R.drawable.ic_close),
            contentDescription = stringResource(R.string.close),
            tint = MaterialTheme.colorScheme.surface,
            modifier = Modifier
                .size(24.dp)
                .bounceClick(onClick = onClose),
        )
    }
}

@Composable
private fun StorageUrgencySection(
    photoCount: Int,
    fileCount: Int,
    usedPercent: Int,
    progressColor: Color,
) {
    val colors = MaterialTheme.colorScheme
    val extended = AppTheme.extendedColors

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly,
    ) {
        StorageAppBadge(
            iconRes = R.drawable.ic_duplicate_photos,
            label = stringResource(R.string.upgrade_photos),
            badgeCount = photoCount,
        )
        StorageAppBadge(
            iconRes = R.drawable.ic_files,
            label = stringResource(R.string.upgrade_files),
            badgeCount = fileCount,
        )
    }

    Spacer(Modifier.height(16.dp))

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(10.dp)
            .clip(RoundedCornerShape(50))
            .background(extended.stroke.copy(alpha = 0.55f))
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(usedPercent.coerceIn(0, 100) / 100f)
                .fillMaxHeight()
                .clip(RoundedCornerShape(50))
                .background(progressColor)
        )
    }

    Spacer(Modifier.height(8.dp))

    Text(
        text = buildAnnotatedString {
            withStyle(
                SpanStyle(
                    color = progressColor,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                )
            ) {
                append("$usedPercent")
            }
            withStyle(SpanStyle(color = colors.surface, fontSize = 15.sp)) {
                append(" from 100% ")
            }
            withStyle(
                SpanStyle(
                    color = progressColor,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp,
                )
            ) {
                append("used")
            }
        },
        textAlign = TextAlign.Center,
    )
}

@Composable
private fun StorageAppBadge(
    iconRes: Int,
    label: String,
    badgeCount: Int,
) {
    val colors = MaterialTheme.colorScheme
    val extended = AppTheme.extendedColors

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(extended.softAccent)
                    .border(1.dp, extended.cardBorder, RoundedCornerShape(16.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painter = painterResource(iconRes),
                    contentDescription = label,
                    tint = Color.Unspecified,
                    modifier = Modifier.size(34.dp),
                )
            }
            if (badgeCount > 0) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .offset(x = 6.dp, y = (-6).dp)
                        .background(Red, CircleShape)
                        .padding(horizontal = 6.dp, vertical = 2.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = badgeCount.coerceAtMost(999).toString(),
                        color = Color.White,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }
        Spacer(Modifier.height(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = colors.surface,
        )
    }
}

@Composable
private fun FeatureChecklist() {
    val features = listOf(
        R.string.upgrade_feature_unlimited,
        R.string.upgrade_feature_compress,
        R.string.upgrade_feature_ai,
    )

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        features.forEach { res ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(22.dp)
                        .clip(CircleShape)
                        .background(AppMainColor),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_check_mark),
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(12.dp),
                    )
                }
                Spacer(Modifier.width(10.dp))
                Text(
                    text = stringResource(res),
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                    color = MaterialTheme.colorScheme.surface,
                )
            }
        }
    }
}

@Composable
private fun ProValueCard(
    weeklyPrice: PlanPriceInfo,
    yearlyPrice: PlanPriceInfo,
    freeTrialEnabled: Boolean,
    trialDays: Int,
) {
    val colors = MaterialTheme.colorScheme
    val extended = AppTheme.extendedColors
    val priceText = when {
        freeTrialEnabled && weeklyPrice.isAvailable -> {
            stringResource(
                R.string.upgrade_trial_then_price,
                trialDays.coerceAtLeast(3),
                weeklyPrice.displayPrice() + " / week",
            )
        }

        yearlyPrice.isAvailable -> {
            stringResource(R.string.upgrade_just_per_year, yearlyPrice.displayPrice())
        }

        weeklyPrice.isAvailable -> weeklyPrice.displayPrice()
        else -> stringResource(R.string.upgrade_pro_card_features)
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(colors.secondaryContainer)
            .border(1.dp, extended.cardBorder, RoundedCornerShape(16.dp))
            .padding(16.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                painter = painterResource(R.drawable.ic_pro),
                contentDescription = null,
                tint = Color.Unspecified,
                modifier = Modifier.size(22.dp),
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = stringResource(R.string.upgrade_pro_card_title),
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = colors.surface,
            )
        }
        Spacer(Modifier.height(8.dp))
        Text(
            text = stringResource(R.string.upgrade_pro_card_features),
            style = MaterialTheme.typography.bodySmall,
            color = colors.onSurface,
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = priceText,
            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
            color = colors.onSurface,
        )
    }
}

@Composable
private fun FreeTrialToggle(
    enabled: Boolean,
    onToggle: (Boolean) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val extended = AppTheme.extendedColors

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(colors.secondaryContainer)
            .border(1.dp, extended.cardBorder, RoundedCornerShape(14.dp))
            .padding(horizontal = 16.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = stringResource(R.string.upgrade_free_trial_enabled),
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
            color = colors.surface,
        )
        Switch(
            checked = enabled,
            onCheckedChange = onToggle,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = AppMainColor,
                uncheckedThumbColor = Color.White,
                uncheckedTrackColor = extended.stroke,
            ),
        )
    }
}

@Composable
private fun BillingTimeline(
    trialDays: Int,
    trialEndLabel: String,
    priceLabel: String,
) {
    val colors = MaterialTheme.colorScheme

    Column(modifier = Modifier.fillMaxWidth()) {
        TimelineRow(
            label = stringResource(R.string.upgrade_from_today),
            trailing = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(TrialBadgeGreen)
                            .padding(horizontal = 10.dp, vertical = 4.dp),
                    ) {
                        Text(
                            text = stringResource(R.string.upgrade_days_free, trialDays),
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = stringResource(R.string.upgrade_price_zero),
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                        color = colors.surface,
                    )
                }
            },
            showConnector = true,
        )
        TimelineRow(
            label = stringResource(R.string.upgrade_to_date, trialEndLabel),
            trailing = {
                Text(
                    text = priceLabel.ifEmpty { "—" },
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                    color = colors.surface,
                )
            },
            showConnector = false,
        )
    }
}

@Composable
private fun TimelineRow(
    label: String,
    trailing: @Composable () -> Unit,
    showConnector: Boolean,
) {
    val colors = MaterialTheme.colorScheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.width(16.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(colors.surface)
            )
            if (showConnector) {
                Box(
                    modifier = Modifier
                        .width(1.5.dp)
                        .height(28.dp)
                        .background(colors.surface.copy(alpha = 0.35f))
                )
            }
        }
        Spacer(Modifier.width(10.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = colors.surface,
            modifier = Modifier.weight(1f),
        )
        trailing()
    }
}

@Composable
private fun PlanOptionCard(
    title: String,
    primaryPrice: String,
    secondaryPrice: String?,
    selected: Boolean,
    showBestOffer: Boolean,
    accentPrice: Boolean = false,
    onClick: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val extended = AppTheme.extendedColors
    val borderColor = if (selected) colors.surface else extended.cardBorder
    val borderWidth = if (selected) 2.dp else 1.dp

    Box(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .border(borderWidth, borderColor, RoundedCornerShape(14.dp))
                .background(colors.secondaryContainer)
                .bounceClick(onClick = onClick)
                .padding(horizontal = 14.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(20.dp)
                    .border(
                        width = 2.dp,
                        color = if (selected) colors.surface else colors.onSurface,
                        shape = CircleShape,
                    ),
                contentAlignment = Alignment.Center,
            ) {
                if (selected) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(colors.surface)
                    )
                }
            }

            Spacer(Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = colors.surface,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = primaryPrice,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (accentPrice) AppMainColor else colors.onSurface,
                )
            }

            if (!secondaryPrice.isNullOrBlank()) {
                Text(
                    text = secondaryPrice,
                    style = MaterialTheme.typography.labelSmall,
                    color = AppMainColor,
                )
            }
        }

        if (showBestOffer) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = (-10).dp, y = (-10).dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(BestOfferGreen)
                    .padding(horizontal = 8.dp, vertical = 3.dp),
            ) {
                Text(
                    text = stringResource(R.string.upgrade_best_offer),
                    color = Color.White,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
    }
}

@Composable
private fun FooterLink(text: String, onClick: () -> Unit) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelSmall.copy(
            textDecoration = TextDecoration.Underline,
        ),
        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.75f),
        modifier = Modifier.bounceClick(onClick = onClick),
    )
}

private data class StorageStats(val usedPercent: Int)
private data class MediaBadgeCounts(val photos: Int, val files: Int)

private fun readStorageStats(@Suppress("UNUSED_PARAMETER") context: Context): StorageStats {
    return runCatching {
        val path = Environment.getDataDirectory().path
        val stat = StatFs(path)
        val total = stat.totalBytes.coerceAtLeast(1L)
        val free = stat.availableBytes.coerceAtLeast(0L)
        val used = (total - free).coerceAtLeast(0L)
        val percent = ((used.toDouble() / total.toDouble()) * 100.0).roundToInt().coerceIn(1, 99)
        StorageStats(percent)
    }.getOrElse {
        StorageStats(68)
    }
}

private fun readMediaBadgeCounts(context: Context): MediaBadgeCounts {
    fun count(uri: android.net.Uri): Int {
        return runCatching {
            context.contentResolver.query(uri, arrayOf("_id"), null, null, null)
                ?.use { it.count }
                ?: 0
        }.getOrDefault(0)
    }

    val photos = count(MediaStore.Images.Media.EXTERNAL_CONTENT_URI)
    val videos = count(MediaStore.Video.Media.EXTERNAL_CONTENT_URI)
    return MediaBadgeCounts(
        photos = photos.coerceAtLeast(0),
        files = videos.coerceAtLeast(0),
    )
}

private fun formatTrialEndDate(trialDays: Int): String {
    val calendar = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, trialDays) }
    return SimpleDateFormat("dd MMM, yyyy", Locale.getDefault()).format(calendar.time)
}

private fun formatCurrencyAmount(currencyCode: String, amount: Double): String {
    if (amount <= 0.0) return "—"
    val code = currencyCode.ifEmpty { "PKR" }
    return "$code ${"%.2f".format(amount)}"
}
