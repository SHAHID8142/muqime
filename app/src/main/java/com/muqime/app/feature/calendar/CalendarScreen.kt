package com.muqime.app.feature.calendar

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.muqime.app.core.calendar.CalendarSystem
import com.muqime.app.core.calendar.TriCalendar
import com.muqime.app.core.designsystem.AppLanguage
import com.muqime.app.core.designsystem.LocalMuqimeStrings
import com.muqime.app.core.designsystem.LocalMuqimeTheme
import com.muqime.app.core.designsystem.MuqimeMotion
import com.muqime.app.core.designsystem.banglaStyle
import com.muqime.app.core.designsystem.banglaTabularStyle
import com.muqime.app.core.designsystem.tactileClickable
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import kotlin.math.min

data class DayPrayerPreview(
    val fajr: String,
    val sunrise: String,
    val maghrib: String,
)

@Composable
fun CalendarScreen(
    modifier: Modifier = Modifier,
    onBack: (() -> Unit)? = null,
    dayPrayerPreview: (LocalDate) -> DayPrayerPreview? = { null },
) {
    val theme = LocalMuqimeTheme.current
    val strings = LocalMuqimeStrings.current
    val palette = theme.palette
    val haptics = LocalHapticFeedback.current

    // Harmonized Warm Sanctuary / Obsidian mineral tones (calm 60-30-10 restraint)
    val hijriColor = palette.brandPine
    val gregColor = if (theme.isDark) Color(0xFF8FA8B8) else Color(0xFF476072)
    val banglaColor = if (theme.isDark) Color(0xFFC9A678) else Color(0xFF8C6239)
    val holidayColor = if (theme.isDark) Color(0xFFE08B84) else Color(0xFFB34B45)

    val today = remember { LocalDate.now() }
    val todayTri = remember(today) { TriCalendar.fromGregorian(today) }

    var activeSystem by remember { mutableStateOf(CalendarSystem.HIJRI) }
    var selectedDate by remember { mutableStateOf(today) }

    var hijriYear by remember { mutableIntStateOf(todayTri.hijri.year) }
    var hijriMonth by remember { mutableIntStateOf(todayTri.hijri.month) }

    var gregYearMonth by remember { mutableStateOf(YearMonth.from(today)) }

    var banglaYear by remember { mutableIntStateOf(todayTri.bangla.year) }
    var banglaMonth by remember { mutableIntStateOf(todayTri.bangla.month) }
    var showJumpSheet by remember { mutableStateOf(false) }

    val monthDays = remember(activeSystem, hijriYear, hijriMonth, gregYearMonth, banglaYear, banglaMonth) {
        runCatching {
            when (activeSystem) {
                CalendarSystem.HIJRI -> TriCalendar.hijriMonthDays(hijriYear, hijriMonth)
                CalendarSystem.GREGORIAN -> TriCalendar.gregorianMonthDays(gregYearMonth)
                CalendarSystem.BANGLA -> TriCalendar.banglaMonthDays(banglaYear, banglaMonth)
            }
        }.getOrElse { TriCalendar.gregorianMonthDays(YearMonth.from(today)) }
    }

    val isCurrentMonth = when (activeSystem) {
        CalendarSystem.HIJRI -> hijriYear == todayTri.hijri.year && hijriMonth == todayTri.hijri.month
        CalendarSystem.GREGORIAN -> gregYearMonth == YearMonth.from(today)
        CalendarSystem.BANGLA -> banglaYear == todayTri.bangla.year && banglaMonth == todayTri.bangla.month
    }

    val monthTitle = when (activeSystem) {
        CalendarSystem.HIJRI -> TriCalendar.formatHijriMonthYear(hijriYear, hijriMonth, strings.lang)
        CalendarSystem.GREGORIAN -> TriCalendar.formatGregorianMonthYear(gregYearMonth, strings.lang)
        CalendarSystem.BANGLA -> TriCalendar.formatBanglaMonthYear(banglaYear, banglaMonth, strings.lang)
    }

    val secondaryLines = remember(monthDays, activeSystem, strings.lang) {
        if (monthDays.isEmpty()) {
            "" to ""
        } else {
            val first = TriCalendar.fromGregorian(monthDays.first())
            val last = TriCalendar.fromGregorian(monthDays.last())

            val hijriSpan = run {
                val s = TriCalendar.formatHijriMonthYear(first.hijri.year, first.hijri.month, strings.lang)
                val e = TriCalendar.formatHijriMonthYear(last.hijri.year, last.hijri.month, strings.lang)
                if (s == e) s else "$s – $e"
            }
            val gregSpan = run {
                val s = TriCalendar.formatGregorianMonthYear(YearMonth.from(first.gregorian), strings.lang)
                val e = TriCalendar.formatGregorianMonthYear(YearMonth.from(last.gregorian), strings.lang)
                if (s == e) s else "$s – $e"
            }
            val banglaSpan = run {
                val s = TriCalendar.formatBanglaMonthYear(first.bangla.year, first.bangla.month, strings.lang)
                val e = TriCalendar.formatBanglaMonthYear(last.bangla.year, last.bangla.month, strings.lang)
                if (s == e) s else "$s – $e"
            }

            when (activeSystem) {
                CalendarSystem.HIJRI -> gregSpan to banglaSpan
                CalendarSystem.GREGORIAN -> hijriSpan to banglaSpan
                CalendarSystem.BANGLA -> hijriSpan to gregSpan
            }
        }
    }

    fun shiftMonth(delta: Int) {
        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        when (activeSystem) {
            CalendarSystem.HIJRI -> {
                val (ny, nm) = TriCalendar.shiftHijriMonth(hijriYear, hijriMonth, delta)
                if (ny in 1350..1500) {
                    hijriYear = ny
                    hijriMonth = nm
                }
            }
            CalendarSystem.GREGORIAN -> {
                gregYearMonth = gregYearMonth.plusMonths(delta.toLong())
            }
            CalendarSystem.BANGLA -> {
                val (ny, nm) = TriCalendar.shiftBanglaMonth(banglaYear, banglaMonth, delta)
                if (ny in 1350..1550) {
                    banglaYear = ny
                    banglaMonth = nm
                }
            }
        }
    }

    fun syncMonthToDate(date: LocalDate, targetSystem: CalendarSystem) {
        val tri = TriCalendar.fromGregorian(date)
        when (targetSystem) {
            CalendarSystem.HIJRI -> {
                hijriYear = tri.hijri.year
                hijriMonth = tri.hijri.month
            }
            CalendarSystem.GREGORIAN -> {
                gregYearMonth = YearMonth.from(date)
            }
            CalendarSystem.BANGLA -> {
                banglaYear = tri.bangla.year
                banglaMonth = tri.bangla.month
            }
        }
    }

    val selectedTri = remember(selectedDate) { TriCalendar.fromGregorian(selectedDate) }
    val selectedHoliday = remember(selectedDate, strings.lang) {
        TriCalendar.holidayForDate(selectedDate, strings.lang)
    }
    val monthHolidays = remember(monthDays, strings.lang) {
        TriCalendar.monthHolidays(monthDays, strings.lang)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // Header + Today jump pill
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                if (onBack != null) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .offset(x = (-12).dp)
                            .size(48.dp),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = if (strings.lang == AppLanguage.BN) "ফিরে যান" else "Back",
                            tint = palette.onSurface,
                        )
                    }
                }
                Text(
                    text = strings.calendarTitle,
                    style = banglaStyle(
                        TextStyle(
                            color = palette.onSurface,
                            fontSize = theme.sp(22f),
                            fontWeight = FontWeight.Bold,
                        ),
                    ),
                    modifier = if (onBack != null) Modifier.offset(x = (-8).dp) else Modifier,
                )
            }
            if (!isCurrentMonth || selectedDate != today) {
                Box(
                    modifier = Modifier
                        .heightIn(min = 44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(palette.surfaceRecessed)
                        .clickable(role = Role.Button) {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            selectedDate = today
                            syncMonthToDate(today, activeSystem)
                        }
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = strings.calendarTodayBtn,
                        style = banglaStyle(
                            TextStyle(
                                color = palette.onSurface,
                                fontSize = theme.sp(14f),
                                fontWeight = FontWeight.SemiBold,
                            ),
                        ),
                    )
                }
            }
        }

        // Primary Calendar System Switcher
        CalendarSystemPill(
            options = listOf(
                CalendarSystem.HIJRI to strings.calSystemHijri,
                CalendarSystem.GREGORIAN to strings.calSystemGregorian,
                CalendarSystem.BANGLA to strings.calSystemBangla,
            ),
            selected = activeSystem,
            onSelect = { newSystem ->
                if (newSystem != activeSystem) {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    activeSystem = newSystem
                    syncMonthToDate(selectedDate, newSystem)
                }
            },
        )

        // Seamless Open-Canvas Month Grid (supports horizontal swipe left/right)
        var dragAccum by remember { mutableFloatStateOf(0f) }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .pointerInput(activeSystem, hijriYear, hijriMonth, gregYearMonth, banglaYear, banglaMonth) {
                    detectHorizontalDragGestures(
                        onDragStart = { dragAccum = 0f },
                        onHorizontalDrag = { _, dragAmount -> dragAccum += dragAmount },
                        onDragEnd = {
                            if (dragAccum < -90f) {
                                shiftMonth(1)
                            } else if (dragAccum > 90f) {
                                shiftMonth(-1)
                            }
                            dragAccum = 0f
                        },
                    )
                },
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
                // Month navigation bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .clickable(role = Role.Button) { shiftMonth(-1) },
                        contentAlignment = Alignment.Center,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(palette.surfaceRecessed),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ChevronLeft,
                                contentDescription = strings.calPrevMonthDesc,
                                tint = palette.onSurface,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable(role = Role.Button) {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                showJumpSheet = true
                            }
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Text(
                                text = monthTitle,
                                color = palette.onSurface,
                                fontSize = theme.sp(18f),
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Icon(
                                imageVector = Icons.Rounded.KeyboardArrowDown,
                                contentDescription = strings.calJumpTitle,
                                tint = palette.mutedText,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                        if (secondaryLines.first.isNotEmpty()) {
                            Text(
                                text = secondaryLines.first,
                                style = banglaStyle(
                                    TextStyle(
                                        color = palette.mutedText,
                                        fontSize = theme.sp(14f),
                                        textAlign = TextAlign.Center,
                                    ),
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        if (secondaryLines.second.isNotEmpty()) {
                            Text(
                                text = secondaryLines.second,
                                style = banglaStyle(
                                    TextStyle(
                                        color = palette.mutedText,
                                        fontSize = theme.sp(14f),
                                        textAlign = TextAlign.Center,
                                    ),
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .clickable(role = Role.Button) { shiftMonth(1) },
                        contentAlignment = Alignment.Center,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(palette.surfaceRecessed),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ChevronRight,
                                contentDescription = strings.calNextMonthDesc,
                                tint = palette.onSurface,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                }

                // Weekday headers (Fri & Sat subtly tinted as weekend)
                val weekdayLabels = remember(strings.lang) {
                    TriCalendar.weekdayShortLabels(strings.lang)
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    weekdayLabels.forEachIndexed { idx, label ->
                        val isWeekendCol = idx == 5 || idx == 6
                        Text(
                            text = label,
                            modifier = Modifier.weight(1f),
                            style = banglaStyle(
                                TextStyle(
                                    color = if (isWeekendCol) holidayColor else palette.mutedText,
                                    fontSize = theme.sp(14f),
                                    fontWeight = if (isWeekendCol) FontWeight.SemiBold else FontWeight.Medium,
                                    textAlign = TextAlign.Center,
                                ),
                            ),
                            maxLines = 1,
                        )
                    }
                }

                // 7-column tri-date day grid
                val leadingEmpties = remember(monthDays) {
                    if (monthDays.isEmpty()) 0 else TriCalendar.sundayFirstIndex(monthDays.first().dayOfWeek)
                }
                val cells = remember(monthDays, leadingEmpties) {
                    buildList<LocalDate?> {
                        repeat(leadingEmpties) { add(null) }
                        addAll(monthDays)
                        while (size % 7 != 0) {
                            add(null)
                        }
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    cells.chunked(7).forEach { week ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            week.forEach { date ->
                                if (date == null) {
                                    Spacer(modifier = Modifier.weight(1f).height(62.dp))
                                } else {
                                    TriDateDayCell(
                                        date = date,
                                        activeSystem = activeSystem,
                                        isToday = date == today,
                                        isSelected = date == selectedDate,
                                        lang = strings.lang,
                                        hijriColor = hijriColor,
                                        gregColor = gregColor,
                                        banglaColor = banglaColor,
                                        holidayColor = holidayColor,
                                        onClick = {
                                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            selectedDate = date
                                        },
                                        modifier = Modifier.weight(1f),
                                    )
                                }
                            }
                        }
                    }
                }

                // Quiet footer legend inside open tonal strip
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(palette.surfaceRecessed.copy(alpha = 0.5f))
                        .padding(vertical = 8.dp, horizontal = 8.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    LegendDot(color = hijriColor, label = strings.calSystemHijri)
                    LegendDot(color = gregColor, label = strings.calSystemGregorian)
                    LegendDot(color = banglaColor, label = strings.calSystemBangla)
                    LegendDot(color = holidayColor, label = strings.calHolidayLegend)
                }
        }

        HorizontalDivider(thickness = 1.dp, color = palette.hairline)

        // Selected Day Tri-Calendar Breakdown directly on Open Canvas
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp, vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
                val isWeekend = selectedDate.dayOfWeek == DayOfWeek.FRIDAY ||
                    selectedDate.dayOfWeek == DayOfWeek.SATURDAY
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = TriCalendar.weekdayName(selectedDate.dayOfWeek, strings.lang),
                            color = if (isWeekend) holidayColor else palette.onSurface,
                            fontSize = theme.sp(15f),
                            fontWeight = FontWeight.Bold,
                        )
                        if (selectedDate == today) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(palette.surfaceRecessed)
                                    .padding(horizontal = 8.dp, vertical = 2.dp),
                            ) {
                                Text(
                                    text = strings.calTodayBadge,
                                    color = palette.brandPine,
                                    fontSize = theme.sp(12f),
                                    fontWeight = FontWeight.SemiBold,
                                )
                            }
                        }
                    }

                    if (isWeekend) {
                        Text(
                            text = strings.calWeekendBadge,
                            color = holidayColor,
                            fontSize = theme.sp(12.5f),
                            fontWeight = FontWeight.Medium,
                        )
                    }
                }

                if (selectedHoliday != null) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(holidayColor),
                        )
                        Text(
                            text = selectedHoliday.title,
                            color = holidayColor,
                            fontSize = theme.sp(14f),
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }

                // Arabic (Hijri) main date
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(hijriColor),
                        )
                        Text(
                            text = strings.calLabelHijri,
                            color = palette.mutedText,
                            fontSize = theme.sp(12f),
                        )
                    }
                    Text(
                        text = TriCalendar.formatHijriFull(selectedTri.hijri, strings.lang),
                        color = palette.onSurface,
                        fontSize = theme.sp(19.5f),
                        fontWeight = FontWeight.Bold,
                    )
                }

                HorizontalDivider(thickness = 1.dp, color = palette.hairline)

                // English & Bengali side by side cleanly (no heavy inner boxes)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(gregColor),
                            )
                            Text(
                                text = strings.calLabelGregorian,
                                color = palette.mutedText,
                                fontSize = theme.sp(12f),
                            )
                        }
                        Text(
                            text = TriCalendar.formatGregorianFull(selectedTri.gregorian, strings.lang),
                            color = palette.onSurface,
                            fontSize = theme.sp(14f),
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(banglaColor),
                            )
                            Text(
                                text = strings.calLabelBangla,
                                color = palette.mutedText,
                                fontSize = theme.sp(12f),
                            )
                        }
                        Text(
                            text = TriCalendar.formatBanglaFull(selectedTri.bangla, strings.lang),
                            color = palette.onSurface,
                            fontSize = theme.sp(14f),
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }

                val prayerPreview = remember(selectedDate, strings.lang) {
                    dayPrayerPreview(selectedDate)
                }
                if (prayerPreview != null) {
                    HorizontalDivider(thickness = 1.dp, color = palette.hairline)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            Text(
                                text = if (strings.lang == AppLanguage.BN) "ফজর" else "Fajr",
                                style = banglaStyle(TextStyle(color = palette.mutedText, fontSize = theme.sp(14f))),
                            )
                            Text(
                                text = prayerPreview.fajr,
                                style = banglaTabularStyle(
                                    TextStyle(
                                        color = palette.onSurface,
                                        fontSize = theme.sp(15f),
                                        fontWeight = FontWeight.SemiBold,
                                    ),
                                ),
                            )
                        }
                        Column(
                            modifier = Modifier.weight(1f),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            Text(
                                text = strings.sunriseLabel,
                                style = banglaStyle(TextStyle(color = palette.mutedText, fontSize = theme.sp(14f))),
                            )
                            Text(
                                text = prayerPreview.sunrise,
                                style = banglaTabularStyle(
                                    TextStyle(
                                        color = palette.onSurface,
                                        fontSize = theme.sp(15f),
                                        fontWeight = FontWeight.SemiBold,
                                    ),
                                ),
                            )
                        }
                        Column(
                            modifier = Modifier.weight(1f),
                            horizontalAlignment = Alignment.End,
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            Text(
                                text = strings.maghribLabel,
                                style = banglaStyle(TextStyle(color = palette.mutedText, fontSize = theme.sp(14f))),
                            )
                            Text(
                                text = prayerPreview.maghrib,
                                style = banglaTabularStyle(
                                    TextStyle(
                                        color = palette.onSurface,
                                        fontSize = theme.sp(15f),
                                        fontWeight = FontWeight.SemiBold,
                                    ),
                                ),
                            )
                        }
                    }
                }
            }
        HorizontalDivider(thickness = 1.dp, color = palette.hairline)

        // Holidays & Notable Dates This Month directly on Open Canvas
        if (monthHolidays.isNotEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(
                    text = strings.calMonthMilestonesTitle,
                    color = palette.brandPine,
                    fontSize = theme.sp(13.5f),
                    fontWeight = FontWeight.Bold,
                )
                monthHolidays.forEachIndexed { idx, (holidayDate, holiday) ->
                    val tri = remember(holidayDate) { TriCalendar.fromGregorian(holidayDate) }
                    val isSel = holidayDate == selectedDate
                    if (idx > 0) {
                        HorizontalDivider(thickness = 1.dp, color = palette.hairline)
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (isSel) palette.surfaceRecessed else Color.Transparent)
                            .clickable(role = Role.Button) {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                selectedDate = holidayDate
                            }
                            .padding(horizontal = 6.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(holidayColor),
                        )
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            Text(
                                text = holiday.title,
                                color = palette.onSurface,
                                fontSize = theme.sp(14.5f),
                                fontWeight = FontWeight.SemiBold,
                            )
                            Text(
                                text = "${TriCalendar.formatGregorianFull(tri.gregorian, strings.lang)}  ·  ${TriCalendar.formatBanglaFull(tri.bangla, strings.lang)}",
                                color = palette.mutedText,
                                fontSize = theme.sp(12f),
                            )
                        }
                        Text(
                            text = TriCalendar.formatHijriFull(tri.hijri, strings.lang),
                            color = palette.brandPine,
                            fontSize = theme.sp(12.5f),
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }
            }
            HorizontalDivider(thickness = 1.dp, color = palette.hairline)
        }

        Text(
            text = strings.calMoonSightingNote,
            color = palette.mutedText,
            fontSize = theme.sp(12f),
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 2.dp),
        )

        Spacer(Modifier.height(6.dp))
    }

    if (showJumpSheet) {
        val currentYear = when (activeSystem) {
            CalendarSystem.HIJRI -> hijriYear
            CalendarSystem.GREGORIAN -> gregYearMonth.year
            CalendarSystem.BANGLA -> banglaYear
        }
        val currentMonth = when (activeSystem) {
            CalendarSystem.HIJRI -> hijriMonth
            CalendarSystem.GREGORIAN -> gregYearMonth.monthValue
            CalendarSystem.BANGLA -> banglaMonth
        }
        val currentDay = when (activeSystem) {
            CalendarSystem.HIJRI -> selectedTri.hijri.day
            CalendarSystem.GREGORIAN -> selectedTri.gregorian.dayOfMonth
            CalendarSystem.BANGLA -> selectedTri.bangla.day
        }
        CalendarJumpSheet(
            activeSystem = activeSystem,
            initialYear = currentYear,
            initialMonth = currentMonth,
            initialDay = currentDay,
            onDismiss = { showJumpSheet = false },
            onJumpToday = {
                selectedDate = today
                syncMonthToDate(today, activeSystem)
                showJumpSheet = false
            },
            onApply = { targetYear, targetMonth, targetDay ->
                val resolved = TriCalendar.resolveDateInCalendar(
                    system = activeSystem,
                    year = targetYear,
                    month = targetMonth,
                    day = targetDay,
                )
                if (resolved != null) {
                    selectedDate = resolved
                    syncMonthToDate(resolved, activeSystem)
                }
                showJumpSheet = false
            },
        )
    }
}

@Composable
private fun LegendDot(color: Color, label: String) {
    val theme = LocalMuqimeTheme.current
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        Box(
            modifier = Modifier
                .size(6.dp)
                .clip(CircleShape)
                .background(color),
        )
        Text(
            text = label,
            style = banglaStyle(
                TextStyle(
                    color = theme.palette.mutedText,
                    fontSize = theme.sp(14f),
                    fontWeight = FontWeight.Medium,
                ),
            ),
        )
    }
}

@Composable
private fun TriDateDayCell(
    date: LocalDate,
    activeSystem: CalendarSystem,
    isToday: Boolean,
    isSelected: Boolean,
    lang: AppLanguage,
    hijriColor: Color,
    gregColor: Color,
    banglaColor: Color,
    holidayColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val theme = LocalMuqimeTheme.current
    val palette = theme.palette
    val tri = remember(date) { TriCalendar.fromGregorian(date) }
    val holiday = remember(date, lang) { TriCalendar.holidayForDate(date, lang) }
    val isWeekend = date.dayOfWeek == DayOfWeek.FRIDAY || date.dayOfWeek == DayOfWeek.SATURDAY

    val (topNum, topColor) = when (activeSystem) {
        CalendarSystem.HIJRI -> tri.hijri.day to hijriColor
        CalendarSystem.GREGORIAN -> tri.gregorian.dayOfMonth to gregColor
        CalendarSystem.BANGLA -> tri.bangla.day to banglaColor
    }
    val (subLeftNum, subLeftColor, subRightNum, subRightColor) = when (activeSystem) {
        CalendarSystem.HIJRI -> Quad(tri.gregorian.dayOfMonth, gregColor, tri.bangla.day, banglaColor)
        CalendarSystem.GREGORIAN -> Quad(tri.hijri.day, hijriColor, tri.bangla.day, banglaColor)
        CalendarSystem.BANGLA -> Quad(tri.hijri.day, hijriColor, tri.gregorian.dayOfMonth, gregColor)
    }

    val motionEnabled = MuqimeMotion.rememberEnabled()
    val bgColor by animateColorAsState(
        targetValue = when {
            isSelected -> palette.onSurface
            isToday -> palette.surfaceRecessed
            else -> Color.Transparent
        },
        animationSpec = MuqimeMotion.colorTween(160, motionEnabled),
        label = "triDayCellBg",
    )

    val borderMod = if (isToday && !isSelected) {
        Modifier.border(1.25.dp, palette.brandPine, RoundedCornerShape(12.dp))
    } else {
        Modifier
    }

    val effectiveTopColor = when {
        isSelected -> palette.surface
        isWeekend -> holidayColor
        else -> topColor
    }

    val a11yLabel = remember(tri, lang, holiday) {
        val base = "${TriCalendar.formatHijriFull(tri.hijri, lang)}, ${TriCalendar.formatGregorianFull(tri.gregorian, lang)}, ${TriCalendar.formatBanglaFull(tri.bangla, lang)}"
        if (holiday != null) "$base, ${holiday.title}" else base
    }

    Box(
        modifier = modifier
            .height(62.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(bgColor)
            .then(borderMod)
            .tactileClickable(pressedScale = 0.96f, onClick = onClick)
            .semantics { contentDescription = a11yLabel },
    ) {
        if (holiday != null) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 4.dp, end = 4.dp)
                    .size(4.5.dp)
                    .clip(CircleShape)
                    .background(if (isSelected) palette.surface else holidayColor),
            )
        }
        val compactSubScale = min(theme.textSize.scale, 1.15f)
        val subDigitSize = (12.5f * compactSubScale).sp
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 2.dp, vertical = 5.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = TriCalendar.toLocalizedDigits(topNum, lang),
                style = TextStyle(
                    color = effectiveTopColor,
                    fontSize = theme.sp(16f),
                    fontWeight = FontWeight.Bold,
                    lineHeight = theme.sp(18f),
                    fontFeatureSettings = "tnum",
                    platformStyle = PlatformTextStyle(includeFontPadding = false),
                ),
                maxLines = 1,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = TriCalendar.toLocalizedDigits(subLeftNum, lang),
                    style = TextStyle(
                        color = if (isSelected) palette.surface.copy(alpha = 0.88f) else subLeftColor,
                        fontSize = subDigitSize,
                        fontWeight = FontWeight.Medium,
                        lineHeight = (14f * compactSubScale).sp,
                        fontFeatureSettings = "tnum",
                        platformStyle = PlatformTextStyle(includeFontPadding = false),
                    ),
                    maxLines = 1,
                    softWrap = false,
                )
                Text(
                    text = TriCalendar.toLocalizedDigits(subRightNum, lang),
                    style = TextStyle(
                        color = if (isSelected) palette.surface.copy(alpha = 0.76f) else subRightColor,
                        fontSize = subDigitSize,
                        fontWeight = FontWeight.Medium,
                        lineHeight = (14f * compactSubScale).sp,
                        fontFeatureSettings = "tnum",
                        platformStyle = PlatformTextStyle(includeFontPadding = false),
                    ),
                    maxLines = 1,
                    softWrap = false,
                )
            }
        }
    }
}

private data class Quad<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)

@Composable
private fun <T> CalendarSystemPill(
    options: List<Pair<T, String>>,
    selected: T,
    onSelect: (T) -> Unit,
) {
    val theme = LocalMuqimeTheme.current
    val palette = theme.palette
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(palette.surfaceRecessed)
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        options.forEach { (value, label) ->
            val isSelected = value == selected
            val bg by animateColorAsState(
                targetValue = if (isSelected) palette.surfaceCard else Color.Transparent,
                label = "calPillBg",
            )
            val textColor by animateColorAsState(
                targetValue = if (isSelected) palette.onSurface else palette.mutedText,
                label = "calPillText",
            )
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(38.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(bg)
                    .clickable(role = Role.Tab) { onSelect(value) },
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = label,
                    color = textColor,
                    fontSize = theme.sp(14f),
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CalendarJumpSheet(
    activeSystem: CalendarSystem,
    initialYear: Int,
    initialMonth: Int,
    initialDay: Int,
    onDismiss: () -> Unit,
    onJumpToday: () -> Unit,
    onApply: (year: Int, month: Int, day: Int) -> Unit,
) {
    val theme = LocalMuqimeTheme.current
    val strings = LocalMuqimeStrings.current
    val palette = theme.palette
    val haptics = LocalHapticFeedback.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    val (minYear, maxYear) = when (activeSystem) {
        CalendarSystem.HIJRI -> 1350 to 1500
        CalendarSystem.GREGORIAN -> 1930 to 2075
        CalendarSystem.BANGLA -> 1340 to 1485
    }
    val yearsList = remember(minYear, maxYear) { (minYear..maxYear).toList() }

    var pickedYear by remember(initialYear) { mutableIntStateOf(initialYear.coerceIn(minYear, maxYear)) }
    var pickedMonth by remember(initialMonth) { mutableIntStateOf(initialMonth.coerceIn(1, 12)) }
    var pickedDay by remember(initialDay) { mutableIntStateOf(initialDay.coerceIn(1, 31)) }
    var editingYear by remember { mutableStateOf(false) }
    var yearInput by remember(initialYear) { mutableStateOf(initialYear.toString()) }

    val maxDaysInMonth = remember(activeSystem, pickedYear, pickedMonth) {
        runCatching {
            when (activeSystem) {
                CalendarSystem.HIJRI -> TriCalendar.hijriMonthDays(pickedYear, pickedMonth).size
                CalendarSystem.GREGORIAN -> YearMonth.of(pickedYear, pickedMonth).lengthOfMonth()
                CalendarSystem.BANGLA -> TriCalendar.banglaMonthDays(pickedYear, pickedMonth).size
            }
        }.getOrElse { 30 }.coerceIn(28, 31)
    }
    val clampedDay = pickedDay.coerceIn(1, maxDaysInMonth)
    val daysList = remember(maxDaysInMonth) { (1..maxDaysInMonth).toList() }

    val previewDate = remember(activeSystem, pickedYear, pickedMonth, clampedDay) {
        TriCalendar.resolveDateInCalendar(activeSystem, pickedYear, pickedMonth, clampedDay)
    }
    val previewText = remember(previewDate, strings.lang) {
        previewDate?.let { d ->
            val tri = TriCalendar.fromGregorian(d)
            val wd = TriCalendar.weekdayName(d.dayOfWeek, strings.lang)
            "$wd · ${TriCalendar.formatHijriFull(tri.hijri, strings.lang)} · ${TriCalendar.formatGregorianFull(tri.gregorian, strings.lang)}"
        }.orEmpty()
    }

    val yearListState = rememberLazyListState(
        initialFirstVisibleItemIndex = (pickedYear - minYear - 2).coerceAtLeast(0),
    )
    val dayListState = rememberLazyListState(
        initialFirstVisibleItemIndex = (clampedDay - 3).coerceAtLeast(0),
    )

    LaunchedEffect(pickedYear) {
        if (!editingYear) {
            yearListState.animateScrollToItem((pickedYear - minYear - 2).coerceAtLeast(0))
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = palette.surface,
        contentColor = palette.onSurface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // Title + Live Preview
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = strings.calJumpTitle,
                    style = banglaStyle(
                        TextStyle(
                            color = palette.onSurface,
                            fontSize = theme.sp(18f),
                            fontWeight = FontWeight.Bold,
                        ),
                    ),
                )
                if (previewText.isNotEmpty()) {
                    Text(
                        text = previewText,
                        style = banglaStyle(
                            TextStyle(
                                color = palette.mutedText,
                                fontSize = theme.sp(14f),
                            ),
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            // Year Row: Smooth Horizontal Year Pills + Optional Direct Edit Toggle
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if (editingYear) {
                    OutlinedTextField(
                        value = yearInput,
                        onValueChange = { raw ->
                            val digits = raw.filter { it.isDigit() }.take(4)
                            yearInput = digits
                            digits.toIntOrNull()?.let { y ->
                                if (y in minYear..maxYear) pickedYear = y
                            }
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        textStyle = androidx.compose.ui.text.TextStyle(
                            fontSize = theme.sp(16f),
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                            color = palette.onSurface,
                        ),
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                    )
                } else {
                    LazyRow(
                        state = yearListState,
                        modifier = Modifier.weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        items(yearsList, key = { it }, contentType = { "year_pill" }) { yr ->
                            val isSel = yr == pickedYear
                            Box(
                                modifier = Modifier
                                    .heightIn(min = 44.dp)
                                    .clip(RoundedCornerShape(11.dp))
                                    .background(if (isSel) palette.onSurface else palette.surfaceRecessed)
                                    .clickable(role = Role.Button) {
                                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        pickedYear = yr
                                        yearInput = yr.toString()
                                    }
                                    .padding(horizontal = 14.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = TriCalendar.toLocalizedDigits(yr, strings.lang),
                                    style = banglaTabularStyle(
                                        TextStyle(
                                            color = if (isSel) palette.surface else palette.onSurface,
                                            fontSize = theme.sp(14.5f),
                                            fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium,
                                        ),
                                    ),
                                )
                            }
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(11.dp))
                        .background(if (editingYear) palette.onSurface else palette.surfaceRecessed)
                        .clickable(role = Role.Button) {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            if (editingYear) {
                                yearInput.toIntOrNull()?.let { y ->
                                    pickedYear = y.coerceIn(minYear, maxYear)
                                }
                            } else {
                                yearInput = pickedYear.toString()
                            }
                            editingYear = !editingYear
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Edit,
                        contentDescription = if (strings.lang == AppLanguage.BN) "বছর লিখুন" else "Type year",
                        tint = if (editingYear) palette.surface else palette.onSurface,
                        modifier = Modifier.size(19.dp),
                    )
                }
            }

            // 3x4 12-Month Grid (1-tap any month)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                (1..12).chunked(3).forEach { rowMonths ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        rowMonths.forEach { month ->
                            val isSelected = month == pickedMonth
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 44.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(
                                        if (isSelected) palette.onSurface else palette.surfaceRecessed,
                                    )
                                    .clickable(role = Role.Button) {
                                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        pickedMonth = month
                                    },
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = TriCalendar.monthName(activeSystem, month, strings.lang),
                                    style = banglaStyle(
                                        TextStyle(
                                            color = if (isSelected) palette.surface else palette.onSurface,
                                            fontSize = theme.sp(14f),
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        ),
                                    ),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.padding(horizontal = 6.dp),
                                )
                            }
                        }
                    }
                }
            }

            // Day Strip: Smooth Horizontal Scrollable Day Pills (1..maxDaysInMonth)
            LazyRow(
                state = dayListState,
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                items(daysList, key = { it }, contentType = { "day_pill" }) { day ->
                    val isSel = day == clampedDay
                    Box(
                        modifier = Modifier
                            .size(width = 44.dp, height = 44.dp)
                            .clip(RoundedCornerShape(11.dp))
                            .background(if (isSel) palette.onSurface else palette.surfaceRecessed)
                            .clickable(role = Role.Button) {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                pickedDay = day
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = TriCalendar.toLocalizedDigits(day, strings.lang),
                            style = banglaTabularStyle(
                                TextStyle(
                                    color = if (isSel) palette.surface else palette.onSurface,
                                    fontSize = theme.sp(14f),
                                    fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium,
                                ),
                            ),
                        )
                    }
                }
            }

            // Actions: Today + Go (48dp touch height, Lime primary CTA)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedButton(
                    onClick = onJumpToday,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp),
                    shape = RoundedCornerShape(999.dp),
                    border = BorderStroke(1.dp, palette.hairline),
                ) {
                    Text(
                        text = strings.calendarTodayBtn,
                        style = banglaStyle(
                            TextStyle(
                                color = palette.onSurface,
                                fontSize = theme.sp(14.5f),
                                fontWeight = FontWeight.SemiBold,
                            ),
                        ),
                    )
                }
                Button(
                    onClick = { onApply(pickedYear, pickedMonth, clampedDay) },
                    modifier = Modifier
                        .weight(1.5f)
                        .heightIn(min = 48.dp),
                    shape = RoundedCornerShape(999.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = palette.primary,
                        contentColor = palette.onPrimary,
                    ),
                ) {
                    Text(
                        text = strings.calJumpGoBtn,
                        style = banglaStyle(
                            TextStyle(
                                fontSize = theme.sp(15f),
                                fontWeight = FontWeight.Bold,
                            ),
                        ),
                    )
                }
            }
        }
    }
}
