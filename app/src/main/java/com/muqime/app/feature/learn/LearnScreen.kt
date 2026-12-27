package com.muqime.app.feature.learn

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.muqime.app.R
import com.muqime.app.core.designsystem.AppLanguage
import com.muqime.app.core.designsystem.LocalMuqimeStrings
import com.muqime.app.core.designsystem.LocalMuqimeTheme
import com.muqime.app.core.designsystem.SculptedCard
import com.muqime.app.core.designsystem.tactileClickable
import kotlinx.coroutines.launch

@Composable
fun LearnScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val theme = LocalMuqimeTheme.current
    val strings = LocalMuqimeStrings.current
    val palette = theme.palette
    val haptics = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val isBn = strings.lang == AppLanguage.BN

    val progressStore = remember(context) { LearnProgressStore(context) }
    var completedIds by remember { mutableStateOf(progressStore.completedLessonIds()) }
    var completedQuizUnits by remember { mutableStateOf(progressStore.completedQuizUnitIds()) }
    var memorizedAyahs by remember { mutableStateOf(progressStore.memorizedAyahKeys()) }
    var scriptStyle by remember { mutableStateOf(progressStore.quranScriptStyle()) }
    var showPronunciation by remember { mutableStateOf(progressStore.showPronunciation()) }

    var curriculum by remember { mutableStateOf<SalahCurriculum?>(null) }
    var loadError by remember { mutableStateOf(false) }
    var reloadKey by remember { mutableIntStateOf(0) }

    var activeLesson by remember { mutableStateOf<SalahLesson?>(null) }
    var activeQuizUnit by remember { mutableStateOf<SalahUnit?>(null) }

    LaunchedEffect(reloadKey) {
        loadError = false
        runCatching { SalahContentRepository.loadFromAssets(context) }
            .onSuccess { curriculum = it }
            .onFailure { loadError = true }
    }

    // 1. Unit Mastery Quiz Player
    val quizUnit = activeQuizUnit
    if (quizUnit != null && quizUnit.quiz.isNotEmpty()) {
        UnitQuizPlayer(
            unit = quizUnit,
            isBn = isBn,
            onBack = { activeQuizUnit = null },
            onComplete = {
                completedQuizUnits = progressStore.markQuizCompleted(quizUnit.id)
                activeQuizUnit = null
            },
            modifier = modifier,
        )
        return
    }

    // 2. Swipeable HorizontalPager Lesson Player
    val lesson = activeLesson
    if (lesson != null) {
        val steps = lesson.steps
        val pagerState = rememberPagerState(initialPage = 0) { steps.size.coerceAtLeast(1) }
        val stepHistory = remember(lesson.id) { mutableStateListOf<Int>() }
        var lastRecordedPage by remember(lesson.id) { mutableIntStateOf(0) }
        var isPoppingBack by remember(lesson.id) { mutableStateOf(false) }
        var showIkhtilaf by remember(pagerState.currentPage) { mutableStateOf(false) }
        val progress = if (steps.isEmpty()) 0f else (pagerState.currentPage + 1f) / steps.size.toFloat()

        // Record each step visited so Android Back steps back one step before returning to Learn hub.
        LaunchedEffect(pagerState.currentPage) {
            val cur = pagerState.currentPage
            if (cur != lastRecordedPage) {
                if (!isPoppingBack) {
                    stepHistory.add(lastRecordedPage)
                }
                isPoppingBack = false
                lastRecordedPage = cur
            }
        }

        BackHandler(enabled = true) {
            when {
                stepHistory.isNotEmpty() -> {
                    val prev = stepHistory.removeAt(stepHistory.lastIndex)
                    isPoppingBack = true
                    scope.launch { pagerState.animateScrollToPage(prev) }
                }
                pagerState.currentPage > 0 -> {
                    isPoppingBack = true
                    scope.launch { pagerState.animateScrollToPage(pagerState.currentPage - 1) }
                }
                else -> activeLesson = null
            }
        }

        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                IconButton(onClick = { activeLesson = null }) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = if (isBn) "ফিরে যান" else "Back",
                        tint = palette.onSurface,
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isBn) lesson.titleBn else lesson.titleEn,
                        color = palette.onSurface,
                        fontSize = theme.sp(18f),
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = if (isBn) {
                            "ধাপ ${toBnDigits(pagerState.currentPage + 1)} / ${toBnDigits(steps.size)}"
                        } else {
                            "Step ${pagerState.currentPage + 1} of ${steps.size}"
                        },
                        color = palette.mutedText,
                        fontSize = theme.sp(13f),
                    )
                }
            }

            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(CircleShape),
                color = palette.brandPine,
                trackColor = palette.surfaceRecessed,
                drawStopIndicator = {},
            )

            // 1-Tap Horizontal Jump Strip when a lesson has 4+ Surahs or Duas
            if (steps.size >= 4) {
                val stripState = rememberLazyListState()
                LaunchedEffect(pagerState.currentPage) {
                    stripState.animateScrollToItem(pagerState.currentPage.coerceAtLeast(0))
                }
                LazyRow(
                    state = stripState,
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    contentPadding = PaddingValues(vertical = 2.dp),
                ) {
                    itemsIndexed(steps) { idx, st ->
                        val selected = idx == pagerState.currentPage
                        val rawLabel = if (isBn) st.headingBn else st.headingEn
                        val shortLabel = rawLabel.substringBefore(" (").removePrefix("সূরা ").removePrefix("Surah ")
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (selected) palette.brandPine else palette.surfaceRecessed)
                                .border(
                                    BorderStroke(1.dp, if (selected) palette.brandPine else palette.hairline),
                                    RoundedCornerShape(10.dp),
                                )
                                .clickable {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    scope.launch { pagerState.animateScrollToPage(idx) }
                                }
                                .padding(horizontal = 11.dp, vertical = 6.dp),
                        ) {
                            Text(
                                text = shortLabel,
                                color = if (selected) palette.onBrandPine else palette.secondaryText,
                                fontSize = theme.sp(12f),
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            )
                        }
                    }
                }
            }

            HorizontalPager(
                state = pagerState,
                modifier = Modifier.weight(1f),
            ) { pageIdx ->
                val step = steps.getOrNull(pageIdx) ?: return@HorizontalPager
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    if (step.ayahs.isNotEmpty()) {
                        SurahStudyView(
                            step = step,
                            isBn = isBn,
                            isActivePage = pagerState.currentPage == pageIdx,
                            scriptStyle = scriptStyle,
                            onChangeScript = { style ->
                                scriptStyle = progressStore.setQuranScriptStyle(style)
                            },
                            showPronunciation = showPronunciation,
                            onTogglePronunciation = {
                                showPronunciation = progressStore.setShowPronunciation(!showPronunciation)
                            },
                            memorizedKeys = memorizedAyahs,
                            onToggleMemorized = { key ->
                                memorizedAyahs = progressStore.toggleAyahMemorized(key)
                            },
                        )
                    } else if (step.duas.isNotEmpty()) {
                        DuaStudyView(
                            step = step,
                            isBn = isBn,
                            scriptStyle = scriptStyle,
                            onChangeScript = { style ->
                                scriptStyle = progressStore.setQuranScriptStyle(style)
                            },
                            showPronunciation = showPronunciation,
                            onTogglePronunciation = {
                                showPronunciation = progressStore.setShowPronunciation(!showPronunciation)
                            },
                            memorizedKeys = memorizedAyahs,
                            onToggleMemorized = { key ->
                                memorizedAyahs = progressStore.toggleAyahMemorized(key)
                            },
                        )
                    } else {
                        SculptedCard(cornerRadius = 24.dp, contentPadding = 18.dp) {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                Image(
                                    painter = painterResource(id = lessonIconRes(lesson.id)),
                                    contentDescription = null,
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier
                                        .size(56.dp)
                                        .align(Alignment.CenterHorizontally),
                                )
                                Text(
                                    text = if (isBn) step.headingBn else step.headingEn,
                                    color = palette.onSurface,
                                    fontSize = theme.sp(18f),
                                    fontWeight = FontWeight.Bold,
                                )

                                val arabic = step.arabicPlaceholder
                                if (!arabic.isNullOrBlank()) {
                                    val isPlaceholderArabic = arabic.trimStart().startsWith("[PLACEHOLDER")
                                    if (isPlaceholderArabic) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(14.dp))
                                                .background(palette.surfaceRecessed)
                                                .border(BorderStroke(1.dp, palette.hairline), RoundedCornerShape(14.dp))
                                                .padding(horizontal = 14.dp, vertical = 14.dp),
                                        ) {
                                            Text(
                                                text = if (isBn) {
                                                    "আরবি দোয়া ও তিলাওয়াত আলেম যাচাইয়ের পর যুক্ত হবে।"
                                                } else {
                                                    "Verified Arabic dua will appear here after scholar review."
                                                },
                                                color = palette.mutedText,
                                                fontSize = theme.sp(13.5f),
                                                lineHeight = theme.sp(21f),
                                            )
                                        }
                                    } else {
                                        val quranFont = remember(scriptStyle) {
                                            FontFamily(
                                                Font(
                                                    if (scriptStyle == QuranScriptStyle.INDOPAK) {
                                                        R.font.indopak_quran
                                                    } else {
                                                        R.font.amiri_quran
                                                    },
                                                ),
                                            )
                                        }
                                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clip(RoundedCornerShape(16.dp))
                                                    .background(palette.surfaceRecessed)
                                                    .padding(horizontal = 16.dp, vertical = 18.dp),
                                            ) {
                                                Text(
                                                    text = arabic,
                                                    color = palette.onSurface,
                                                    style = TextStyle(
                                                        fontFamily = quranFont,
                                                        fontSize = theme.sp(26f),
                                                        lineHeight = theme.sp(58f),
                                                        textAlign = TextAlign.Start,
                                                        platformStyle = PlatformTextStyle(includeFontPadding = true),
                                                    ),
                                                    modifier = Modifier.fillMaxWidth(),
                                                )
                                            }
                                        }
                                    }
                                }

                                Text(
                                    text = if (isBn) step.bodyBn else step.bodyEn,
                                    color = palette.secondaryText,
                                    fontSize = theme.sp(15f),
                                    lineHeight = theme.sp(24f),
                                )

                                val src = step.sourceEdition
                                if (!src.isNullOrBlank()) {
                                    Text(
                                        text = if (isBn) "সূত্র: $src" else "Source: $src",
                                        color = palette.mutedText,
                                        fontSize = theme.sp(11.5f),
                                    )
                                }
                            }
                        }
                    }

                    val ikhtilafText = if (isBn) step.ikhtilafBn else step.ikhtilafEn
                    if (!ikhtilafText.isNullOrBlank()) {
                        Surface(
                            onClick = { showIkhtilaf = !showIkhtilaf },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(18.dp),
                            color = palette.surfaceCard,
                            border = BorderStroke(1.dp, palette.hairline),
                            shadowElevation = 0.dp,
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Text(
                                        text = if (isBn) "ইখতিলাফ নোট (অন্যান্য মত)" else "Scholarly Note (Ikhtilaf)",
                                        color = palette.brandPine,
                                        fontSize = theme.sp(14f),
                                        fontWeight = FontWeight.SemiBold,
                                    )
                                    Icon(
                                        imageVector = if (showIkhtilaf) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                                        contentDescription = null,
                                        tint = palette.mutedText,
                                    )
                                }
                                AnimatedVisibility(visible = showIkhtilaf) {
                                    Text(
                                        text = ikhtilafText,
                                        color = palette.secondaryText,
                                        fontSize = theme.sp(14f),
                                        lineHeight = theme.sp(22f),
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                if (steps.size > 1) {
                    OutlinedButton(
                        onClick = {
                            if (pagerState.currentPage > 0) {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                scope.launch { pagerState.animateScrollToPage(pagerState.currentPage - 1) }
                            }
                        },
                        enabled = pagerState.currentPage > 0,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, palette.hairline),
                    ) {
                        Text(
                            text = if (isBn) "আগের ধাপ" else "Previous",
                            fontSize = theme.sp(14.5f),
                        )
                    }
                }

                val isLastStep = pagerState.currentPage >= steps.lastIndex
                Button(
                    onClick = {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        if (!isLastStep) {
                            scope.launch { pagerState.animateScrollToPage(pagerState.currentPage + 1) }
                        } else {
                            completedIds = progressStore.markCompleted(lesson.id)
                            activeLesson = null
                        }
                    },
                    modifier = Modifier.weight(1.4f),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = palette.onSurface,
                        contentColor = palette.surface,
                    ),
                ) {
                    Text(
                        text = when {
                            !isLastStep && isBn -> "পরবর্তী ধাপ"
                            !isLastStep -> "Next Step"
                            isBn -> "পাঠ সম্পন্ন করুন"
                            else -> "Complete Lesson"
                        },
                        fontSize = theme.sp(14.5f),
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }
        return
    }

    // 3. Curriculum Hub View
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Text(
            text = strings.learnTitle,
            color = palette.onSurface,
            fontSize = theme.sp(22f),
            fontWeight = FontWeight.Bold,
        )

        when {
            loadError -> {
                SculptedCard(cornerRadius = 22.dp, contentPadding = 18.dp) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = if (isBn) "পাঠ লোড করা যায়নি।" else "Could not load curriculum.",
                            color = palette.onSurface,
                            fontSize = theme.sp(15f),
                            fontWeight = FontWeight.SemiBold,
                        )
                        Button(onClick = { reloadKey++ }) {
                            Text(if (isBn) "আবার চেষ্টা করুন" else "Retry")
                        }
                    }
                }
            }
            curriculum == null -> {
                LinearProgressIndicator(
                    modifier = Modifier.fillMaxWidth(),
                    color = palette.brandPine,
                    trackColor = palette.surfaceRecessed,
                )
            }
            else -> {
                val data = curriculum!!
                val totalLessons = data.units.sumOf { it.lessons.size }
                val doneCount = data.units.sumOf { u -> u.lessons.count { it.id in completedIds } }

                // Hero Progress Card (Deep Pine gradient + luminous corner glow)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(palette.heroTop, palette.heroBottom),
                            ),
                        )
                        .border(
                            BorderStroke(1.dp, Color.White.copy(alpha = 0.14f)),
                            shape = RoundedCornerShape(24.dp),
                        ),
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
                                    center = Offset(900f, 60f),
                                    radius = 550f,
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
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color.White.copy(alpha = 0.14f))
                                    .padding(horizontal = 10.dp, vertical = 4.dp),
                            ) {
                                Text(
                                    text = if (isBn) "হানাফি (ডিফল্ট)" else "Hanafi (Default)",
                                    color = palette.primary,
                                    fontSize = theme.sp(12.5f),
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                            Text(
                                text = if (isBn) "${toBnDigits(doneCount)} / ${toBnDigits(totalLessons)} সম্পন্ন" else "$doneCount of $totalLessons done",
                                color = Color.White,
                                fontSize = theme.sp(13.5f),
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                        LinearProgressIndicator(
                            progress = { if (totalLessons == 0) 0f else doneCount / totalLessons.toFloat() },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(7.dp)
                                .clip(CircleShape),
                            color = palette.primary,
                            trackColor = Color.White.copy(alpha = 0.18f),
                        )
                        if (!data.scholarVerified) {
                            Text(
                                text = if (isBn) {
                                    "১১টি সূরা, আয়াতুল কুরসি ও ১৯টি জরুরি দোয়া যুক্ত হয়েছে। ইউনিট ১–২ এর বিস্তারিত ধাপসমূহ প্রস্তুত হচ্ছে।"
                                } else {
                                    "11 Surahs, Ayatul Kursi & 19 Salah/Wudu duas included. Detailed guides for Units 1–2 are being prepared."
                                },
                                color = Color.White.copy(alpha = 0.80f),
                                fontSize = theme.sp(12.5f),
                                lineHeight = theme.sp(18f),
                            )
                        }
                        val nextLesson = data.units.flatMap { it.lessons }
                            .firstOrNull { it.id !in completedIds }
                            ?: data.units.firstOrNull()?.lessons?.firstOrNull()
                        if (nextLesson != null) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(Color.White.copy(alpha = 0.14f))
                                    .tactileClickable {
                                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        activeLesson = nextLesson
                                    }
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(
                                    text = if (isBn) {
                                        "চালিয়ে যান: ${nextLesson.titleBn}"
                                    } else {
                                        "Continue: ${nextLesson.titleEn}"
                                    },
                                    color = Color.White,
                                    fontSize = theme.sp(14f),
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.weight(1f),
                                )
                                Icon(
                                    imageVector = Icons.Rounded.ChevronRight,
                                    contentDescription = null,
                                    tint = palette.primary,
                                )
                            }
                        }
                    }
                }

                // 3 Curriculum Units + Unit Quiz Row
                data.units.forEach { unit ->
                    SculptedCard(cornerRadius = 24.dp, contentPadding = 16.dp) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = if (isBn) "ইউনিট ${toBnDigits(unit.number)}" else "Unit ${unit.number}",
                                    color = palette.brandPine,
                                    fontSize = theme.sp(12.5f),
                                    fontWeight = FontWeight.Bold,
                                )
                                Text(
                                    text = if (isBn) unit.titleBn else unit.titleEn,
                                    color = palette.onSurface,
                                    fontSize = theme.sp(17.5f),
                                    fontWeight = FontWeight.Bold,
                                )
                                Text(
                                    text = if (isBn) unit.subtitleBn else unit.subtitleEn,
                                    color = palette.mutedText,
                                    fontSize = theme.sp(13f),
                                )
                            }

                            unit.lessons.forEachIndexed { idx, item ->
                                if (idx > 0) {
                                    HorizontalDivider(thickness = 1.dp, color = palette.hairline)
                                }
                                val isDone = item.id in completedIds
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(14.dp))
                                        .tactileClickable {
                                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            activeLesson = item
                                        }
                                        .padding(vertical = 8.dp, horizontal = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    Box(
                                        modifier = Modifier.size(44.dp),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Image(
                                            painter = painterResource(id = lessonIconRes(item.id)),
                                            contentDescription = null,
                                            contentScale = ContentScale.Fit,
                                            modifier = Modifier.size(42.dp),
                                        )
                                        if (isDone) {
                                            Box(
                                                modifier = Modifier
                                                    .align(Alignment.BottomEnd)
                                                    .size(16.dp)
                                                    .clip(CircleShape)
                                                    .background(palette.brandPine),
                                                contentAlignment = Alignment.Center,
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Check,
                                                    contentDescription = null,
                                                    tint = palette.onBrandPine,
                                                    modifier = Modifier.size(11.dp),
                                                )
                                            }
                                        }
                                    }
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(3.dp),
                                    ) {
                                        Text(
                                            text = if (isBn) item.titleBn else item.titleEn,
                                            color = palette.onSurface,
                                            fontSize = theme.sp(15f),
                                            fontWeight = FontWeight.SemiBold,
                                        )
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Schedule,
                                                contentDescription = null,
                                                tint = palette.mutedText,
                                                modifier = Modifier.size(13.dp),
                                            )
                                            Text(
                                                text = formatLessonMeta(item, isBn),
                                                color = palette.mutedText,
                                                fontSize = theme.sp(12.5f),
                                            )
                                        }
                                    }
                                    Icon(
                                        imageVector = Icons.Rounded.ChevronRight,
                                        contentDescription = null,
                                        tint = palette.mutedText,
                                    )
                                }
                            }

                            if (unit.quiz.isNotEmpty()) {
                                HorizontalDivider(thickness = 1.dp, color = palette.hairline)
                                val quizDone = unit.id in completedQuizUnits
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(14.dp))
                                        .tactileClickable {
                                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            activeQuizUnit = unit
                                        }
                                        .padding(vertical = 8.dp, horizontal = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    Box(
                                        modifier = Modifier.size(44.dp),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Image(
                                            painter = painterResource(id = R.drawable.quiz_mastery_clay),
                                            contentDescription = null,
                                            contentScale = ContentScale.Fit,
                                            modifier = Modifier.size(42.dp),
                                        )
                                        if (quizDone) {
                                            Box(
                                                modifier = Modifier
                                                    .align(Alignment.BottomEnd)
                                                    .size(16.dp)
                                                    .clip(CircleShape)
                                                    .background(palette.brandPine),
                                                contentAlignment = Alignment.Center,
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Check,
                                                    contentDescription = null,
                                                    tint = Color.White,
                                                    modifier = Modifier.size(11.dp),
                                                )
                                            }
                                        }
                                    }
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(2.dp),
                                    ) {
                                        Text(
                                            text = if (isBn) "ইউনিট ${toBnDigits(unit.number)} অনুশীলন কুইজ" else "Unit ${unit.number} Mastery Quiz",
                                            color = palette.brandPine,
                                            fontSize = theme.sp(15f),
                                            fontWeight = FontWeight.Bold,
                                        )
                                        Text(
                                            text = if (isBn) "${toBnDigits(unit.quiz.size)}টি প্রশ্ন" else "${unit.quiz.size} questions",
                                            color = palette.mutedText,
                                            fontSize = theme.sp(12.5f),
                                        )
                                    }
                                    Icon(
                                        imageVector = Icons.Rounded.ChevronRight,
                                        contentDescription = null,
                                        tint = palette.brandPine,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(6.dp))
    }
}

@Composable
private fun UnitQuizPlayer(
    unit: SalahUnit,
    isBn: Boolean,
    onBack: () -> Unit,
    onComplete: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val theme = LocalMuqimeTheme.current
    val palette = theme.palette
    val haptics = LocalHapticFeedback.current
    val questions = unit.quiz

    var qIdx by remember { mutableIntStateOf(0) }
    var selectedOption by remember { mutableStateOf<Int?>(null) }
    val q = questions[qIdx]

    BackHandler(enabled = true) {
        if (qIdx > 0) {
            qIdx--
            selectedOption = null
        } else {
            onBack()
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = if (isBn) "ফিরে যান" else "Back",
                    tint = palette.onSurface,
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (isBn) "ইউনিট ${toBnDigits(unit.number)} কুইজ" else "Unit ${unit.number} Quiz",
                    color = palette.onSurface,
                    fontSize = theme.sp(18f),
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = if (isBn) {
                        "প্রশ্ন ${toBnDigits(qIdx + 1)} / ${toBnDigits(questions.size)}"
                    } else {
                        "Question ${qIdx + 1} of ${questions.size}"
                    },
                    color = palette.mutedText,
                    fontSize = theme.sp(13f),
                )
            }
        }

        LinearProgressIndicator(
            progress = { (qIdx + 1f) / questions.size.toFloat() },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(CircleShape),
            color = palette.brandPine,
            trackColor = palette.surfaceRecessed,
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            SculptedCard(cornerRadius = 24.dp, contentPadding = 18.dp) {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Text(
                        text = if (isBn) q.questionBn else q.questionEn,
                        color = palette.onSurface,
                        fontSize = theme.sp(17f),
                        fontWeight = FontWeight.Bold,
                        lineHeight = theme.sp(25f),
                    )
                    val opts = if (isBn) q.optionsBn else q.optionsEn
                    opts.forEachIndexed { idx, optText ->
                        val isPicked = selectedOption == idx
                        val isCorrect = idx == q.correctIndex
                        val bg = when {
                            selectedOption == null -> palette.surfaceRecessed
                            isPicked && isCorrect -> palette.navIndicator
                            isPicked && !isCorrect -> palette.destructiveBg
                            isCorrect -> palette.navIndicator.copy(alpha = 0.6f)
                            else -> palette.surfaceRecessed
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(bg)
                                .tactileClickable {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    selectedOption = idx
                                }
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                        ) {
                            Text(
                                text = optText,
                                color = palette.onSurface,
                                fontSize = theme.sp(14.5f),
                                fontWeight = if (isPicked) FontWeight.Bold else FontWeight.Medium,
                            )
                        }
                    }

                    if (selectedOption != null) {
                        Text(
                            text = if (isBn) q.explanationBn else q.explanationEn,
                            color = palette.secondaryText,
                            fontSize = theme.sp(13.5f),
                            lineHeight = theme.sp(20f),
                        )
                    }
                }
            }
        }

        val isLast = qIdx >= questions.lastIndex
        Button(
            onClick = {
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                if (!isLast) {
                    qIdx++
                    selectedOption = null
                } else {
                    onComplete()
                }
            },
            enabled = selectedOption != null,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = palette.onSurface,
                contentColor = palette.surface,
            ),
        ) {
            Text(
                text = when {
                    !isLast && isBn -> "পরবর্তী প্রশ্ন"
                    !isLast -> "Next Question"
                    isBn -> "কুইজ সম্পন্ন করুন"
                    else -> "Finish Quiz"
                },
                fontSize = theme.sp(15f),
                fontWeight = FontWeight.Bold,
            )
        }
    }
}

private val bnDigitsMap = charArrayOf('০', '১', '২', '৩', '৪', '৫', '৬', '৭', '৮', '৯')

private fun toBnDigits(value: Int): String = toBnDigits(value.toString())

private fun toBnDigits(raw: String): String = buildString(raw.length) {
    for (ch in raw) {
        if (ch in '0'..'9') append(bnDigitsMap[ch - '0']) else append(ch)
    }
}

private fun formatLessonMeta(lesson: SalahLesson, isBn: Boolean): String {
    val dur = if (isBn) "${toBnDigits(lesson.durationMin)} মিনিট" else "${lesson.durationMin} min"
    val surahSteps = lesson.steps.count { it.ayahs.isNotEmpty() }
    val totalAyahs = lesson.steps.sumOf { it.ayahs.size }
    val totalDuas = lesson.steps.sumOf { it.duas.size }
    val detail = when {
        surahSteps > 1 -> if (isBn) "${toBnDigits(surahSteps)}টি সূরা" else "$surahSteps surahs"
        surahSteps == 1 && totalDuas > 0 -> if (isBn) "আয়াতুল কুরসি ও ${toBnDigits(totalDuas)}টি যিকির" else "Ayatul Kursi & $totalDuas adhkar"
        surahSteps == 1 && totalAyahs > 0 -> if (isBn) "${toBnDigits(totalAyahs)} আয়াত" else "$totalAyahs ayahs"
        totalDuas > 0 -> if (isBn) "${toBnDigits(totalDuas)}টি দোয়া" else "$totalDuas duas"
        lesson.steps.size > 1 -> if (isBn) "${toBnDigits(lesson.steps.size)}টি ধাপ" else "${lesson.steps.size} steps"
        else -> null
    }
    return if (detail != null) "$dur · $detail" else dur
}

private fun lessonIconRes(lessonId: String): Int = when (lessonId) {
    "1.1" -> R.drawable.learn_1_1_conditions
    "1.2" -> R.drawable.learn_1_2_wudu_steps
    "1.3" -> R.drawable.learn_1_3_wudu_nullifiers
    "2.1" -> R.drawable.learn_2_1_postures
    "2.2" -> R.drawable.learn_2_2_fajr_2rakah
    "2.3" -> R.drawable.learn_2_3_maghrib_3rakah
    "2.4" -> R.drawable.learn_2_4_four_rakah
    "2.5" -> R.drawable.learn_2_5_mistakes
    "3.1" -> R.drawable.learn_3_1_adhkar
    "3.2" -> R.drawable.learn_3_2_fatihah
    "3.3" -> R.drawable.learn_3_3_short_surahs
    "3.4" -> R.drawable.learn_3_4_closing
    "3.5" -> R.drawable.recitation_audio_unit_clay
    "3.6" -> R.drawable.jummah_minbar_clay
    else -> R.drawable.wudu_hero_clay
}
