package com.muqime.app.feature.home

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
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
import com.muqime.app.core.designsystem.banglaStyle
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

data class HomeDashboardState(
    val loaded: Boolean,
    val hijriDate: String,
    val secondaryDates: String,
    val cityDisplay: String,
    val qiblaBearingFloat: Float,
    val qiblaDegLabel: String,
    val qiblaCardinal: String,
    val calHijriDay: String,
    val calHijriMonth: String,
    val calBanglaShort: String,
    val calGregShort: String,
    val completedLessons: Int,
    val totalLessons: Int,
    val nextLessonTitle: String?,
    val nextLessonSubtitle: String?,
    val nextLessonId: String?,
    @DrawableRes val nextLessonIconRes: Int,
)

@Composable
fun HomeScreen(
    state: HomeDashboardState,
    listState: LazyListState = rememberLazyListState(),
    heroContent: @Composable () -> Unit,
    onPickCity: () -> Unit,
    onOpenSettings: () -> Unit,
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
                    .height(215.dp)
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
                        .height(132.dp)
                        .clip(RoundedCornerShape(MuqimeRadius.card))
                        .background(palette.surfaceCard),
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(132.dp)
                        .clip(RoundedCornerShape(MuqimeRadius.card))
                        .background(palette.surfaceCard),
                )
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(110.dp)
                    .clip(RoundedCornerShape(MuqimeRadius.card))
                    .background(palette.surfaceCard),
            )
        }
        return
    }

    LazyColumn(
        state = listState,
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            horizontal = MuqimeSpacing.base,
            vertical = MuqimeSpacing.base,
        ),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // 1. Calm Sanctuary Editorial Header (Seamless on background, zero enclosing box)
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

        // 2. Signature Luminous Edge Glow Hero Card (exact shared mood engine across Home & Prayers)
        item(key = "home_prayer_hero") {
            heroContent()
        }

        // 3. Bespoke Dual Utility Instruments: Mini Qibla Bearing Dial + Live Tri-Date Tear Sheet
        item(key = "home_instruments") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                QiblaMiniInstrumentCard(
                    bearingDeg = state.qiblaBearingFloat,
                    degLabel = state.qiblaDegLabel,
                    cardinal = state.qiblaCardinal,
                    cityDisplay = state.cityDisplay,
                    title = strings.tabQibla,
                    isBn = isBn,
                    onClick = {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onOpenQibla()
                    },
                    modifier = Modifier.weight(1f),
                )

                TriDateEditorialCard(
                    hijriDay = state.calHijriDay,
                    hijriMonth = state.calHijriMonth,
                    banglaShort = state.calBanglaShort,
                    gregShort = state.calGregShort,
                    title = strings.tabCalendar,
                    onClick = {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onOpenCalendar()
                    },
                    modifier = Modifier.weight(1f),
                )
            }
        }

        // 4. Seamless "Continue Learning & Quick Study" Section (Zero Box-in-Box Nesting!)
        item(key = "home_learn_section_header") {
            val allDone = state.totalLessons > 0 && state.completedLessons >= state.totalLessons
            val progress = if (state.totalLessons == 0) 0f else {
                state.completedLessons.toFloat() / state.totalLessons.toFloat()
            }

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onOpenLearn()
                        }
                        .padding(vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = strings.learnTitle,
                        style = banglaStyle(
                            TextStyle(
                                color = palette.onSurface,
                                fontSize = theme.sp(17.5f),
                                fontWeight = FontWeight.Bold,
                            ),
                        ),
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp),
                    ) {
                        Text(
                            text = if (isBn) {
                                "${toBn(state.completedLessons)}/${toBn(state.totalLessons)} সম্পন্ন"
                            } else {
                                "${state.completedLessons}/${state.totalLessons} done"
                            },
                            style = banglaStyle(
                                TextStyle(
                                    color = palette.brandPine,
                                    fontSize = theme.sp(13f),
                                    fontWeight = FontWeight.Bold,
                                ),
                            ),
                        )
                        Icon(
                            imageVector = Icons.Rounded.ChevronRight,
                            contentDescription = null,
                            tint = palette.brandPine,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                }

                // Single clean spotlight card for the active next lesson (no nested borders inside!)
                if (!state.nextLessonTitle.isNullOrBlank() && !state.nextLessonId.isNullOrBlank()) {
                    Surface(
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onOpenNextLesson(state.nextLessonId)
                        },
                        shape = RoundedCornerShape(MuqimeRadius.card),
                        color = palette.surfaceCard,
                        border = BorderStroke(1.dp, palette.hairline),
                        shadowElevation = 0.dp,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                Image(
                                    painter = painterResource(
                                        id = if (allDone) {
                                            R.drawable.lesson_complete_trophy_clay
                                        } else {
                                            state.nextLessonIconRes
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
                                        text = if (allDone) {
                                            if (isBn) "সব পাঠ সম্পন্ন!" else "Course Complete!"
                                        } else {
                                            if (isBn) "পরবর্তী পাঠ" else "Up Next"
                                        },
                                        style = banglaStyle(
                                            TextStyle(
                                                color = palette.brandPine,
                                                fontSize = theme.sp(12f),
                                                fontWeight = FontWeight.Bold,
                                            ),
                                        ),
                                    )
                                    Text(
                                        text = state.nextLessonTitle,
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
                                    if (!state.nextLessonSubtitle.isNullOrBlank()) {
                                        Text(
                                            text = state.nextLessonSubtitle,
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
                                Icon(
                                    imageVector = Icons.Rounded.ChevronRight,
                                    contentDescription = null,
                                    tint = palette.mutedText,
                                )
                            }

                            LinearProgressIndicator(
                                progress = { progress.coerceIn(0.02f, 1f) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(5.dp)
                                    .clip(CircleShape),
                                color = palette.brandPine,
                                trackColor = palette.surfaceRecessed,
                                drawStopIndicator = {},
                            )
                        }
                    }
                }

                // Seamless Editorial Shortcut Rows directly on Canvas (no card box!)
                Column(modifier = Modifier.fillMaxWidth()) {
                    SeamlessQuickRow(
                        iconRes = R.drawable.surah_library_mushaf_clay,
                        title = if (isBn) "সূরা লাইব্রেরি ও অফলাইন অডিও" else "Surah Library & Offline Audio",
                        subtitle = if (isBn) "সূরা ফাতিহা, আয়াতুল কুরসি ও ১০টি ছোট সূরা" else "Al-Fatihah, Ayatul Kursi & 10 short surahs",
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onOpenSurahLibrary()
                        },
                    )
                    HorizontalDivider(thickness = 1.dp, color = palette.hairline)
                    SeamlessQuickRow(
                        iconRes = R.drawable.learn_3_5_post_salah_clay,
                        title = if (isBn) "জরুরি দোয়া ও তাসবিহ" else "Essential Duas & Adhkar",
                        subtitle = if (isBn) "নামাজ, ওযু, আযান ও মসজিদের ১৯টি দোয়া" else "19 authentic Salah, Wudu & Mosque duas",
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onOpenDuaLibrary()
                        },
                    )
                }
            }
        }

        // 5. Authentic Brand Footer with Founder's Original مقيم Vector Calligraphy
        item(key = "home_brand_footer") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp, bottom = 6.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Image(
                    painter = painterResource(
                        id = if (theme.isDark) R.drawable.ic_brand_logo_dark else R.drawable.ic_brand_logo,
                    ),
                    contentDescription = "MUQIME",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(width = 30.dp, height = 27.dp),
                )
                Spacer(Modifier.width(8.dp))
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
private fun QiblaMiniInstrumentCard(
    bearingDeg: Float,
    degLabel: String,
    cardinal: String,
    cityDisplay: String,
    title: String,
    isBn: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val theme = LocalMuqimeTheme.current
    val palette = theme.palette
    val dialRingColor = palette.hairline
    val dialTickColor = palette.mutedText.copy(alpha = 0.45f)
    val dialNeedleColor = palette.brandPine
    val dialCoreGlow = palette.primary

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
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top,
            ) {
                // Live Calibrated Mini Compass Dial showing exact Qibla azimuth for current district
                Box(
                    modifier = Modifier.size(52.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val r = size.minDimension / 2f
                        val c = center
                        drawCircle(
                            color = dialRingColor,
                            radius = r - 2.dp.toPx(),
                            style = Stroke(width = 1.2.dp.toPx()),
                        )
                        for (i in 0 until 12) {
                            val angleRad = (i * 30.0) * PI / 180.0
                            val inner = r - (if (i % 3 == 0) 7.dp.toPx() else 4.5.dp.toPx())
                            val outer = r - 2.5.dp.toPx()
                            drawLine(
                                color = if (i == 0) dialNeedleColor else dialTickColor,
                                start = Offset(
                                    c.x + (inner * cos(angleRad)).toFloat(),
                                    c.y + (inner * sin(angleRad)).toFloat(),
                                ),
                                end = Offset(
                                    c.x + (outer * cos(angleRad)).toFloat(),
                                    c.y + (outer * sin(angleRad)).toFloat(),
                                ),
                                strokeWidth = if (i % 3 == 0) 1.6.dp.toPx() else 1.dp.toPx(),
                                cap = StrokeCap.Round,
                            )
                        }
                        rotate(degrees = bearingDeg, pivot = c) {
                            val tipY = c.y - (r - 8.dp.toPx())
                            val arrow = Path().apply {
                                moveTo(c.x, tipY)
                                lineTo(c.x - 4.5.dp.toPx(), c.y + 4.dp.toPx())
                                lineTo(c.x, c.y + 1.dp.toPx())
                                lineTo(c.x + 4.5.dp.toPx(), c.y + 4.dp.toPx())
                                close()
                            }
                            drawPath(arrow, color = dialNeedleColor)
                            drawCircle(
                                color = dialCoreGlow,
                                radius = 3.dp.toPx(),
                                center = Offset(c.x, tipY),
                            )
                        }
                    }
                    Image(
                        painter = painterResource(id = R.drawable.kaaba_qibla_clay),
                        contentDescription = null,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.size(18.dp),
                    )
                }

                Icon(
                    imageVector = Icons.Rounded.ChevronRight,
                    contentDescription = null,
                    tint = palette.mutedText,
                    modifier = Modifier.size(18.dp),
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Row(
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    Text(
                        text = "$degLabel°",
                        style = banglaStyle(
                            TextStyle(
                                color = palette.onSurface,
                                fontSize = theme.sp(21f),
                                fontWeight = FontWeight.Bold,
                            ),
                        ),
                    )
                    Text(
                        text = cardinal,
                        style = banglaStyle(
                            TextStyle(
                                color = palette.brandPine,
                                fontSize = theme.sp(13f),
                                fontWeight = FontWeight.Bold,
                            ),
                        ),
                        modifier = Modifier.padding(bottom = 2.dp),
                    )
                }
                Text(
                    text = "$title · $cityDisplay",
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
private fun TriDateEditorialCard(
    hijriDay: String,
    hijriMonth: String,
    banglaShort: String,
    gregShort: String,
    title: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val theme = LocalMuqimeTheme.current
    val palette = theme.palette
    val gregTint = if (theme.isDark) Color(0xFF8FA8B8) else Color(0xFF476072)
    val banglaTint = if (theme.isDark) Color(0xFFC9A678) else Color(0xFF8C6239)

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
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(palette.surfaceRecessed),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = hijriDay,
                            style = banglaStyle(
                                TextStyle(
                                    color = palette.brandPine,
                                    fontSize = theme.sp(22f),
                                    fontWeight = FontWeight.Bold,
                                ),
                            ),
                        )
                    }
                    Text(
                        text = hijriMonth,
                        style = banglaStyle(
                            TextStyle(
                                color = palette.secondaryText,
                                fontSize = theme.sp(13.5f),
                                fontWeight = FontWeight.SemiBold,
                            ),
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Icon(
                    imageVector = Icons.Rounded.ChevronRight,
                    contentDescription = null,
                    tint = palette.mutedText,
                    modifier = Modifier.size(18.dp),
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = title,
                    style = banglaStyle(
                        TextStyle(
                            color = palette.onSurface,
                            fontSize = theme.sp(15.5f),
                            fontWeight = FontWeight.Bold,
                        ),
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = banglaShort,
                        style = banglaStyle(
                            TextStyle(
                                color = banglaTint,
                                fontSize = theme.sp(12f),
                                fontWeight = FontWeight.SemiBold,
                            ),
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = "·",
                        color = palette.mutedText,
                        fontSize = theme.sp(12f),
                    )
                    Text(
                        text = gregShort,
                        style = banglaStyle(
                            TextStyle(
                                color = gregTint,
                                fontSize = theme.sp(12f),
                                fontWeight = FontWeight.SemiBold,
                            ),
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Composable
private fun SeamlessQuickRow(
    @DrawableRes iconRes: Int,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
) {
    val theme = LocalMuqimeTheme.current
    val palette = theme.palette

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp, horizontal = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Image(
            painter = painterResource(id = iconRes),
            contentDescription = null,
            contentScale = ContentScale.Fit,
            modifier = Modifier.size(38.dp),
        )
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = title,
                style = banglaStyle(
                    TextStyle(
                        color = palette.onSurface,
                        fontSize = theme.sp(15f),
                        fontWeight = FontWeight.SemiBold,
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
        Icon(
            imageVector = Icons.Rounded.ChevronRight,
            contentDescription = null,
            tint = palette.mutedText,
            modifier = Modifier.size(18.dp),
        )
    }
}

private val bnDigits = charArrayOf('০', '১', '২', '৩', '৪', '৫', '৬', '৭', '৮', '৯')

private fun toBn(n: Int): String = n.toString().map { ch ->
    if (ch in '0'..'9') bnDigits[ch - '0'] else ch
}.joinToString("")
