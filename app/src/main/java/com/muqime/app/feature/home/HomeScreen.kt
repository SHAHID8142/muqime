package com.muqime.app.feature.home

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.muqime.app.R
import com.muqime.app.core.designsystem.AppLanguage
import com.muqime.app.core.designsystem.LocalMuqimeStrings
import com.muqime.app.core.designsystem.LocalMuqimeTheme
import com.muqime.app.core.designsystem.MuqimeRadius
import com.muqime.app.core.designsystem.MuqimeSpacing
import com.muqime.app.core.designsystem.SculptedCard
import com.muqime.app.core.designsystem.banglaStyle
import com.muqime.app.core.designsystem.tactileClickable

data class HomeDashboardState(
    val loaded: Boolean,
    val hijriDate: String,
    val secondaryDates: String,
    val cityDisplay: String,
    val currentWaqtLine: String,
    val nextPrayerName: String,
    val nextPrayerTime: String,
    val countdownLabel: String,
    val waqtProgress: Float,
    @DrawableRes val nextPrayerIconRes: Int,
    val sunriseTime: String,
    val dhuhrTime: String,
    val maghribTime: String,
    val qiblaSummary: String,
    val calendarSummary: String,
    val completedLessons: Int,
    val totalLessons: Int,
    val nextLessonTitle: String?,
    val nextLessonId: String?,
)

@Composable
fun HomeScreen(
    state: HomeDashboardState,
    onPickCity: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenPrayers: () -> Unit,
    onOpenQibla: () -> Unit,
    onOpenCalendar: () -> Unit,
    onOpenLearn: () -> Unit,
    onOpenSurahLibrary: () -> Unit,
    onOpenDuaLibrary: () -> Unit,
    onOpenNextLesson: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val theme = LocalMuqimeTheme.current
    val strings = LocalMuqimeStrings.current
    val palette = theme.palette
    val haptics = LocalHapticFeedback.current
    val isBn = strings.lang == AppLanguage.BN

    if (!state.loaded) {
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(MuqimeSpacing.base),
            verticalArrangement = Arrangement.spacedBy(MuqimeSpacing.base),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(210.dp)
                    .clip(RoundedCornerShape(MuqimeRadius.card))
                    .background(palette.surfaceRecessed),
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(126.dp)
                        .clip(RoundedCornerShape(MuqimeRadius.card))
                        .background(palette.surfaceCard),
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(126.dp)
                        .clip(RoundedCornerShape(MuqimeRadius.card))
                        .background(palette.surfaceCard),
                )
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(170.dp)
                    .clip(RoundedCornerShape(MuqimeRadius.card))
                    .background(palette.surfaceCard),
            )
        }
        return
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            horizontal = MuqimeSpacing.base,
            vertical = MuqimeSpacing.base,
        ),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        // 1. Calm Sanctuary Top Bar: Hijri Date + City Pill + 1-Tap Settings
        item(key = "home_header") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = state.hijriDate,
                        style = banglaStyle(
                            TextStyle(
                                color = palette.onSurface,
                                fontSize = theme.sp(21f),
                                fontWeight = FontWeight.Bold,
                            ),
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = state.secondaryDates,
                        style = banglaStyle(
                            TextStyle(color = palette.mutedText, fontSize = theme.sp(13.5f)),
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                Spacer(Modifier.width(8.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Surface(
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onPickCity()
                        },
                        shape = RoundedCornerShape(MuqimeRadius.pill),
                        color = palette.surfaceCard,
                        border = BorderStroke(1.dp, palette.hairline),
                        shadowElevation = 0.dp,
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.LocationOn,
                                contentDescription = null,
                                tint = palette.brandPine,
                                modifier = Modifier.size(15.dp),
                            )
                            Spacer(Modifier.width(3.dp))
                            Text(
                                text = state.cityDisplay,
                                style = banglaStyle(
                                    TextStyle(
                                        color = palette.onSurface,
                                        fontSize = theme.sp(13.5f),
                                        fontWeight = FontWeight.SemiBold,
                                    ),
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Icon(
                                imageVector = Icons.Rounded.KeyboardArrowDown,
                                contentDescription = if (isBn) "জেলা বদলান" else "Change district",
                                tint = palette.mutedText,
                                modifier = Modifier.size(16.dp),
                            )
                        }
                    }

                    Surface(
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onOpenSettings()
                        },
                        shape = CircleShape,
                        color = palette.surfaceCard,
                        border = BorderStroke(1.dp, palette.hairline),
                        shadowElevation = 0.dp,
                        modifier = Modifier.size(38.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Settings,
                                contentDescription = strings.tabSettings,
                                tint = palette.onSurface,
                                modifier = Modifier.size(19.dp),
                            )
                        }
                    }
                }
            }
        }

        // 2. Live Next-Prayer Hero Card (Deep Pine Sanctuary — 1 tap opens dedicated Prayers screen)
        item(key = "home_prayer_hero") {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(MuqimeRadius.card))
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(palette.heroTop, palette.heroBottom),
                        ),
                    )
                    .border(
                        BorderStroke(1.dp, Color.White.copy(alpha = 0.14f)),
                        shape = RoundedCornerShape(MuqimeRadius.card),
                    )
                    .tactileClickable {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onOpenPrayers()
                    },
            ) {
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(
                            Brush.radialGradient(
                                colors = listOf(
                                    palette.primary.copy(alpha = 0.22f),
                                    Color.Transparent,
                                ),
                                center = Offset(880f, 60f),
                                radius = 560f,
                            ),
                        ),
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            Text(
                                text = state.currentWaqtLine,
                                style = banglaStyle(
                                    TextStyle(
                                        color = Color.White.copy(alpha = 0.76f),
                                        fontSize = theme.sp(13f),
                                        fontWeight = FontWeight.Medium,
                                    ),
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = strings.nextPrayerLabel,
                                style = banglaStyle(
                                    TextStyle(
                                        color = palette.primary,
                                        fontSize = theme.sp(13f),
                                        fontWeight = FontWeight.Bold,
                                    ),
                                ),
                            )
                        }

                        Image(
                            painter = painterResource(id = state.nextPrayerIconRes),
                            contentDescription = null,
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.size(48.dp),
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom,
                    ) {
                        Text(
                            text = state.nextPrayerName,
                            style = banglaStyle(
                                TextStyle(
                                    color = Color.White,
                                    fontSize = theme.sp(30f),
                                    fontWeight = FontWeight.Bold,
                                ),
                            ),
                        )
                        Text(
                            text = state.nextPrayerTime,
                            style = banglaStyle(
                                TextStyle(
                                    color = palette.primary,
                                    fontSize = theme.sp(22f),
                                    fontWeight = FontWeight.Bold,
                                ),
                            ),
                        )
                    }

                    Text(
                        text = state.countdownLabel,
                        style = banglaStyle(
                            TextStyle(
                                color = Color.White.copy(alpha = 0.88f),
                                fontSize = theme.sp(14f),
                                fontWeight = FontWeight.Medium,
                            ),
                        ),
                    )

                    LinearProgressIndicator(
                        progress = { state.waqtProgress.coerceIn(0.03f, 1f) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(CircleShape),
                        color = palette.primary,
                        trackColor = Color.White.copy(alpha = 0.16f),
                        drawStopIndicator = {},
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "${strings.sunriseLabel} ${state.sunriseTime}  ·  ${strings.maghribLabel} ${state.maghribTime}",
                            style = banglaStyle(
                                TextStyle(
                                    color = Color.White.copy(alpha = 0.72f),
                                    fontSize = theme.sp(12.5f),
                                ),
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f),
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            Text(
                                text = if (isBn) "সব ওয়াক্ত" else "All times",
                                style = banglaStyle(
                                    TextStyle(
                                        color = palette.primary,
                                        fontSize = theme.sp(13f),
                                        fontWeight = FontWeight.SemiBold,
                                    ),
                                ),
                            )
                            Icon(
                                imageVector = Icons.Rounded.ChevronRight,
                                contentDescription = null,
                                tint = palette.primary,
                                modifier = Modifier.size(16.dp),
                            )
                        }
                    }
                }
            }
        }

        // 3. Quick Tools Bento Row: Qibla Compass + Multi-Calendar
        item(key = "home_quick_tools") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                QuickToolCard(
                    iconRes = R.drawable.kaaba_qibla_clay,
                    title = strings.tabQibla,
                    subtitle = state.qiblaSummary,
                    onClick = {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onOpenQibla()
                    },
                    modifier = Modifier.weight(1f),
                )
                QuickToolCard(
                    iconRes = R.drawable.calendar_hijri_clay,
                    title = strings.tabCalendar,
                    subtitle = state.calendarSummary,
                    onClick = {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onOpenCalendar()
                    },
                    modifier = Modifier.weight(1f),
                )
            }
        }

        // 4. Continue Learning & Quick Surah/Dua Sanctuary Card
        item(key = "home_learn_card") {
            val allDone = state.totalLessons > 0 && state.completedLessons >= state.totalLessons
            val progress = if (state.totalLessons == 0) 0f else {
                state.completedLessons.toFloat() / state.totalLessons.toFloat()
            }

            SculptedCard(cornerRadius = MuqimeRadius.card, contentPadding = 16.dp) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onOpenLearn()
                            },
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Image(
                            painter = painterResource(
                                id = if (allDone) {
                                    R.drawable.lesson_complete_trophy_clay
                                } else {
                                    R.drawable.surah_library_mushaf_clay
                                },
                            ),
                            contentDescription = null,
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.size(46.dp),
                        )
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            Text(
                                text = strings.learnTitle,
                                style = banglaStyle(
                                    TextStyle(
                                        color = palette.onSurface,
                                        fontSize = theme.sp(16.5f),
                                        fontWeight = FontWeight.Bold,
                                    ),
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = if (isBn) {
                                    "${toBn(state.completedLessons)} / ${toBn(state.totalLessons)} পাঠ সম্পন্ন"
                                } else {
                                    "${state.completedLessons} of ${state.totalLessons} lessons done"
                                },
                                style = banglaStyle(
                                    TextStyle(
                                        color = palette.mutedText,
                                        fontSize = theme.sp(13f),
                                    ),
                                ),
                            )
                        }
                        Icon(
                            imageVector = Icons.Rounded.ChevronRight,
                            contentDescription = null,
                            tint = palette.mutedText,
                        )
                    }

                    LinearProgressIndicator(
                        progress = { progress.coerceIn(0f, 1f) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(CircleShape),
                        color = palette.brandPine,
                        trackColor = palette.surfaceRecessed,
                        drawStopIndicator = {},
                    )

                    if (!state.nextLessonTitle.isNullOrBlank() && !state.nextLessonId.isNullOrBlank()) {
                        Surface(
                            onClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onOpenNextLesson(state.nextLessonId)
                            },
                            shape = RoundedCornerShape(14.dp),
                            color = palette.surfaceRecessed,
                            border = BorderStroke(1.dp, palette.hairline),
                            shadowElevation = 0.dp,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 11.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(
                                    text = if (isBn) {
                                        "চালিয়ে যান: ${state.nextLessonTitle}"
                                    } else {
                                        "Continue: ${state.nextLessonTitle}"
                                    },
                                    style = banglaStyle(
                                        TextStyle(
                                            color = palette.onSurface,
                                            fontSize = theme.sp(14f),
                                            fontWeight = FontWeight.SemiBold,
                                        ),
                                    ),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f),
                                )
                                Icon(
                                    imageVector = Icons.Rounded.ChevronRight,
                                    contentDescription = null,
                                    tint = palette.brandPine,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                    }

                    // 2 Direct Study Shortcuts: Surah Library + Duas & Adhkar
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        StudyShortcutChip(
                            iconRes = R.drawable.offline_audio_ready_clay,
                            label = if (isBn) "সূরা ও অডিও" else "Surahs & Audio",
                            onClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onOpenSurahLibrary()
                            },
                            modifier = Modifier.weight(1f),
                        )
                        StudyShortcutChip(
                            iconRes = R.drawable.learn_3_5_post_salah_clay,
                            label = if (isBn) "জরুরি দোয়া" else "Essential Duas",
                            onClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onOpenDuaLibrary()
                            },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
        }

        // 5. Quiet Sanctuary Footer
        item(key = "home_footer") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Image(
                    painter = painterResource(id = R.drawable.home_sanctuary_lantern_clay),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(22.dp),
                )
                Spacer(Modifier.width(7.dp))
                Text(
                    text = if (isBn) {
                        "মুক্বীম · ১০০% অফলাইন ও বিজ্ঞাপনমুক্ত"
                    } else {
                        "MUQIME · 100% Offline & Ad-Free"
                    },
                    style = banglaStyle(
                        TextStyle(
                            color = palette.mutedText,
                            fontSize = theme.sp(12.5f),
                        ),
                    ),
                )
            }
        }
    }
}

@Composable
private fun QuickToolCard(
    @DrawableRes iconRes: Int,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val theme = LocalMuqimeTheme.current
    val palette = theme.palette

    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(MuqimeRadius.card),
        color = palette.surfaceCard,
        border = BorderStroke(1.dp, palette.hairline),
        shadowElevation = 0.dp,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top,
            ) {
                Image(
                    painter = painterResource(id = iconRes),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(44.dp),
                )
                Icon(
                    imageVector = Icons.Rounded.ChevronRight,
                    contentDescription = null,
                    tint = palette.mutedText,
                    modifier = Modifier.size(18.dp),
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = title,
                    style = banglaStyle(
                        TextStyle(
                            color = palette.onSurface,
                            fontSize = theme.sp(16f),
                            fontWeight = FontWeight.Bold,
                        ),
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = subtitle,
                    style = banglaStyle(
                        TextStyle(
                            color = palette.mutedText,
                            fontSize = theme.sp(12.5f),
                        ),
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun StudyShortcutChip(
    @DrawableRes iconRes: Int,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val theme = LocalMuqimeTheme.current
    val palette = theme.palette

    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = palette.surface,
        border = BorderStroke(1.dp, palette.hairline),
        shadowElevation = 0.dp,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Image(
                painter = painterResource(id = iconRes),
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier.size(24.dp),
            )
            Text(
                text = label,
                style = banglaStyle(
                    TextStyle(
                        color = palette.onSurface,
                        fontSize = theme.sp(13f),
                        fontWeight = FontWeight.SemiBold,
                    ),
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

private val bnDigits = charArrayOf('০', '১', '২', '৩', '৪', '৫', '৬', '৭', '৮', '৯')

private fun toBn(n: Int): String = n.toString().map { ch ->
    if (ch in '0'..'9') bnDigits[ch - '0'] else ch
}.joinToString("")
