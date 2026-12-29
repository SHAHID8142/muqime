package com.muqime.app.feature.prayertimes

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.muqime.app.core.designsystem.LocalMuqimeStrings
import com.muqime.app.core.designsystem.LocalMuqimeTheme
import com.muqime.app.core.designsystem.MuqimeMotion
import com.muqime.app.core.designsystem.MuqimeRadius
import com.muqime.app.core.designsystem.MuqimeSpacing
import com.muqime.app.core.designsystem.banglaStyle
import com.muqime.app.core.designsystem.banglaTabularStyle
import java.time.Instant
import java.time.ZoneId

private data class LuminousMood(
    val baseTop: Color,
    val baseBottom: Color,
    val bloomCore: Color,
    val bloomMid: Color,
    val accentText: Color,
)

private fun luminousMoodFor(currentKey: PrayerKey): LuminousMood = when (currentKey) {
    PrayerKey.FAJR -> LuminousMood(
        baseTop = Color(0xFF0B0E14),
        baseBottom = Color(0xFF0E131D),
        bloomCore = Color(0xFF60A5FA),
        bloomMid = Color(0xFF3B82F6),
        accentText = Color(0xFF93C5FD),
    )
    PrayerKey.DHUHR, PrayerKey.JUMMAH -> LuminousMood(
        baseTop = Color(0xFF0B0F0D),
        baseBottom = Color(0xFF0E1712),
        bloomCore = Color(0xFFA8EA3B),
        bloomMid = Color(0xFF22C55E),
        accentText = Color(0xFFC4F56B),
    )
    PrayerKey.ASR -> LuminousMood(
        baseTop = Color(0xFF0D0C0A),
        baseBottom = Color(0xFF17120C),
        bloomCore = Color(0xFFFF9F43),
        bloomMid = Color(0xFFEA580C),
        accentText = Color(0xFFFFC078),
    )
    PrayerKey.MAGHRIB -> LuminousMood(
        baseTop = Color(0xFF0F0B0D),
        baseBottom = Color(0xFF1D1014),
        bloomCore = Color(0xFFFB7185),
        bloomMid = Color(0xFFE11D48),
        accentText = Color(0xFFFDA4AF),
    )
    PrayerKey.ISHA -> LuminousMood(
        baseTop = Color(0xFF090C12),
        baseBottom = Color(0xFF0E1422),
        bloomCore = Color(0xFF38BDF8),
        bloomMid = Color(0xFF4F46E5),
        accentText = Color(0xFF7DD3FC),
    )
}

/**
 * Luminous Edge Glow Hero Card:
 * Deep obsidian glass surface with a realistic time-of-day horizon light bloom
 * rising softly from the bottom edge, paired with ultra-clean typography.
 */
@Composable
fun PrayerHeroCard(
    snapshot: NextPrayerSnapshot,
    schedule: DailyPrayerSchedule,
    now: Instant,
    onPressNextPrayer: (PrayerKey) -> Unit,
    actionLabel: String? = null,
) {
    val theme = LocalMuqimeTheme.current
    val strings = LocalMuqimeStrings.current
    val haptics = LocalHapticFeedback.current
    val motionEnabled = MuqimeMotion.rememberEnabled()
    val zoneId = ZoneId.systemDefault()

    val mood = luminousMoodFor(snapshot.currentKey)
    val nextTitle = strings.prayerName(snapshot.nextKey)
    val nextTimeStr = formatLocalizedTime(snapshot.nextStartsAt, strings.lang, zoneId)
    val currentTitle = strings.prayerName(snapshot.currentKey)
    val currentEndStr = formatLocalizedClockOnly(snapshot.currentEndsAt, strings.lang, zoneId)
    val countdownStr = formatLocalizedCountdown(snapshot.nextStartsAt, now, strings.lang)

    val animatedProgress = animateFloatAsState(
        targetValue = snapshot.progress.coerceIn(0.03f, 1f),
        animationSpec = MuqimeMotion.decelTween(280, motionEnabled),
        label = "hero_progress",
    )

    Surface(
        onClick = {
            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            onPressNextPrayer(snapshot.nextKey)
        },
        shape = RoundedCornerShape(MuqimeRadius.card),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.09f)),
        shadowElevation = 0.dp,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Box(
            modifier = Modifier
                .background(Brush.verticalGradient(listOf(mood.baseTop, mood.baseBottom))),
        ) {
            // Soft atmospheric horizon light bloom rising from the bottom edge
            Canvas(modifier = Modifier.matchParentSize()) {
                val w = size.width
                val h = size.height

                // Wide bottom horizon wash
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color.Transparent,
                            mood.bloomMid.copy(alpha = 0.14f),
                            mood.bloomCore.copy(alpha = 0.42f),
                        ),
                        startY = h * 0.28f,
                        endY = h,
                    ),
                )

                // Focused warm radial bloom at bottom-center
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            mood.bloomCore.copy(alpha = 0.55f),
                            mood.bloomMid.copy(alpha = 0.22f),
                            Color.Transparent,
                        ),
                        center = Offset(w * 0.5f, h * 1.06f),
                        radius = w * 0.72f,
                    ),
                    radius = w * 0.72f,
                    center = Offset(w * 0.5f, h * 1.06f),
                )

                // Crisp luminous rim line at the very bottom edge
                drawLine(
                    brush = Brush.horizontalGradient(
                        colors = listOf(
                            Color.Transparent,
                            mood.bloomCore.copy(alpha = 0.85f),
                            Color.White.copy(alpha = 0.85f),
                            mood.bloomCore.copy(alpha = 0.85f),
                            Color.Transparent,
                        )
                    ),
                    start = Offset(w * 0.08f, h - 1.5f),
                    end = Offset(w * 0.92f, h - 1.5f),
                    strokeWidth = 3f,
                )
            }

            Column(
                modifier = Modifier.padding(horizontal = MuqimeSpacing.lg, vertical = MuqimeSpacing.lg),
                verticalArrangement = Arrangement.spacedBy(MuqimeSpacing.md),
            ) {
                // 1. Quiet single micro-header
                Text(
                    text = "${strings.nowPrefix} $currentTitle · ${strings.endsPrefix} $currentEndStr",
                    style = banglaTabularStyle(
                        TextStyle(
                            color = Color.White.copy(alpha = 0.64f),
                            fontSize = theme.sp(14f),
                            fontWeight = FontWeight.Medium,
                        )
                    ),
                )

                // 2. Monumental Next Prayer + Time
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = strings.nextPrayerLabel,
                        style = banglaStyle(
                            TextStyle(
                                color = mood.accentText,
                                fontSize = theme.sp(14f),
                                fontWeight = FontWeight.SemiBold,
                            )
                        ),
                    )
                    @OptIn(ExperimentalLayoutApi::class)
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                        itemVerticalAlignment = Alignment.Bottom,
                    ) {
                        Text(
                            text = nextTitle,
                            style = banglaStyle(
                                TextStyle(
                                    color = Color.White,
                                    fontSize = theme.sp(36f),
                                    fontWeight = FontWeight.Bold,
                                )
                            ),
                            modifier = Modifier.padding(end = 10.dp),
                        )
                        Text(
                            text = nextTimeStr,
                            maxLines = 1,
                            softWrap = false,
                            style = banglaTabularStyle(
                                TextStyle(
                                    color = mood.accentText,
                                    fontSize = theme.sp(24f),
                                    fontWeight = FontWeight.Bold,
                                )
                            ),
                            modifier = Modifier.padding(bottom = 4.dp),
                        )
                    }
                    Text(
                        text = countdownStr,
                        style = banglaTabularStyle(
                            TextStyle(
                                color = Color.White.copy(alpha = 0.82f),
                                fontSize = theme.sp(15f),
                                fontWeight = FontWeight.Medium,
                            )
                        ),
                    )
                }

                // 3. Smooth spring-animated progress hairline
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                        .clip(RoundedCornerShape(MuqimeRadius.pill))
                        .background(Color.White.copy(alpha = 0.14f)),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(animatedProgress.value)
                            .height(4.dp)
                            .clip(RoundedCornerShape(MuqimeRadius.pill))
                            .background(
                                Brush.horizontalGradient(
                                    listOf(mood.bloomMid, mood.accentText)
                                )
                            ),
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                // 4. Clean horizon anchors resting in the luminous glow
                val sunriseShort = formatLocalizedClockOnly(schedule.sunrise, strings.lang, zoneId)
                val dhuhrShort = formatLocalizedClockOnly(schedule.dhuhr, strings.lang, zoneId)
                val maghribShort = formatLocalizedClockOnly(schedule.maghrib, strings.lang, zoneId)
                if (actionLabel != null) {
                    @OptIn(ExperimentalLayoutApi::class)
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        itemVerticalAlignment = Alignment.CenterVertically,
                    ) {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                            modifier = Modifier.padding(end = 8.dp),
                        ) {
                            Text(
                                text = "${strings.sunriseLabel}\u00A0$sunriseShort",
                                maxLines = 1,
                                softWrap = false,
                                style = banglaTabularStyle(
                                    TextStyle(
                                        color = Color.White.copy(alpha = 0.78f),
                                        fontSize = theme.chromeSp(14f),
                                        fontWeight = FontWeight.Medium,
                                    ),
                                ),
                            )
                            Text(
                                text = "${strings.maghribLabel}\u00A0$maghribShort",
                                maxLines = 1,
                                softWrap = false,
                                style = banglaTabularStyle(
                                    TextStyle(
                                        color = Color.White.copy(alpha = 0.78f),
                                        fontSize = theme.chromeSp(14f),
                                        fontWeight = FontWeight.Medium,
                                    ),
                                ),
                            )
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            Text(
                                text = actionLabel,
                                maxLines = 1,
                                softWrap = false,
                                style = banglaStyle(
                                    TextStyle(
                                        color = mood.accentText,
                                        fontSize = theme.chromeSp(14f),
                                        fontWeight = FontWeight.Bold,
                                    ),
                                ),
                            )
                            Icon(
                                imageVector = Icons.Rounded.ChevronRight,
                                contentDescription = null,
                                tint = mood.accentText,
                                modifier = Modifier.size(16.dp),
                            )
                        }
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            horizontalAlignment = Alignment.Start,
                            verticalArrangement = Arrangement.spacedBy(1.dp),
                        ) {
                            Text(
                                text = strings.sunriseLabel,
                                maxLines = 1,
                                softWrap = false,
                                style = banglaStyle(
                                    TextStyle(
                                        color = Color.White.copy(alpha = 0.62f),
                                        fontSize = theme.chromeSp(14f),
                                        fontWeight = FontWeight.Normal,
                                    ),
                                ),
                            )
                            Text(
                                text = sunriseShort,
                                maxLines = 1,
                                softWrap = false,
                                style = banglaTabularStyle(
                                    TextStyle(
                                        color = Color.White.copy(alpha = 0.90f),
                                        fontSize = theme.chromeSp(14.5f),
                                        fontWeight = FontWeight.SemiBold,
                                    ),
                                ),
                            )
                        }
                        Column(
                            modifier = Modifier.weight(1f),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(1.dp),
                        ) {
                            Text(
                                text = strings.dhuhrLabel,
                                maxLines = 1,
                                softWrap = false,
                                style = banglaStyle(
                                    TextStyle(
                                        color = Color.White.copy(alpha = 0.62f),
                                        fontSize = theme.chromeSp(14f),
                                        fontWeight = FontWeight.Normal,
                                    ),
                                ),
                            )
                            Text(
                                text = dhuhrShort,
                                maxLines = 1,
                                softWrap = false,
                                style = banglaTabularStyle(
                                    TextStyle(
                                        color = Color.White.copy(alpha = 0.90f),
                                        fontSize = theme.chromeSp(14.5f),
                                        fontWeight = FontWeight.SemiBold,
                                    ),
                                ),
                            )
                        }
                        Column(
                            modifier = Modifier.weight(1f),
                            horizontalAlignment = Alignment.End,
                            verticalArrangement = Arrangement.spacedBy(1.dp),
                        ) {
                            Text(
                                text = strings.maghribLabel,
                                maxLines = 1,
                                softWrap = false,
                                style = banglaStyle(
                                    TextStyle(
                                        color = Color.White.copy(alpha = 0.62f),
                                        fontSize = theme.chromeSp(14f),
                                        fontWeight = FontWeight.Normal,
                                    ),
                                ),
                            )
                            Text(
                                text = maghribShort,
                                maxLines = 1,
                                softWrap = false,
                                style = banglaTabularStyle(
                                    TextStyle(
                                        color = Color.White.copy(alpha = 0.90f),
                                        fontSize = theme.chromeSp(14.5f),
                                        fontWeight = FontWeight.SemiBold,
                                    ),
                                ),
                            )
                        }
                    }
                }
            }
        }
    }
}
