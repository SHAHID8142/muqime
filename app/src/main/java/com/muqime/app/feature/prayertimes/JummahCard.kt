package com.muqime.app.feature.prayertimes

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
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
import com.muqime.app.core.designsystem.MuqimeRadius
import com.muqime.app.core.designsystem.MuqimeSpacing
import com.muqime.app.core.designsystem.banglaStyle
import com.muqime.app.core.designsystem.banglaTabularStyle
import java.time.DayOfWeek
import java.time.Instant
import java.time.ZoneId

@Composable
fun JummahCard(
    formattedTime: String,
    config: PrayerAlarmConfig,
    now: Instant,
    onToggle: (Boolean) -> Unit,
    onPress: () -> Unit,
) {
    val theme = LocalMuqimeTheme.current
    val strings = LocalMuqimeStrings.current
    val palette = theme.palette
    val haptics = LocalHapticFeedback.current
    val isTodayJummah = now.atZone(ZoneId.systemDefault()).dayOfWeek == DayOfWeek.FRIDAY

    val subParts = buildList {
        if (config.reminderBeforeMinutes > 0 && config.enabled) {
            val mins = if (strings.lang == AppLanguage.BN) {
                toBanglaDigits(config.reminderBeforeMinutes)
            } else {
                config.reminderBeforeMinutes.toString()
            }
            add("$mins ${strings.alertBeforeSuffix}")
        }
        if (config.label.isNotBlank()) add(config.label.trim())
        if (!config.enabled) add(strings.silentTag)
    }

    Surface(
        onClick = {
            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            onPress()
        },
        shape = RoundedCornerShape(MuqimeRadius.card),
        shadowElevation = 0.dp,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Box(
            modifier = Modifier
                .background(Brush.linearGradient(listOf(palette.heroTop, palette.heroBottom)))
                .padding(MuqimeSpacing.base),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Image(
                    painter = painterResource(id = R.drawable.jummah_minbar_clay),
                    contentDescription = null,
                    modifier = Modifier.size(48.dp),
                )
                Spacer(modifier = Modifier.width(MuqimeSpacing.md))
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = strings.jummahTitle,
                            style = banglaStyle(
                                TextStyle(
                                    color = Color.White,
                                    fontSize = theme.sp(18f),
                                    fontWeight = FontWeight.Bold,
                                )
                            ),
                        )
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(MuqimeRadius.pill))
                                .background(Color.White.copy(alpha = if (isTodayJummah) 0.22f else 0.13f))
                                .padding(horizontal = 10.dp, vertical = 2.dp),
                        ) {
                            Text(
                                text = if (isTodayJummah) strings.todayJummah else strings.fridayLabel,
                                style = banglaStyle(
                                    TextStyle(
                                        color = Color.White,
                                        fontSize = theme.sp(14f),
                                        fontWeight = FontWeight.SemiBold,
                                    )
                                ),
                            )
                        }
                    }
                    Text(
                        text = formattedTime,
                        style = banglaTabularStyle(
                            TextStyle(
                                color = palette.primary,
                                fontSize = theme.sp(20f),
                                fontWeight = FontWeight.Bold,
                            )
                        ),
                    )
                    if (subParts.isNotEmpty()) {
                        Text(
                            text = subParts.joinToString(" · "),
                            style = banglaTabularStyle(
                                TextStyle(color = Color(0xFFC5DDD0), fontSize = theme.sp(14f))
                            ),
                        )
                    }
                }
                AlarmBellButton(
                    enabled = config.enabled,
                    onHeroSurface = true,
                    onClick = {
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        onToggle(!config.enabled)
                    },
                )
            }
        }
    }
}
