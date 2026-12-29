package com.muqime.app.feature.prayertimes

import androidx.annotation.DrawableRes
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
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
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.muqime.app.R
import com.muqime.app.core.designsystem.AppLanguage
import com.muqime.app.core.designsystem.LocalMuqimeStrings
import com.muqime.app.core.designsystem.LocalMuqimeTheme
import com.muqime.app.core.designsystem.MuqimeMotion
import com.muqime.app.core.designsystem.MuqimeRadius
import com.muqime.app.core.designsystem.MuqimeSpacing
import com.muqime.app.core.designsystem.banglaStyle

data class PrayerRowDisplay(
    val key: PrayerKey,
    val nameBn: String,
    @DrawableRes val iconRes: Int,
    val formattedTime: String,
    val isNext: Boolean,
    val config: PrayerAlarmConfig,
)

/**
 * Calm, clutter-free unified Prayer Card with smooth color transitions
 * and a single 60-30-10 accent highlight on the next upcoming prayer.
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

    Surface(
        shape = RoundedCornerShape(MuqimeRadius.card),
        color = palette.surfaceCard,
        border = BorderStroke(1.dp, if (theme.isDark) palette.topHighlight else palette.hairline),
        shadowElevation = 0.dp,
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize(
                animationSpec = tween(
                    durationMillis = 200,
                    easing = MuqimeMotion.EmphasizedDecelerate,
                ),
            ),
    ) {
        Column {
            rows.forEachIndexed { idx, row ->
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
                    palette.primary.copy(alpha = if (theme.isDark) 0.08f else 0.12f)
                } else {
                    Color.Transparent
                }
                val rowBg by animateColorAsState(
                    targetValue = targetBg,
                    animationSpec = tween(durationMillis = 320),
                    label = "row_bg_${row.key.name}",
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(rowBg)
                        .clickable {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onPressRow(row.key)
                        }
                        .alpha(if (!row.config.enabled && !row.isNext) 0.56f else 1f)
                        .padding(horizontal = MuqimeSpacing.base, vertical = 14.dp),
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
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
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
                                    style = banglaStyle(
                                        TextStyle(
                                            color = palette.mutedText,
                                            fontSize = theme.sp(14f),
                                        )
                                    ),
                                )
                            }
                        }

                        if (metaParts.isNotEmpty()) {
                            Text(
                                text = metaParts.joinToString(" · "),
                                style = banglaStyle(
                                    TextStyle(
                                        color = palette.mutedText,
                                        fontSize = theme.sp(14f),
                                    )
                                ),
                            )
                        }
                    }

                    Text(
                        text = row.formattedTime,
                        style = banglaStyle(
                            TextStyle(
                                color = if (row.isNext) {
                                    if (theme.isDark) palette.primary else palette.brandPine
                                } else {
                                    palette.onSurface
                                },
                                fontSize = theme.sp(15.5f),
                                fontWeight = FontWeight.Bold,
                            )
                        ),
                    )

                    Spacer(modifier = Modifier.width(12.dp))

                    AlarmBellButton(
                        enabled = row.config.enabled,
                        isAccented = row.isNext,
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            onTogglePrayer(row.key, !row.config.enabled)
                        },
                    )
                }

                // Quiet, clean Sunrise prohibited-prayer row after Fajr
                if (row.key == PrayerKey.FAJR) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(palette.badgeWajib.copy(alpha = if (theme.isDark) 0.28f else 0.45f))
                            .padding(horizontal = MuqimeSpacing.base, vertical = 10.dp),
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
                            style = banglaStyle(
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

    val targetBg = when {
        enabled && onHeroSurface -> palette.primary
        enabled && isAccented -> palette.brandPine
        enabled -> palette.surfaceRecessed
        onHeroSurface -> Color.White.copy(alpha = 0.12f)
        else -> palette.surfaceRecessed.copy(alpha = 0.55f)
    }
    val targetFg = when {
        enabled && onHeroSurface -> palette.onPrimary
        enabled && isAccented -> palette.onBrandPine
        enabled -> palette.onSurface
        onHeroSurface -> Color.White.copy(alpha = 0.65f)
        else -> palette.mutedText
    }

    val bg by animateColorAsState(targetBg, animationSpec = tween(220), label = "bell_bg")
    val fg by animateColorAsState(targetFg, animationSpec = tween(220), label = "bell_fg")

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(38.dp)
            .clip(CircleShape)
            .background(bg)
            .clickable(onClick = onClick),
    ) {
        Icon(
            imageVector = if (enabled) Icons.Rounded.NotificationsActive else Icons.Rounded.NotificationsOff,
            contentDescription = if (enabled) "অ্যালার্ম চালু আছে" else "অ্যালার্ম বন্ধ আছে",
            tint = fg,
            modifier = Modifier.size(19.dp),
        )
    }
}
