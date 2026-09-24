package com.phone.cleaner.junk.remover.storage.boost.ui.screens.battery.components

import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.ui.common.LtrLayout
import com.phone.cleaner.junk.remover.storage.boost.ui.common.tileCardSurface
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.states.BatteryUiState
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.AppTheme

private val HeroShape = RoundedCornerShape(28.dp)
private val ChipShape = RoundedCornerShape(13.dp)
private val BatteryArtWidth = 90.dp

@Composable
fun BatteryStatusHero(
    state: BatteryUiState,
    modifier: Modifier = Modifier,
) {
    val level = state.level.coerceIn(0, 100)
    val colorScheme = MaterialTheme.colorScheme
    val extendedColors = AppTheme.extendedColors

    Row(
        modifier = modifier
            .fillMaxWidth()
            .tileCardSurface(HeroShape)
            .padding(horizontal = 20.dp, vertical = 22.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Battery3D(
            level = level / 100f,
            liquidColors = batteryLiquidColors(level, state.isCharging),
            badge = if (state.isCharging) Battery3DBadge.Bolt else Battery3DBadge.None,
            modifier = Modifier
                .width(BatteryArtWidth)
                .aspectRatio(BATTERY_ART_ASPECT),
        )

        Spacer(modifier = Modifier.width(22.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(R.string.battery_level),
                style = MaterialTheme.typography.labelLarge.copy(
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = colorScheme.onSurfaceVariant,
                ),
            )

            LtrLayout {
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        text = "$level",
                        style = MaterialTheme.typography.displayMedium.copy(
                            fontSize = 52.sp,
                            lineHeight = 58.sp,
                            fontWeight = FontWeight.Black,
                            color = colorScheme.onBackground,
                        ),
                    )
                    Text(
                        text = "%",
                        modifier = Modifier.padding(start = 2.dp, bottom = 10.dp),
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontSize = 24.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = colorScheme.onSurfaceVariant,
                        ),
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            if (state.isCharging) {
                HeroChip(
                    text = state.chargeStatus,
                    background = extendedColors.softAccentGreen,
                    content = extendedColors.onSoftAccentGreen,
                    leadingBolt = true,
                )
            } else {
                HeroChip(
                    text = state.chargeStatus,
                    background = colorScheme.primaryContainer,
                    content = colorScheme.onPrimaryContainer,
                    dot = colorScheme.primary,
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            HeroChip(
                text = stringResource(R.string.battery_health_value, state.health),
                background = extendedColors.softAccentGreen,
                content = extendedColors.onSoftAccentGreen,
            )

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = stringResource(R.string.battery_power_source_value, state.powerStatus),
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Medium,
                    color = colorScheme.onSurfaceVariant,
                ),
                maxLines = 1,
                modifier = Modifier.basicMarquee()
            )
        }
    }
}

@Composable
internal fun HeroChip(
    text: String,
    background: Color,
    content: Color,
    modifier: Modifier = Modifier,
    dot: Color? = null,
    leadingBolt: Boolean = false,
) {
    Row(
        modifier = modifier
            .clip(ChipShape)
            .background(background)
            .padding(horizontal = 10.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (dot != null) {
            Spacer(
                modifier = Modifier
                    .size(7.dp)
                    .background(dot, CircleShape),
            )
            Spacer(modifier = Modifier.width(6.dp))
        }
        if (leadingBolt) {
            Icon(
                painter = painterResource(R.drawable.ic_battery_bolt_small),
                contentDescription = null,
                tint = content,
                modifier = Modifier.size(12.dp),
            )
            Spacer(modifier = Modifier.width(4.dp))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 11.sp,
                lineHeight = 13.sp,
                fontWeight = FontWeight.Bold,
                color = content,
            ),
            maxLines = 1,
            modifier = Modifier.basicMarquee()
        )
    }
}
