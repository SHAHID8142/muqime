package com.muqime.app.feature.prayertimes

import androidx.annotation.DrawableRes
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.muqime.app.R
import com.muqime.app.core.designsystem.AppLanguage
import com.muqime.app.core.designsystem.LocalMuqimeStrings
import com.muqime.app.core.designsystem.LocalMuqimeTheme
import com.muqime.app.core.designsystem.MuqimeMotion
import com.muqime.app.core.designsystem.MuqimeSpacing
import com.muqime.app.core.designsystem.banglaStyle
import com.muqime.app.core.designsystem.banglaTabularStyle

data class PrayerRowDisplay(
    val key: PrayerKey,
    val nameBn: String,
    @DrawableRes val iconRes: Int,
    val formattedTime: String,
    val isNext: Boolean,
    val config: PrayerAlarmConfig,
)

/**
 * Seamless open-canvas daily prayer schedule:
 * sits directly on the background without boxed card chrome, giving only the upcoming prayer
 * a calm tonal highlight and placing the Sunrise prohibited-time strip cleanly inline.
 */
@Composable
fun PrayerRowList(
    rows: List<PrayerRowDisplay>,
    sunriseFormatted: String,
    onTogglePrayer: (PrayerKey, Boolean) -> Unit,
    onPressRow: (PrayerKey) -> Unit,
) {
    val theme = LocalMuqimeTheme.current
    val strings = LocalMuqimeStrings.current
    val palette = theme.palette
    val haptics = LocalHapticFeedback.current
    val motionEnabled = MuqimeMotion.rememberEnabled()

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize(
                animationSpec = MuqimeMotion.decelTween(200, motionEnabled),
            ),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        rows.forEach { row ->
            val badgeTag = if (row.config.timeMode == TimeMode.MANUAL) {
                strings.manualTag
            } else {
                formatLocalizedOffsetBadge(row.config.offsetMinutes, strings.lang)
            }
            val metaParts = buildList {
                if (row.config.reminderBeforeMinutes > 0 && row.config.enabled) {
                    val minsStr = if (strings.lang == AppLanguage.BN) {
                        "${toBanglaDigits(row.config.reminderBeforeMinutes)} ${strings.minBeforeShort}"
                    } else {
                        "${row.config.reminderBeforeMinutes}${strings.minBeforeShort}"
                    }
                    add(minsStr)
                }
                if (row.config.label.isNotBlank()) add(row.config.label.trim())
                if (!row.config.enabled) add(strings.silentTag)
            }

            val targetBg = if (row.isNext) {
                palette.primary.copy(alpha = if (theme.isDark) 0.11f else 0.15f)
            } else {
                Color.Transparent
            }
            val rowBg by animateColorAsState(
                targetValue = targetBg,
                animationSpec = MuqimeMotion.colorTween(240, motionEnabled),
                label = "row_bg_${row.key.name}",
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 60.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(rowBg)
                    .clickable(role = Role.Button) {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onPressRow(row.key)
                    }
                    .alpha(if (!row.config.enabled && !row.isNext) 0.56f else 1f)
                    .padding(
                        start = 12.dp,
                        end = 4.dp,
                        top = 10.dp,
                        bottom = 10.dp,
                    ),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Image(
                    painter = painterResource(id = row.iconRes),
                    contentDescription = null,
                    modifier = Modifier.size(34.dp),
                )

                Spacer(modifier = Modifier.width(12.dp))

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    @OptIn(ExperimentalLayoutApi::class)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                        itemVerticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = row.nameBn,
                            style = banglaStyle(
                                TextStyle(
                                    color = palette.onSurface,
                                    fontSize = theme.sp(16.5f),
                                    fontWeight = if (row.isNext) FontWeight.Bold else FontWeight.SemiBold,
                                )
                            ),
                        )
                        if (badgeTag != null) {
                            Text(
                                text = "· $badgeTag",
                                maxLines = 1,
                                softWrap = false,
                                style = banglaTabularStyle(
                                    TextStyle(
                                        color = palette.mutedText,
                                        fontSize = theme.chromeSp(14f),
                                    )
                                ),
                            )
                        }
                    }

                    if (metaParts.isNotEmpty()) {
                        Text(
                            text = metaParts.joinToString(" · "),
                            style = banglaTabularStyle(
                                TextStyle(
                                    color = palette.mutedText,
                                    fontSize = theme.sp(14f),
                                )
                            ),
                        )
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                Text(
                    text = row.formattedTime,
                    maxLines = 1,
                    softWrap = false,
                    style = banglaTabularStyle(
                        TextStyle(
                            color = if (row.isNext) {
                                if (theme.isDark) palette.primary else palette.brandPine
                            } else {
                                palette.onSurface
                            },
                            fontSize = theme.chromeSp(15.5f),
                            fontWeight = FontWeight.Bold,
                        )
                    ),
                )

                Spacer(modifier = Modifier.width(4.dp))

                AlarmBellButton(
                    enabled = row.config.enabled,
                    isAccented = row.isNext,
                    onClick = {
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        onTogglePrayer(row.key, !row.config.enabled)
                    },
                )
            }

            // Quiet, clean Sunrise prohibited-prayer strip between Fajr & Dhuhr
            if (row.key == PrayerKey.FAJR) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 2.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(palette.badgeWajib.copy(alpha = if (theme.isDark) 0.28f else 0.52f))
                        .padding(horizontal = MuqimeSpacing.md, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.sunrise_clay),
                        contentDescription = null,
                        modifier = Modifier.size(26.dp),
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "${strings.sunriseLabel} · $sunriseFormatted · ${strings.sunriseProhibited}",
                        style = banglaTabularStyle(
                            TextStyle(
                                color = palette.onBadgeWajib,
                                fontSize = theme.sp(14f),
                                fontWeight = FontWeight.Medium,
                            )
                        ),
                    )
                }
            }
        }
    }
}

@Composable
fun AlarmBellButton(
    enabled: Boolean,
    onClick: () -> Unit,
    isAccented: Boolean = false,
    onHeroSurface: Boolean = false,
) {
    val theme = LocalMuqimeTheme.current
    val strings = LocalMuqimeStrings.current
    val palette = theme.palette
    val motionEnabled = MuqimeMotion.rememberEnabled()
    val isBn = strings.lang == AppLanguage.BN

    val targetBg = when {
        enabled && onHeroSurface -> palette.primary
        enabled && isAccented -> palette.brandPine
        enabled -> palette.surfaceRecessed
        onHeroSurface -> Color.White.copy(alpha = 0.14f)
        else -> palette.surfaceRecessed.copy(alpha = 0.55f)
    }
    val targetFg = when {
        enabled && onHeroSurface -> palette.onPrimary
        enabled && isAccented -> palette.onBrandPine
        enabled -> palette.onSurface
        onHeroSurface -> Color.White.copy(alpha = 0.68f)
        else -> palette.mutedText
    }

    val bg by animateColorAsState(
        targetValue = targetBg,
        animationSpec = MuqimeMotion.colorTween(180, motionEnabled),
        label = "bell_bg",
    )
    val fg by animateColorAsState(
        targetValue = targetFg,
        animationSpec = MuqimeMotion.colorTween(180, motionEnabled),
        label = "bell_fg",
    )

    // Full 48dp x 48dp touch area wrapping a crisp 38dp visual circle
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(48.dp)
            .clip(CircleShape)
            .clickable(role = Role.Switch, onClick = onClick),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(38.dp)
                .clip(CircleShape)
                .background(bg),
        ) {
            Icon(
                imageVector = if (enabled) Icons.Rounded.NotificationsActive else Icons.Rounded.NotificationsOff,
                contentDescription = if (isBn) {
                    if (enabled) "অ্যালার্ম চালু আছে" else "অ্যালার্ম বন্ধ আছে"
                } else {
                    if (enabled) "Alarm enabled" else "Alarm muted"
                },
                tint = fg,
                modifier = Modifier.size(19.dp),
            )
        }
    }
}
