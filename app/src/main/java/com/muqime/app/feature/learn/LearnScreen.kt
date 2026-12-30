package com.muqime.app.feature.learn

import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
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
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CheckCircleOutline
import androidx.compose.material.icons.rounded.Checkroom
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.PanTool
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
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
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.muqime.app.R
import com.muqime.app.core.designsystem.AppLanguage
import com.muqime.app.core.designsystem.LearnerGender
import com.muqime.app.core.designsystem.LocalMuqimeStrings
import com.muqime.app.core.designsystem.LocalMuqimeTheme
import com.muqime.app.core.designsystem.MuqimeActionButtonRow
import com.muqime.app.core.designsystem.MuqimeButtonContentPadding
import com.muqime.app.core.designsystem.MuqimeMotion
import com.muqime.app.core.designsystem.MuqimePillBadge
import com.muqime.app.core.designsystem.MuqimeRadius
import com.muqime.app.core.designsystem.banglaStyle
import com.muqime.app.core.designsystem.banglaTabularStyle
import com.muqime.app.core.designsystem.tactileClickable
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

enum class LearnCategory(val labelBn: String, val labelEn: String) {
    ALL("সব কোর্স", "All Courses"),
    WUDU("ওযু ও পবিত্রতা", "Wudu"),
    SALAH("নামাজের নিয়ম", "Salah"),
    SURAH("সূরা লাইব্রেরি", "Surahs"),
    DUA("দোয়া ও তাসবিহ", "Duas"),
}

private data class SurahIndexEntry(
    val lessonId: String,
    val stepIndex: Int,
    val step: SalahStep,
    val badgeNum: String,
)

private data class DuaSectionGroup(
    val titleBn: String,
    val titleEn: String,
    val lessonId: String,
    val entries: List<Pair<Int, SalahStep>>,
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LearnHubScreen(
    curriculum: SalahCurriculum?,
    selectedCategory: LearnCategory,
    onSelectCategory: (LearnCategory) -> Unit,
    listStates: Map<LearnCategory, LazyListState>,
    progressVersion: Int,
    onOpenLesson: (lessonId: String, stepIndex: Int) -> Unit,
    onOpenQuiz: (unitId: String) -> Unit,
    modifier: Modifier = Modifier,
    learnerGender: LearnerGender = LearnerGender.MEN,
    onChangeLearnerGender: (LearnerGender) -> Unit = {},
    onOpenDailyDuaHub: (() -> Unit)? = null,
    standaloneTitle: String? = null,
    onBack: (() -> Unit)? = null,
) {
    val context = LocalContext.current
    val theme = LocalMuqimeTheme.current
    val strings = LocalMuqimeStrings.current
    val palette = theme.palette
    val haptics = LocalHapticFeedback.current
    val isBn = strings.lang == AppLanguage.BN

    val progressStore = remember(context) { LearnProgressStore(context) }
    val completedIds = remember(progressVersion) { progressStore.completedLessonIds() }
    val completedQuizUnits = remember(progressVersion) { progressStore.completedQuizUnitIds() }
    val memorizedAyahs = remember(progressVersion) { progressStore.memorizedAyahKeys() }

    var fallbackCurriculum by remember(curriculum) { mutableStateOf(curriculum) }
    var loadError by remember { mutableStateOf(false) }
    var reloadKey by remember { mutableIntStateOf(0) }

    LaunchedEffect(curriculum, reloadKey) {
        if (curriculum != null) {
            fallbackCurriculum = curriculum
            loadError = false
        } else {
            loadError = false
            runCatching { SalahContentRepository.loadFromAssets(context) }
                .onSuccess { fallbackCurriculum = it }
                .onFailure { loadError = true }
        }
    }

    val loadedCurriculum = curriculum ?: fallbackCurriculum

    val activeListState = listStates[selectedCategory] ?: rememberLazyListState()

    Column(
        modifier = modifier.fillMaxSize(),
    ) {
        // Sticky Header: Back header when standalone, OR wrapped FlowRow (all 5 category pills always visible!)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(palette.surface)
                .padding(top = 12.dp, bottom = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = if (onBack != null) 8.dp else 20.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                if (onBack != null) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.size(48.dp),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = if (isBn) "ফিরে যান" else "Back",
                            tint = palette.onSurface,
                        )
                    }
                }
                Text(
                    text = standaloneTitle ?: strings.learnTitle,
                    style = banglaStyle(
                        TextStyle(
                            color = palette.onSurface,
                            fontSize = theme.sp(22f),
                            fontWeight = FontWeight.Bold,
                        ),
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                if (onBack == null || selectedCategory == LearnCategory.WUDU || selectedCategory == LearnCategory.SALAH) {
                    CompactGenderTogglePill(
                        selected = learnerGender,
                        isBn = isBn,
                        onSelect = { next ->
                            if (next != learnerGender) {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onChangeLearnerGender(next)
                            }
                        },
                    )
                }
            }

            if (onBack == null) {
                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(
                        items = LearnCategory.entries,
                        key = { it.name },
                        contentType = { "learn_cat_chip" },
                    ) { cat ->
                        val selected = cat == selectedCategory
                        Box(
                            modifier = Modifier
                                .heightIn(min = 44.dp)
                                .clip(RoundedCornerShape(MuqimeRadius.pill))
                                .background(if (selected) palette.brandPine else palette.surfaceRecessed)
                                .clickable(role = Role.Tab) {
                                    if (!selected) {
                                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onSelectCategory(cat)
                                    }
                                }
                                .padding(horizontal = 16.dp, vertical = 10.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = if (isBn) cat.labelBn else cat.labelEn,
                                style = banglaStyle(
                                    TextStyle(
                                        color = if (selected) palette.onBrandPine else palette.secondaryText,
                                        fontSize = theme.sp(14f),
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    ),
                                ),
                            )
                        }
                    }
                }
            }
        }

        HorizontalDivider(thickness = 1.dp, color = palette.hairline)

        when {
            loadError -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.error_state_clay),
                            contentDescription = null,
                            modifier = Modifier.size(64.dp),
                        )
                        Text(
                            text = if (isBn) "পাঠ লোড করা যায়নি।" else "Could not load curriculum.",
                            style = banglaStyle(
                                TextStyle(
                                    color = palette.onSurface,
                                    fontSize = theme.sp(15.5f),
                                    fontWeight = FontWeight.SemiBold,
                                ),
                            ),
                        )
                        Button(onClick = { reloadKey++ }) {
                            Text(if (isBn) "আবার চেষ্টা করুন" else "Retry")
                        }
                    }
                }
            }

            loadedCurriculum == null -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(120.dp)
                            .clip(RoundedCornerShape(22.dp))
                            .background(palette.surfaceRecessed),
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(220.dp)
                            .clip(RoundedCornerShape(22.dp))
                            .background(palette.surfaceCard),
                    )
                }
            }

            else -> {
                val data = loadedCurriculum
                val allLessons = remember(data) { data.units.flatMap { it.lessons } }
                val totalLessons = allLessons.size
                val doneCount = allLessons.count { it.id in completedIds }
                val nextLesson = allLessons.firstOrNull { it.id !in completedIds } ?: allLessons.firstOrNull()

                val surahEntries = remember(data) { extractSurahIndex(data) }
                val duaGroups = remember(data) { extractDuaGroups(data) }

                LazyColumn(
                    state = activeListState,
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    // Compact Hero Progress Card shown in ALL course view
                    if (selectedCategory == LearnCategory.ALL) {
                        item(key = "learn_progress_hero") {
                            Column {
                                LearnHeroProgressCard(
                                    doneCount = doneCount,
                                    totalLessons = totalLessons,
                                    nextLesson = nextLesson,
                                    isBn = isBn,
                                    onContinue = { id ->
                                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onOpenLesson(id, 0)
                                    },
                                )
                                Spacer(Modifier.height(10.dp))
                            }
                        }
                    }

                    when (selectedCategory) {
                        LearnCategory.ALL -> {
                            data.units.forEachIndexed { uIdx, unit ->
                                unitCurriculumItems(
                                    unit = unit,
                                    completedIds = completedIds,
                                    quizDone = unit.id in completedQuizUnits,
                                    isBn = isBn,
                                    showUnitHeader = true,
                                    onOpenLesson = { lessonId ->
                                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onOpenLesson(lessonId, 0)
                                    },
                                    onOpenQuiz = {
                                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onOpenQuiz(unit.id)
                                    },
                                )
                                if (uIdx < data.units.lastIndex) {
                                    item(key = "${unit.id}_gap") {
                                        Spacer(Modifier.height(22.dp))
                                    }
                                }
                            }
                        }

                        LearnCategory.WUDU -> {
                            val unit1 = data.units.firstOrNull { it.number == 1 }
                            if (unit1 != null) {
                                item(key = "wudu_banner") {
                                    Column {
                                        CategoryFocusBanner(
                                            iconRes = R.drawable.wudu_hero_clay,
                                            title = if (isBn) unit1.titleBn else unit1.titleEn,
                                            subtitle = if (isBn) unit1.subtitleBn else unit1.subtitleEn,
                                            done = unit1.lessons.count { it.id in completedIds },
                                            total = unit1.lessons.size,
                                            isBn = isBn,
                                        )
                                        Spacer(Modifier.height(10.dp))
                                    }
                                }
                                unitCurriculumItems(
                                    unit = unit1,
                                    completedIds = completedIds,
                                    quizDone = unit1.id in completedQuizUnits,
                                    isBn = isBn,
                                    showUnitHeader = false,
                                    onOpenLesson = { lessonId ->
                                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onOpenLesson(lessonId, 0)
                                    },
                                    onOpenQuiz = {
                                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onOpenQuiz(unit1.id)
                                    },
                                )
                            }
                        }

                        LearnCategory.SALAH -> {
                            val prayerUnits = data.units.filter { it.number in setOf(2, 4, 5, 6, 7) }
                            if (prayerUnits.isNotEmpty()) {
                                val prayerLessons = prayerUnits.flatMap { it.lessons }
                                item(key = "salah_banner") {
                                    Column {
                                        CategoryFocusBanner(
                                            iconRes = R.drawable.fard_salah_unit_clay,
                                            title = if (isBn) "নামাজের সম্পূর্ণ নিয়ম, মাসআলা ও আযান" else "Complete Salah, Masa'il & Adhan",
                                            subtitle = if (isBn) {
                                                "ফরজ, সুন্নত, বিতর, জানাজা, জামাত-কাজা-সাহু-সফর এবং আযান ও ইকামত"
                                            } else {
                                                "Fard, Sunnah, Witr, Janazah, Jama'at/Qada/Sahw/Travel Masa'il & Adhan-Iqamah"
                                            },
                                            done = prayerLessons.count { it.id in completedIds },
                                            total = prayerLessons.size,
                                            isBn = isBn,
                                        )
                                        Spacer(Modifier.height(10.dp))
                                    }
                                }
                                prayerUnits.forEachIndexed { idx, pUnit ->
                                    unitCurriculumItems(
                                        unit = pUnit,
                                        completedIds = completedIds,
                                        quizDone = pUnit.id in completedQuizUnits,
                                        isBn = isBn,
                                        showUnitHeader = true,
                                        onOpenLesson = { lessonId ->
                                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            onOpenLesson(lessonId, 0)
                                        },
                                        onOpenQuiz = {
                                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            onOpenQuiz(pUnit.id)
                                        },
                                    )
                                    if (idx < prayerUnits.lastIndex) {
                                        item(key = "${pUnit.id}_salah_gap") {
                                            Spacer(Modifier.height(22.dp))
                                        }
                                    }
                                }
                            }
                        }

                        LearnCategory.SURAH -> {
                            item(key = "surah_library_banner") {
                                Column {
                                    CategoryFocusBanner(
                                        iconRes = R.drawable.surah_library_mushaf_clay,
                                        title = if (isBn) "সূরা ও তিলাওয়াত লাইব্রেরি" else "Surah & Recitation Library",
                                        subtitle = if (isBn) {
                                            "বাংলাদেশ হাফেজি (ইন্দো-পাক) ও উসমানি স্ক্রিপ্ট, অফলাইন অডিও ও হিফজ মোড"
                                        } else {
                                            "Indo-Pak & Uthmani Mushaf, Sheikh Al-Husary offline audio & Hifz mode"
                                        },
                                        done = surahEntries.count { e ->
                                            e.step.ayahs.isNotEmpty() && e.step.ayahs.all { "${e.step.id}:${it.number}" in memorizedAyahs }
                                        },
                                        total = surahEntries.size,
                                        isBn = isBn,
                                        unitWordBn = "মুখস্থ",
                                        unitWordEn = "memorized",
                                    )
                                    Spacer(Modifier.height(10.dp))
                                }
                            }

                            itemsIndexed(
                                surahEntries,
                                key = { _, e -> "surah_${e.lessonId}_${e.stepIndex}" },
                                contentType = { _, _ -> "surah_index" },
                            ) { idx, entry ->
                                val ayahCount = entry.step.ayahs.size
                                val memCount = entry.step.ayahs.count { "${entry.step.id}:${it.number}" in memorizedAyahs }
                                val allMem = ayahCount > 0 && memCount == ayahCount
                                Column(modifier = Modifier.fillMaxWidth()) {
                                    if (idx > 0) {
                                        HorizontalDivider(thickness = 1.dp, color = palette.hairline)
                                    }
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable {
                                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                onOpenLesson(entry.lessonId, entry.stepIndex)
                                            }
                                            .padding(vertical = 13.dp, horizontal = 2.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(40.dp)
                                                .clip(RoundedCornerShape(12.dp))
                                                .background(
                                                    if (allMem) palette.brandPine else palette.surfaceRecessed,
                                                ),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            if (allMem) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Check,
                                                    contentDescription = null,
                                                    tint = palette.onBrandPine,
                                                    modifier = Modifier.size(20.dp),
                                                )
                                            } else {
                                                Text(
                                                    text = if (isBn) toBnDigits(entry.badgeNum) else entry.badgeNum,
                                                    style = banglaTabularStyle(
                                                        TextStyle(
                                                            color = palette.brandPine,
                                                            fontSize = theme.sp(14f),
                                                            fontWeight = FontWeight.Bold,
                                                        ),
                                                    ),
                                                )
                                            }
                                        }

                                        Column(
                                            modifier = Modifier.weight(1f),
                                            verticalArrangement = Arrangement.spacedBy(2.dp),
                                        ) {
                                            Text(
                                                text = if (isBn) entry.step.headingBn else entry.step.headingEn,
                                                style = banglaStyle(
                                                    TextStyle(
                                                        color = palette.onSurface,
                                                        fontSize = theme.sp(15.5f),
                                                        fontWeight = FontWeight.SemiBold,
                                                    ),
                                                ),
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                            val meta = if (isBn) {
                                                "${toBnDigits(ayahCount)} আয়াত · অডিও ও হিফজ" +
                                                    if (memCount > 0) " · ${toBnDigits(memCount)}/${toBnDigits(ayahCount)} মুখস্থ" else ""
                                            } else {
                                                "$ayahCount ayahs · Audio & Hifz" +
                                                    if (memCount > 0) " · $memCount/$ayahCount memorized" else ""
                                            }
                                            Text(
                                                text = meta,
                                                style = banglaTabularStyle(
                                                    TextStyle(
                                                        color = palette.mutedText,
                                                        fontSize = theme.sp(14f),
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
                                        )
                                    }
                                }
                            }
                        }

                        LearnCategory.DUA -> {
                            if (onOpenDailyDuaHub != null) {
                                item(key = "daily_dua_treasury_entry") {
                                    Surface(
                                        onClick = {
                                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            onOpenDailyDuaHub()
                                        },
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(18.dp),
                                        color = Color(0xFF123524),
                                        border = BorderStroke(1.dp, Color(0x33A8EA3B)),
                                        shadowElevation = 0.dp,
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 16.dp, vertical = 14.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                                        ) {
                                            Image(
                                                painter = painterResource(id = R.drawable.learn_3_6_daily_duas_clay),
                                                contentDescription = null,
                                                contentScale = ContentScale.Fit,
                                                modifier = Modifier.size(46.dp),
                                            )
                                            Column(
                                                modifier = Modifier.weight(1f),
                                                verticalArrangement = Arrangement.spacedBy(2.dp),
                                            ) {
                                                Text(
                                                    text = if (isBn) "দৈনন্দিন দোয়া ও জিকিরের ভান্ডার" else "Daily Life Dua & Dhikr Treasury",
                                                    style = banglaStyle(
                                                        TextStyle(
                                                            color = Color.White,
                                                            fontSize = theme.sp(15.5f),
                                                            fontWeight = FontWeight.Bold,
                                                        ),
                                                    ),
                                                )
                                                Text(
                                                    text = if (isBn) {
                                                        "সকাল-সন্ধ্যা, ঘুম, খাওয়া, সফর, বিপদ ও অসুস্থতা · ৬৪টি সহীহ দোয়া + মুখস্থ ট্রেনার"
                                                    } else {
                                                        "Morning/Evening, Routine, Travel, Distress & Healing · 64 Sahih Duas + Trainer"
                                                    },
                                                    style = banglaStyle(
                                                        TextStyle(
                                                            color = Color(0xFFD5E6DA),
                                                            fontSize = theme.sp(14f),
                                                        ),
                                                    ),
                                                )
                                            }
                                            Icon(
                                                imageVector = Icons.Rounded.ChevronRight,
                                                contentDescription = null,
                                                tint = Color(0xFFA8EA3B),
                                            )
                                        }
                                    }
                                }
                            }

                            item(key = "dua_library_banner") {
                                Column {
                                    CategoryFocusBanner(
                                        iconRes = R.drawable.learn_3_5_post_salah_clay,
                                        title = if (isBn) "জরুরি দোয়া ও তাসবিহ" else "Essential Duas & Adhkar",
                                        subtitle = if (isBn) {
                                            "নামাজ, সালামের পরের যিকির, ওযু, আযান ও মসজিদের সহীহ দোয়া"
                                        } else {
                                            "Organized by moment: Salah, Post-Salah Adhkar, Wudu, Adhan & Mosque"
                                        },
                                        done = duaGroups.sumOf { g ->
                                            g.entries.sumOf { (_, st) ->
                                                st.duas.count { "dua:${st.id}:${it.id}" in memorizedAyahs }
                                            }
                                        },
                                        total = duaGroups.sumOf { g -> g.entries.sumOf { it.second.duas.size } },
                                        isBn = isBn,
                                        unitWordBn = "মুখস্থ",
                                        unitWordEn = "memorized",
                                    )
                                    Spacer(Modifier.height(10.dp))
                                }
                            }

                            items(
                                duaGroups,
                                key = { "dua_grp_${it.lessonId}" },
                                contentType = { "dua_group" },
                            ) { group ->
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 6.dp, bottom = 8.dp),
                                ) {
                                    Text(
                                        text = if (isBn) group.titleBn else group.titleEn,
                                        style = banglaStyle(
                                            TextStyle(
                                                color = palette.brandPine,
                                                fontSize = theme.sp(14f),
                                                fontWeight = FontWeight.Bold,
                                            ),
                                        ),
                                        modifier = Modifier.padding(bottom = 4.dp),
                                    )
                                    group.entries.forEachIndexed { idx, (stepIdx, st) ->
                                        if (idx > 0) {
                                            HorizontalDivider(thickness = 1.dp, color = palette.hairline)
                                        }
                                        val duaCount = st.duas.size
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .heightIn(min = 58.dp)
                                                .clickable {
                                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                    onOpenLesson(group.lessonId, stepIdx)
                                                }
                                                .padding(vertical = 12.dp, horizontal = 2.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        ) {
                                            Column(
                                                modifier = Modifier.weight(1f),
                                                verticalArrangement = Arrangement.spacedBy(3.dp),
                                            ) {
                                                Text(
                                                    text = if (isBn) st.headingBn else st.headingEn,
                                                    style = banglaStyle(
                                                        TextStyle(
                                                            color = palette.onSurface,
                                                            fontSize = theme.sp(16f),
                                                            fontWeight = FontWeight.SemiBold,
                                                        ),
                                                    ),
                                                )
                                                Text(
                                                    text = if (isBn) {
                                                        "${toBnDigits(duaCount)}টি দোয়া · আরবি, উচ্চারণ ও অর্থ"
                                                    } else {
                                                        "$duaCount ${if (duaCount == 1) "dua" else "duas"} · Arabic, pronunciation & meaning"
                                                    },
                                                    style = banglaStyle(
                                                        TextStyle(
                                                            color = palette.mutedText,
                                                            fontSize = theme.sp(14f),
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
                                    }
                                    HorizontalDivider(thickness = 1.dp, color = palette.hairline)
                                }
                            }
                        }
                    }

                    item(key = "learn_bottom_spacer") {
                        Spacer(Modifier.height(6.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun LearnHeroProgressCard(
    doneCount: Int,
    totalLessons: Int,
    nextLesson: SalahLesson?,
    isBn: Boolean,
    onContinue: (String) -> Unit,
) {
    val theme = LocalMuqimeTheme.current
    val palette = theme.palette
    val progress = if (totalLessons == 0) 0f else (doneCount / totalLessons.toFloat()).coerceIn(0f, 1f)
    val heroTop = if (theme.isDark) Color(0xFF142D20) else Color(0xFF143C29)
    val heroBottom = if (theme.isDark) Color(0xFF0D1D15) else Color(0xFF0B2418)
    val borderStrokeColor = if (theme.isDark) Color(0x28A8EA3B) else Color(0x22FFFFFF)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(
                brush = Brush.linearGradient(
                    colors = listOf(heroTop, heroBottom),
                    start = Offset.Zero,
                    end = Offset(900f, 450f),
                ),
            )
            .border(1.dp, borderStrokeColor, RoundedCornerShape(22.dp))
            .then(
                if (nextLesson != null) {
                    Modifier.clickable(role = Role.Button) { onContinue(nextLesson.id) }
                } else {
                    Modifier
                },
            ),
    ) {
        // Subtle ambient lime radial glow at top-right (drawRect so gradient fades smoothly with zero hard edge)
        Canvas(modifier = Modifier.matchParentSize()) {
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0x28A8EA3B),
                        Color.Transparent,
                    ),
                    center = Offset(size.width * 0.88f, size.height * 0.20f),
                    radius = size.width * 0.65f,
                ),
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(Color(0x22FFFFFF))
                        .border(0.75.dp, Color(0x24FFFFFF), RoundedCornerShape(999.dp))
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                ) {
                    Text(
                        text = if (isBn) "হানাফি (ডিফল্ট)" else "Hanafi (Default)",
                        style = banglaStyle(
                            TextStyle(
                                color = Color(0xFFD9F7B0),
                                fontSize = theme.chromeSp(13.5f, minFloorSp = 13f),
                                fontWeight = FontWeight.Bold,
                            ),
                        ),
                    )
                }
                Text(
                    text = if (isBn) {
                        "${toBnDigits(doneCount)} / ${toBnDigits(totalLessons)} সম্পন্ন"
                    } else {
                        "$doneCount / $totalLessons done"
                    },
                    style = banglaTabularStyle(
                        TextStyle(
                            color = Color(0xFFA8EA3B),
                            fontSize = theme.chromeSp(13.5f, minFloorSp = 13f),
                            fontWeight = FontWeight.Bold,
                        ),
                    ),
                )
            }

            if (nextLesson != null) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        Text(
                            text = if (isBn) "চালিয়ে যান · পরবর্তী পাঠ" else "Continue · Next Lesson",
                            style = banglaStyle(
                                TextStyle(
                                    color = Color(0xB8E6F2EB),
                                    fontSize = theme.chromeSp(13f, minFloorSp = 13f),
                                    fontWeight = FontWeight.Medium,
                                ),
                            ),
                        )
                        Text(
                            text = if (isBn) nextLesson.titleBn else nextLesson.titleEn,
                            style = banglaStyle(
                                TextStyle(
                                    color = Color.White,
                                    fontSize = theme.sp(16.5f),
                                    fontWeight = FontWeight.Bold,
                                    lineHeight = theme.sp(22f),
                                ),
                            ),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    // Tactile Vibrant Lime circular Play/Resume CTA
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFA8EA3B)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PlayArrow,
                            contentDescription = if (isBn) "শুরু করুন" else "Continue",
                            tint = Color(0xFF0E291B),
                            modifier = Modifier.size(22.dp),
                        )
                    }
                }
            }

            // Sleek luminous lime progress track
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .clip(CircleShape),
                color = Color(0xFFA8EA3B),
                trackColor = Color(0x26FFFFFF),
                drawStopIndicator = {},
            )
        }
    }
}

@Composable
private fun CategoryFocusBanner(
    @DrawableRes iconRes: Int,
    title: String,
    subtitle: String,
    done: Int,
    total: Int,
    isBn: Boolean,
    unitWordBn: String = "সম্পন্ন",
    unitWordEn: String = "done",
) {
    val theme = LocalMuqimeTheme.current
    val palette = theme.palette

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 2.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Image(
                painter = painterResource(id = iconRes),
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier.size(56.dp),
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = title,
                    style = banglaStyle(
                        TextStyle(
                            color = palette.onSurface,
                            fontSize = theme.sp(18.5f),
                            fontWeight = FontWeight.Bold,
                        ),
                    ),
                )
                Text(
                    text = subtitle,
                    style = banglaStyle(
                        TextStyle(
                            color = palette.mutedText,
                            fontSize = theme.sp(14f),
                            lineHeight = theme.sp(21f),
                        ),
                    ),
                )
                Text(
                    text = if (isBn) {
                        "${toBnDigits(done)} / ${toBnDigits(total)} $unitWordBn"
                    } else {
                        "$done / $total $unitWordEn"
                    },
                    style = banglaTabularStyle(
                        TextStyle(
                            color = palette.brandPine,
                            fontSize = theme.sp(14f),
                            fontWeight = FontWeight.Bold,
                        ),
                    ),
                )
            }
        }
        HorizontalDivider(thickness = 1.dp, color = palette.hairline)
    }
}

private fun androidx.compose.foundation.lazy.LazyListScope.unitCurriculumItems(
    unit: SalahUnit,
    completedIds: Set<String>,
    quizDone: Boolean,
    isBn: Boolean,
    onOpenLesson: (String) -> Unit,
    onOpenQuiz: () -> Unit,
    showUnitHeader: Boolean = true,
) {
    val hasQuiz = unit.quiz.isNotEmpty()

    if (showUnitHeader) {
        item(key = "${unit.id}_header", contentType = "unit_chapter_header") {
            val theme = LocalMuqimeTheme.current
            val palette = theme.palette
            val unitDoneCount = unit.lessons.count { it.id in completedIds }
            val unitProgress = if (unit.lessons.isEmpty()) 0f else unitDoneCount / unit.lessons.size.toFloat()
            val style = unitMineralBannerStyle(unit.number, theme.isDark)

            // Sculpted Mineral-Gradient Sanctuary Chapter Banner with ambient spotlight glow behind artwork
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 6.dp, bottom = 10.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .background(
                        brush = Brush.linearGradient(
                            colors = listOf(style.bgStart, style.bgEnd),
                            start = Offset.Zero,
                            end = Offset(900f, 520f),
                        ),
                    )
                    .border(1.dp, style.border, RoundedCornerShape(22.dp)),
            ) {
                // Soft borderless radial spotlight behind the clay illustration (drawRect = zero hard circle edge)
                Canvas(modifier = Modifier.matchParentSize()) {
                    drawRect(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                style.accent.copy(alpha = if (theme.isDark) 0.20f else 0.16f),
                                Color.Transparent,
                            ),
                            center = Offset(size.width * 0.86f, size.height * 0.56f),
                            radius = size.width * 0.55f,
                        ),
                    )
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 15.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    // Tinted Unit Pill + High-Contrast Tabular Progress Badge
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .background(style.accent.copy(alpha = if (theme.isDark) 0.18f else 0.13f))
                                .padding(horizontal = 10.dp, vertical = 4.dp),
                        ) {
                            Text(
                                text = if (isBn) "ইউনিট ০${toBnDigits(unit.number)}" else "UNIT 0${unit.number}",
                                style = banglaTabularStyle(
                                    TextStyle(
                                        color = style.accent,
                                        fontSize = theme.chromeSp(13.5f, minFloorSp = 13f),
                                        fontWeight = FontWeight.Bold,
                                    ),
                                ),
                            )
                        }
                        MuqimePillBadge(
                            text = if (isBn) {
                                "${toBnDigits(unitDoneCount)} / ${toBnDigits(unit.lessons.size)} সম্পন্ন"
                            } else {
                                "$unitDoneCount / ${unit.lessons.size} done"
                            },
                            backgroundColor = if (unitDoneCount >= unit.lessons.size && unit.lessons.isNotEmpty()) {
                                palette.brandPine
                            } else {
                                if (theme.isDark) Color(0x26FFFFFF) else Color(0xCCFFFFFF)
                            },
                            contentColor = if (unitDoneCount >= unit.lessons.size && unit.lessons.isNotEmpty()) {
                                palette.onBrandPine
                            } else {
                                palette.onSurface
                            },
                            cornerRadius = 999.dp,
                            horizontalPadding = 10.dp,
                            verticalPadding = 4.dp,
                            tabular = true,
                        )
                    }

                    // Asymmetric Editorial Heading (Left) + Illuminated 74dp Unboxed Artwork (Right)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Text(
                                text = if (isBn) unit.titleBn else unit.titleEn,
                                style = banglaStyle(
                                    TextStyle(
                                        color = palette.onSurface,
                                        fontSize = theme.sp(21f),
                                        fontWeight = FontWeight.Bold,
                                        lineHeight = theme.sp(27f),
                                    ),
                                ),
                            )
                            Text(
                                text = if (isBn) unit.subtitleBn else unit.subtitleEn,
                                style = banglaStyle(
                                    TextStyle(
                                        color = palette.secondaryText,
                                        fontSize = theme.sp(14f),
                                        lineHeight = theme.sp(21f),
                                    ),
                                ),
                            )
                        }
                        Image(
                            painter = painterResource(id = unitIconRes(unit.number)),
                            contentDescription = null,
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.size(74.dp),
                        )
                    }

                    // Slim Tactile Chapter Progress Bar
                    LinearProgressIndicator(
                        progress = { unitProgress.coerceIn(0f, 1f) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(4.dp)
                            .clip(CircleShape),
                        color = style.accent,
                        trackColor = if (theme.isDark) Color(0x1FFFFFFF) else Color(0x1812291E),
                        drawStopIndicator = {},
                    )
                }
            }
        }
    }

    unit.lessons.forEachIndexed { idx, item ->
        item(key = "${unit.id}_lesson_${item.id}", contentType = "unit_lesson_row") {
            val theme = LocalMuqimeTheme.current
            val palette = theme.palette
            val isDone = item.id in completedIds
            Column(modifier = Modifier.fillMaxWidth()) {
                if (idx > 0) {
                    HorizontalDivider(
                        thickness = 1.dp,
                        color = palette.hairline,
                        modifier = Modifier.padding(start = 52.dp),
                    )
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 64.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onOpenLesson(item.id) }
                        .padding(horizontal = 2.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Box(
                        modifier = Modifier.size(40.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Image(
                            painter = painterResource(id = lessonIconRes(item.id)),
                            contentDescription = null,
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.size(40.dp),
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
                            style = banglaStyle(
                                TextStyle(
                                    color = palette.onSurface,
                                    fontSize = theme.sp(16f),
                                    fontWeight = FontWeight.SemiBold,
                                    lineHeight = theme.sp(22f),
                                ),
                            ),
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Schedule,
                                contentDescription = null,
                                tint = palette.mutedText,
                                modifier = Modifier.size(14.dp),
                            )
                            Text(
                                text = formatLessonMeta(item, isBn),
                                style = banglaTabularStyle(
                                    TextStyle(
                                        color = palette.mutedText,
                                        fontSize = theme.sp(14f),
                                    ),
                                ),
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
        }
    }

    if (hasQuiz) {
        item(key = "${unit.id}_quiz", contentType = "unit_quiz_milestone") {
            val theme = LocalMuqimeTheme.current
            val palette = theme.palette
            // Distinct Milestone Quiz Strip (soft borderless sage wash, visually distinct from regular lessons)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp, bottom = 4.dp)
                    .heightIn(min = 66.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(
                        if (theme.isDark) palette.surfaceRecessed else palette.badgeSage.copy(alpha = 0.50f),
                    )
                    .clickable(role = Role.Button, onClick = onOpenQuiz)
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Box(
                    modifier = Modifier.size(44.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Image(
                        painter = painterResource(
                            id = if (quizDone) R.drawable.lesson_complete_trophy_clay else R.drawable.quiz_mastery_clay,
                        ),
                        contentDescription = null,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.size(44.dp),
                    )
                }
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Text(
                        text = if (isBn) {
                            "ইউনিট ${toBnDigits(unit.number)} অনুশীলন কুইজ"
                        } else {
                            "Unit ${unit.number} Mastery Quiz"
                        },
                        style = banglaStyle(
                            TextStyle(
                                color = palette.brandPine,
                                fontSize = theme.sp(15.5f),
                                fontWeight = FontWeight.Bold,
                            ),
                        ),
                    )
                    Text(
                        text = if (isBn) {
                            "${toBnDigits(unit.quiz.size)}টি প্রশ্ন · নিজের যাচাই করুন"
                        } else {
                            "${unit.quiz.size} questions · Check your understanding"
                        },
                        style = banglaTabularStyle(
                            TextStyle(
                                color = palette.secondaryText,
                                fontSize = theme.sp(14f),
                            ),
                        ),
                    )
                }
                MuqimePillBadge(
                    text = if (quizDone) {
                        if (isBn) "সম্পন্ন" else "Done"
                    } else {
                        if (isBn) "শুরু" else "Start"
                    },
                    backgroundColor = if (quizDone) palette.brandPine else palette.surfaceCard,
                    contentColor = if (quizDone) palette.onBrandPine else palette.brandPine,
                    horizontalPadding = 10.dp,
                    verticalPadding = 4.dp,
                )
            }
        }
    }
}

@Composable
fun LearnLessonPlayerScreen(
    lessonId: String,
    initialStep: Int,
    onBack: () -> Unit,
    onProgressChanged: () -> Unit,
    onOpenOfflineAudioSettings: (() -> Unit)? = null,
    showPronunciationOverride: Boolean? = null,
    onTogglePronunciationOverride: ((Boolean) -> Unit)? = null,
    showIkhtilafDefault: Boolean = false,
    learnerGender: LearnerGender = LearnerGender.MEN,
    onChangeLearnerGender: (LearnerGender) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val theme = LocalMuqimeTheme.current
    val strings = LocalMuqimeStrings.current
    val palette = theme.palette
    val haptics = LocalHapticFeedback.current
    val motionEnabled = MuqimeMotion.rememberEnabled()
    val scope = rememberCoroutineScope()
    val isBn = strings.lang == AppLanguage.BN

    val progressStore = remember(context) { LearnProgressStore(context) }
    var memorizedAyahs by remember { mutableStateOf(progressStore.memorizedAyahKeys()) }
    var scriptStyle by remember { mutableStateOf(progressStore.quranScriptStyle()) }
    var localShowPronunciation by remember { mutableStateOf(progressStore.showPronunciation()) }
    val showPronunciation = showPronunciationOverride ?: localShowPronunciation
    val togglePronunciationAction: () -> Unit = {
        val next = !showPronunciation
        localShowPronunciation = progressStore.setShowPronunciation(next)
        onTogglePronunciationOverride?.invoke(next)
    }

    val curriculum = remember(context) {
        runCatching { SalahContentRepository.loadFromAssets(context) }.getOrNull()
    }
    val lesson = remember(curriculum, lessonId) {
        curriculum
            ?.units
            ?.flatMap { it.lessons }
            ?.firstOrNull { it.id == lessonId }
    }

    if (lesson == null) {
        Box(
            modifier = modifier.fillMaxSize().padding(20.dp),
            contentAlignment = Alignment.Center,
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Image(
                    painter = painterResource(id = R.drawable.empty_state_clay),
                    contentDescription = null,
                    modifier = Modifier.size(64.dp),
                )
                Text(
                    text = if (isBn) "পাঠটি খুঁজে পাওয়া যায়নি।" else "Lesson not found.",
                    color = palette.onSurface,
                    fontSize = theme.sp(16f),
                    fontWeight = FontWeight.SemiBold,
                )
                Button(onClick = onBack) {
                    Text(if (isBn) "ফিরে যান" else "Go Back")
                }
            }
        }
        return
    }

    val steps = lesson.steps
    val isSinglePageScroll = lesson.layoutMode == "scroll"
    val showGenderSwitcherInHeader = remember(lesson.id, steps) {
        steps.any {
            it.womanIllustrationAsset != null ||
                !it.womanNoteBn.isNullOrBlank() ||
                it.illustrationAsset?.startsWith("pose_") == true
        }
    }
    var showCompletedBanner by rememberSaveable(lesson.id) { mutableStateOf(false) }

    if (showCompletedBanner) {
        LessonCompletionView(
            title = if (isBn) lesson.titleBn else lesson.titleEn,
            subtitle = if (isBn) {
                "আলহামদুলিল্লাহ! পাঠটি সম্পন্ন হয়েছে। আপনি যেখান থেকে শুরু করেছিলেন সেখানেই ফিরে যান।"
            } else {
                "Alhamdulillah! Lesson completed. Return right back to your place in the curriculum."
            },
            isBn = isBn,
            onDone = onBack,
            modifier = modifier,
        )
        return
    }

    if (isSinglePageScroll) {
        SinglePageScrollLessonView(
            lesson = lesson,
            curriculum = curriculum,
            isBn = isBn,
            scriptStyle = scriptStyle,
            showIkhtilafDefault = showIkhtilafDefault,
            learnerGender = learnerGender,
            showGenderSwitcher = showGenderSwitcherInHeader,
            onChangeLearnerGender = onChangeLearnerGender,
            onBack = onBack,
            onComplete = {
                progressStore.markCompleted(lesson.id)
                onProgressChanged()
                showCompletedBanner = true
            },
            onOpenOfflineAudioSettings = onOpenOfflineAudioSettings,
            modifier = modifier,
        )
        return
    }

    val safeStart = initialStep.coerceIn(0, (steps.size - 1).coerceAtLeast(0))
    val pagerState = rememberPagerState(initialPage = safeStart) { steps.size.coerceAtLeast(1) }
    var showIkhtilaf by remember(pagerState.currentPage, showIkhtilafDefault) {
        mutableStateOf(showIkhtilafDefault)
    }
    val progress = if (steps.isEmpty()) 0f else (pagerState.currentPage + 1f) / steps.size.toFloat()

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.size(48.dp),
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = if (isBn) "ফিরে যান" else "Back",
                    tint = palette.onSurface,
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (isBn) lesson.titleBn else lesson.titleEn,
                    style = banglaStyle(
                        TextStyle(
                            color = palette.onSurface,
                            fontSize = theme.sp(18.5f),
                            fontWeight = FontWeight.Bold,
                        ),
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = if (isBn) {
                        "ধাপ ${toBnDigits(pagerState.currentPage + 1)} / ${toBnDigits(steps.size)}"
                    } else {
                        "Step ${pagerState.currentPage + 1} of ${steps.size}"
                    },
                    style = banglaTabularStyle(
                        TextStyle(
                            color = palette.mutedText,
                            fontSize = theme.sp(14f),
                        ),
                    ),
                )
            }
            if (showGenderSwitcherInHeader) {
                CompactGenderTogglePill(
                    selected = learnerGender,
                    isBn = isBn,
                    onSelect = { next ->
                        if (next != learnerGender) {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onChangeLearnerGender(next)
                        }
                    },
                )
            }
        }

        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier
                .fillMaxWidth()
                .height(4.dp)
                .clip(CircleShape),
            color = palette.brandPine,
            trackColor = palette.surfaceRecessed,
            drawStopIndicator = {},
        )

        // 1-Tap Horizontal Jump Strip when a lesson has 3+ steps
        if (steps.size >= 3) {
            val stripState = rememberLazyListState(initialFirstVisibleItemIndex = safeStart)
            LaunchedEffect(pagerState.currentPage) {
                stripState.animateScrollToItem(pagerState.currentPage.coerceAtLeast(0))
            }
            LazyRow(
                state = stripState,
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(vertical = 2.dp),
            ) {
                itemsIndexed(
                    steps,
                    key = { _, st -> "step_pill_${st.id}" },
                    contentType = { _, _ -> "step_pill" },
                ) { idx, st ->
                    val selected = idx == pagerState.currentPage
                    val rawLabel = if (isBn) st.headingBn else st.headingEn
                    val cleanedLabel = rawLabel.substringBefore(" (").removePrefix("সূরা ").removePrefix("Surah ").trim()
                    val alreadyNumbered = cleanedLabel.firstOrNull()?.let { it in '0'..'9' || it in '০'..'৯' } == true
                    val chipText = if (alreadyNumbered) {
                        cleanedLabel
                    } else {
                        val numPrefix = if (isBn) "${toBnDigits(idx + 1)}." else "${idx + 1}."
                        "$numPrefix $cleanedLabel"
                    }
                    Box(
                        modifier = Modifier
                            .heightIn(min = 42.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (selected) palette.brandPine else palette.surfaceRecessed)
                            .clickable(role = Role.Tab) {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                scope.launch { pagerState.animateScrollToPage(idx) }
                            }
                            .padding(horizontal = 14.dp, vertical = 8.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = chipText,
                            maxLines = 1,
                            softWrap = false,
                            style = banglaStyle(
                                TextStyle(
                                    color = if (selected) palette.onBrandPine else palette.secondaryText,
                                    fontSize = theme.chromeSp(14f),
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                ),
                            ),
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
            val ikhtilafText = if (isBn) step.ikhtilafBn else step.ikhtilafEn
            val ikhtilafBlock: (@Composable () -> Unit)? = if (!ikhtilafText.isNullOrBlank()) {
                {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        HorizontalDivider(thickness = 1.dp, color = palette.hairline)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(role = Role.Button) { showIkhtilaf = !showIkhtilaf }
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = if (isBn) "ইখতিলাফ নোট (অন্যান্য গ্রহণযোগ্য মত)" else "Scholarly Note (Ikhtilaf)",
                                style = banglaStyle(
                                    TextStyle(
                                        color = palette.brandPine,
                                        fontSize = theme.sp(14f),
                                        fontWeight = FontWeight.SemiBold,
                                    ),
                                ),
                                modifier = Modifier.weight(1f),
                            )
                            Icon(
                                imageVector = if (showIkhtilaf) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                                contentDescription = null,
                                tint = palette.mutedText,
                            )
                        }
                        AnimatedVisibility(
                            visible = showIkhtilaf,
                            enter = expandVertically(
                                animationSpec = MuqimeMotion.decelTween(220, motionEnabled),
                            ) + fadeIn(MuqimeMotion.decelTween(180, motionEnabled)),
                            exit = shrinkVertically(
                                animationSpec = MuqimeMotion.accelTween(180, motionEnabled),
                            ) + fadeOut(MuqimeMotion.accelTween(140, motionEnabled)),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(IntrinsicSize.Min)
                                    .background(palette.surfaceRecessed.copy(alpha = 0.52f))
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .width(3.dp)
                                        .fillMaxHeight()
                                        .clip(CircleShape)
                                        .background(palette.brandPine),
                                )
                                Text(
                                    text = ikhtilafText,
                                    style = banglaStyle(
                                        TextStyle(
                                            color = palette.secondaryText,
                                            fontSize = theme.sp(14f),
                                            lineHeight = theme.sp(22f),
                                        ),
                                    ),
                                )
                            }
                        }
                    }
                }
            } else {
                null
            }

            when {
                step.ayahs.isNotEmpty() -> {
                    SurahStudyView(
                        step = step,
                        isBn = isBn,
                        isActivePage = pagerState.currentPage == pageIdx,
                        scriptStyle = scriptStyle,
                        onChangeScript = { style ->
                            scriptStyle = progressStore.setQuranScriptStyle(style)
                        },
                        showPronunciation = showPronunciation,
                        onTogglePronunciation = togglePronunciationAction,
                        memorizedKeys = memorizedAyahs,
                        onToggleMemorized = { key ->
                            memorizedAyahs = progressStore.toggleAyahMemorized(key)
                            onProgressChanged()
                        },
                        onOpenOfflineAudioSettings = onOpenOfflineAudioSettings,
                        showStepHeading = steps.size > 1,
                        footerContent = ikhtilafBlock,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
                step.duas.isNotEmpty() -> {
                    DuaStudyView(
                        step = step,
                        isBn = isBn,
                        isActivePage = pagerState.currentPage == pageIdx,
                        scriptStyle = scriptStyle,
                        onChangeScript = { style ->
                            scriptStyle = progressStore.setQuranScriptStyle(style)
                        },
                        showPronunciation = showPronunciation,
                        onTogglePronunciation = togglePronunciationAction,
                        memorizedKeys = memorizedAyahs,
                        onToggleMemorized = { key ->
                            memorizedAyahs = progressStore.toggleAyahMemorized(key)
                            onProgressChanged()
                        },
                        showStepHeading = steps.size > 1,
                        footerContent = ikhtilafBlock,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
                else -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        val inlineSurahStep = remember<SalahStep?>(curriculum, step.inlineSurahStepId) {
                            step.inlineSurahStepId?.let { targetId ->
                                curriculum
                                    ?.units
                                    ?.flatMap { it.lessons }
                                    ?.flatMap { it.steps }
                                    ?.firstOrNull { it.id == targetId }
                            }
                        }
                        GuidedStepCard(
                            lessonId = lesson.id,
                            step = step,
                            inlineSurahStep = inlineSurahStep,
                            isBn = isBn,
                            isActivePage = pagerState.currentPage == pageIdx,
                            scriptStyle = scriptStyle,
                            learnerGender = learnerGender,
                            onOpenOfflineAudioSettings = onOpenOfflineAudioSettings,
                        )
                        ikhtilafBlock?.invoke()
                    }
                }
            }
        }

        val isLastStep = pagerState.currentPage >= steps.lastIndex
        MuqimeActionButtonRow(
            secondaryWeight = 1f,
            primaryWeight = 1.4f,
            primaryFirstWhenStacked = true,
            secondary = if (steps.size > 1) {
                {
                    OutlinedButton(
                        onClick = {
                            if (pagerState.currentPage > 0) {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                scope.launch { pagerState.animateScrollToPage(pagerState.currentPage - 1) }
                            }
                        },
                        enabled = pagerState.currentPage > 0,
                        modifier = Modifier.heightIn(min = 48.dp),
                        contentPadding = MuqimeButtonContentPadding,
                        shape = RoundedCornerShape(MuqimeRadius.pill),
                        border = BorderStroke(1.dp, palette.hairline),
                    ) {
                        Text(
                            text = if (isBn) "আগের ধাপ" else "Previous",
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis,
                            style = banglaStyle(
                                TextStyle(
                                    fontSize = theme.chromeSp(14.5f),
                                    fontWeight = FontWeight.SemiBold,
                                ),
                            ),
                        )
                    }
                }
            } else {
                null
            },
            primary = {
                Button(
                    onClick = {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        if (!isLastStep) {
                            scope.launch { pagerState.animateScrollToPage(pagerState.currentPage + 1) }
                        } else {
                            progressStore.markCompleted(lesson.id)
                            onProgressChanged()
                            showCompletedBanner = true
                        }
                    },
                    modifier = Modifier
                        .then(if (steps.size <= 1) Modifier.fillMaxWidth() else Modifier)
                        .heightIn(min = 48.dp),
                    contentPadding = MuqimeButtonContentPadding,
                    shape = RoundedCornerShape(MuqimeRadius.pill),
                    colors = if (isLastStep) {
                        ButtonDefaults.buttonColors(
                            containerColor = palette.primary,
                            contentColor = palette.onPrimary,
                        )
                    } else {
                        ButtonDefaults.buttonColors(
                            containerColor = palette.brandPine,
                            contentColor = palette.onBrandPine,
                        )
                    },
                ) {
                    Text(
                        text = when {
                            !isLastStep && isBn -> "পরবর্তী ধাপ"
                            !isLastStep -> "Next Step"
                            isBn -> "পাঠ সম্পন্ন করুন"
                            else -> "Complete Lesson"
                        },
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis,
                        style = banglaStyle(
                            TextStyle(
                                fontSize = theme.chromeSp(15f),
                                fontWeight = FontWeight.Bold,
                            ),
                        ),
                    )
                }
            },
        )
    }
}

@Composable
private fun GuidedStepCard(
    lessonId: String,
    step: SalahStep,
    inlineSurahStep: SalahStep?,
    isBn: Boolean,
    isActivePage: Boolean,
    scriptStyle: QuranScriptStyle,
    learnerGender: LearnerGender = LearnerGender.MEN,
    onOpenOfflineAudioSettings: (() -> Unit)? = null,
) {
    val context = LocalContext.current
    val theme = LocalMuqimeTheme.current
    val palette = theme.palette
    val haptics = LocalHapticFeedback.current
    val resolvedAssetKey = if (learnerGender == LearnerGender.WOMEN && !step.womanIllustrationAsset.isNullOrBlank()) {
        step.womanIllustrationAsset
    } else {
        step.illustrationAsset
    }
    val stepAsset = resolvedAssetKey?.let { stepIllustrationOrNull(it) }
    val isPostureDiagram = resolvedAssetKey?.startsWith("pose_") == true || resolvedAssetKey?.startsWith("wudu_") == true
    val visualRes = stepAsset ?: lessonIconRes(lessonId)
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

    val phraseTracks = remember(step.id, step.inlinePhrases, step.audioAsset) {
        buildList {
            step.inlinePhrases.forEach { phrase ->
                val key = phrase.audioAsset
                if (!key.isNullOrBlank()) {
                    add(AssetAudioTrack(phrase.id, key, phrase.labelBn, phrase.labelEn))
                }
            }
            val stepKey = step.audioAsset
            if (!stepKey.isNullOrBlank()) {
                add(AssetAudioTrack("step_${step.id}", stepKey, step.headingBn, step.headingEn))
            }
        }
    }
    val phraseAudio = remember(step.id, phraseTracks) {
        DuaAudioController(context = context, tracks = phraseTracks)
    }
    val surahScope = rememberCoroutineScope()
    val inlineSurahAudio = remember(step.id, inlineSurahStep?.id) {
        inlineSurahStep?.let { SurahAudioController(context = context, ayahs = it.ayahs, scope = surahScope) }
    }
    DisposableEffect(step.id) {
        onDispose {
            phraseAudio.release()
            inlineSurahAudio?.release()
        }
    }
    LaunchedEffect(isActivePage) {
        if (!isActivePage) {
            phraseAudio.stop()
            inlineSurahAudio?.stop()
        }
    }
    val audioState = phraseAudio.state
    var showInlineSurah by rememberSaveable(step.id) { mutableStateOf(false) }

    // Seamless Sanctuary Editorial Reading Flow directly on open canvas (zero containers behind transparent art!)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 2.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        // 1. Contextual Focal Visual — Unboxed Transparent Artwork OR Purpose-Built Rak'ah Blueprint
        val isSunnahBlueprintStep = step.id == "4.1-s1"
        val isScenarioLedStep = step.masbuqScenarios.isNotEmpty()
        val needsDarkSubtleHalo = theme.isDark && step.illustrationAsset in setOf("kaaba_qibla_clay", "isha_night_clay")

        when {
            isSunnahBlueprintStep -> {
                SunnahTwelveRakahBlueprint(isBn = isBn)
            }
            !isScenarioLedStep -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(if (isPostureDiagram) 216.dp else 184.dp)
                        .padding(vertical = 4.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    if (needsDarkSubtleHalo) {
                        // Borderless ambient glow fading fully to transparent (zero box/border)
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            drawCircle(
                                brush = Brush.radialGradient(
                                    colors = listOf(
                                        Color(0x28A8EA3B),
                                        Color.Transparent,
                                    ),
                                    center = Offset(size.width / 2f, size.height / 2f),
                                    radius = size.minDimension * 0.56f,
                                ),
                            )
                        }
                    }
                    Image(
                        painter = painterResource(id = visualRes),
                        contentDescription = if (isBn) step.headingBn else step.headingEn,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
            }
        }

        // 2. Eyebrow Classification Pill + Crisp Editorial Heading & Body Copy on Open Canvas
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            val badgeText = if (isBn) step.ruleBadgeBn else step.ruleBadgeEn
            if (!badgeText.isNullOrBlank()) {
                val (badgeBg, badgeFg) = when (step.ruleBadgeTone) {
                    "fard" -> palette.badgePeach to palette.onBadgePeach
                    "wajib" -> palette.badgeWajib to palette.onBadgeWajib
                    "warning" -> palette.destructiveBg to palette.destructiveInk
                    else -> palette.badgeSage to palette.onBadgeSage
                }
                MuqimePillBadge(
                    text = badgeText,
                    backgroundColor = badgeBg,
                    contentColor = badgeFg,
                    cornerRadius = 10.dp,
                    horizontalPadding = 10.dp,
                    verticalPadding = 4.dp,
                )
            }
            Text(
                text = if (isBn) step.headingBn else step.headingEn,
                style = banglaStyle(
                    TextStyle(
                        color = palette.onSurface,
                        fontSize = theme.sp(21f),
                        fontWeight = FontWeight.Bold,
                        lineHeight = theme.sp(28f),
                    ),
                ),
            )

            Text(
                text = if (isBn) step.bodyBn else step.bodyEn,
                style = banglaStyle(
                    TextStyle(
                        color = palette.secondaryText,
                        fontSize = theme.sp(15.5f),
                        lineHeight = theme.sp(26f),
                    ),
                ),
            )
        }

        // 2.0 Dedicated Hanafi Women's Guide Callout when Women mode is selected
        val womanNoteBody = if (isBn) step.womanNoteBn else step.womanNoteEn
        val womanPoints = if (isBn) step.womanKeyPointsBn else step.womanKeyPointsEn
        if (learnerGender == LearnerGender.WOMEN && !womanNoteBody.isNullOrBlank()) {
            WomenRuleCalloutBlock(
                title = (if (isBn) step.womanNoteTitleBn else step.womanNoteTitleEn)
                    ?: if (isBn) "নারীর জন্য বিশেষ নিয়ম (হানাফি)" else "Women's Guide (Hanafi)",
                body = womanNoteBody,
                points = womanPoints,
            )
        }

        // 2A. Visual Chronological Action Timeline (for step-by-step Salah flows)
        if (step.actionStages.isNotEmpty()) {
            ActionStagesTimeline(
                stages = step.actionStages,
                isBn = isBn,
            )
        }

        // 2B. Interactive Masbuq (Congregation Latecomer) Switcher & Rak'ah Breakdown
        if (step.masbuqScenarios.isNotEmpty()) {
            MasbuqScenarioSection(
                stepId = step.id,
                scenarios = step.masbuqScenarios,
                isBn = isBn,
            )
        }

        val arabic = step.arabicPlaceholder
        if (!arabic.isNullOrBlank() && !arabic.trimStart().startsWith("[PLACEHOLDER")) {
            val stepTrack = phraseTracks.firstOrNull { it.id == "step_${step.id}" }
            val isStepPlaying = stepTrack != null && audioState.activeTrackId == stepTrack.id && audioState.isPlaying
            HorizontalDivider(thickness = 1.dp, color = palette.hairline)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        if (isStepPlaying) palette.surfaceRecessed.copy(alpha = 0.52f) else Color.Transparent,
                    )
                    .padding(vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if (stepTrack != null) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                    ) {
                        Row(
                            modifier = Modifier
                                .heightIn(min = 40.dp)
                                .clip(RoundedCornerShape(999.dp))
                                .background(if (isStepPlaying) palette.brandPine else palette.surfaceRecessed)
                                .clickable(role = Role.Button) {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    inlineSurahAudio?.stop()
                                    phraseAudio.toggleTrack(stepTrack)
                                }
                                .padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(
                                imageVector = if (isStepPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                contentDescription = if (isBn) "শুনুন" else "Listen",
                                tint = if (isStepPlaying) palette.onBrandPine else palette.onSurface,
                                modifier = Modifier.size(16.dp),
                            )
                            Text(
                                text = if (isStepPlaying) {
                                    if (isBn) "বিরতি" else "Pause"
                                } else {
                                    if (isBn) "শুনুন" else "Listen"
                                },
                                maxLines = 1,
                                softWrap = false,
                                style = banglaStyle(
                                    TextStyle(
                                        color = if (isStepPlaying) palette.onBrandPine else palette.onSurface,
                                        fontSize = theme.chromeSp(14f),
                                        fontWeight = FontWeight.Bold,
                                    ),
                                ),
                            )
                        }
                    }
                }
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Text(
                        text = arabic,
                        color = palette.onSurface,
                        style = TextStyle(
                            fontFamily = quranFont,
                            fontSize = theme.sp(25f),
                            lineHeight = theme.sp(54f),
                            textAlign = TextAlign.Start,
                            platformStyle = PlatformTextStyle(includeFontPadding = true),
                        ),
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }

        // 3. Inline Arabic Phrases & Duas (open-canvas hairline rhythm, zero nested card boxes!)
        if (step.inlinePhrases.isNotEmpty()) {
            Column(modifier = Modifier.fillMaxWidth()) {
                step.inlinePhrases.forEach { phrase ->
                    val phraseTrack = phraseTracks.firstOrNull { it.id == phrase.id }
                    val isPlayingPhrase = phraseTrack != null && audioState.activeTrackId == phraseTrack.id && audioState.isPlaying
                    HorizontalDivider(thickness = 1.dp, color = palette.hairline)
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                if (isPlayingPhrase) {
                                    palette.surfaceRecessed.copy(alpha = 0.52f)
                                } else {
                                    Color.Transparent
                                },
                            )
                            .padding(vertical = 14.dp, horizontal = 2.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = if (isBn) phrase.labelBn else phrase.labelEn,
                                style = banglaStyle(
                                    TextStyle(
                                        color = palette.brandPine,
                                        fontSize = theme.sp(14.5f),
                                        fontWeight = FontWeight.Bold,
                                    ),
                                ),
                                modifier = Modifier.weight(1f).padding(end = 8.dp),
                            )

                            if (phraseTrack != null) {
                                Row(
                                    modifier = Modifier
                                        .heightIn(min = 40.dp)
                                        .clip(RoundedCornerShape(999.dp))
                                        .background(if (isPlayingPhrase) palette.brandPine else palette.surfaceRecessed)
                                        .clickable(role = Role.Button) {
                                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            inlineSurahAudio?.stop()
                                            phraseAudio.toggleTrack(phraseTrack)
                                        }
                                        .padding(horizontal = 12.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    Icon(
                                        imageVector = if (isPlayingPhrase) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                        contentDescription = if (isBn) "${phrase.labelBn} শুনুন" else "Play ${phrase.labelEn}",
                                        tint = if (isPlayingPhrase) palette.onBrandPine else palette.onSurface,
                                        modifier = Modifier.size(16.dp),
                                    )
                                    Text(
                                        text = if (isPlayingPhrase) {
                                            if (isBn) "চলছে" else "Playing"
                                        } else {
                                            if (isBn) "শুনুন" else "Listen"
                                        },
                                        maxLines = 1,
                                        softWrap = false,
                                        style = banglaStyle(
                                            TextStyle(
                                                color = if (isPlayingPhrase) palette.onBrandPine else palette.onSurface,
                                                fontSize = theme.chromeSp(14f),
                                                fontWeight = FontWeight.Bold,
                                            ),
                                        ),
                                    )
                                }
                            }
                        }

                        val phraseArabic = if (scriptStyle == QuranScriptStyle.INDOPAK && phrase.arabicIndopak.isNotBlank()) {
                            phrase.arabicIndopak
                        } else {
                            phrase.arabic
                        }
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                            Text(
                                text = phraseArabic,
                                color = palette.onSurface,
                                style = TextStyle(
                                    fontFamily = quranFont,
                                    fontSize = theme.sp(25f),
                                    lineHeight = theme.sp(52f),
                                    textAlign = TextAlign.Start,
                                    platformStyle = PlatformTextStyle(includeFontPadding = true),
                                ),
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }

                        val pron = if (isBn) phrase.transliterationBn else phrase.transliterationEn
                        if (pron.isNotBlank()) {
                            Text(
                                text = if (isBn) "উচ্চারণ: $pron" else pron,
                                color = palette.onSurface.copy(alpha = 0.86f),
                                style = banglaStyle(
                                    TextStyle(
                                        fontSize = theme.sp(14f),
                                        fontWeight = FontWeight.Medium,
                                        lineHeight = theme.sp(22f),
                                    ),
                                ),
                            )
                        }

                        Text(
                            text = if (isBn) phrase.bn else phrase.en,
                            style = banglaStyle(
                                TextStyle(
                                    color = palette.secondaryText,
                                    fontSize = theme.sp(15f),
                                    lineHeight = theme.sp(24f),
                                ),
                            ),
                        )

                        val pRef = if (isBn) phrase.referenceBn else phrase.referenceEn
                        if (!pRef.isNullOrBlank()) {
                            Text(
                                text = pRef,
                                style = banglaStyle(
                                    TextStyle(
                                        color = palette.mutedText,
                                        fontSize = theme.sp(14f),
                                        lineHeight = theme.sp(20f),
                                    ),
                                ),
                            )
                        }
                    }
                }
            }
        }

        // 4. Inline Expandable Surah (e.g. Surah Al-Fatihah inside Qiyam — zero redirect!)
        if (inlineSurahStep != null && inlineSurahAudio != null) {
            val sState = inlineSurahAudio.state
            val isFatihahPlaying = sState.isPlaying || sState.isLoading
            HorizontalDivider(thickness = 1.dp, color = palette.hairline)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            showInlineSurah = !showInlineSurah
                        }
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                        Text(
                            text = if (isBn) "সূরা আল-ফাতিহা (৭ আয়াত)" else "Surah Al-Fatihah (7 Ayahs)",
                            color = palette.onSurface,
                            fontSize = theme.sp(15.5f),
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = if (showInlineSurah) {
                                if (isBn) "লুকান" else "Collapse"
                            } else {
                                if (isBn) "পূর্ণ আরবি, অর্থ ও তিলাওয়াত এখানেই খুলুন" else "Tap to expand full text & recitation inline"
                            },
                            style = banglaStyle(
                                TextStyle(
                                    color = palette.brandPine,
                                    fontSize = theme.sp(14f),
                                    fontWeight = FontWeight.Medium,
                                ),
                            ),
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Row(
                            modifier = Modifier
                                .heightIn(min = 40.dp)
                                .clip(RoundedCornerShape(999.dp))
                                .background(if (isFatihahPlaying) palette.brandPine else palette.surfaceRecessed)
                                .clickable(role = Role.Button) {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    phraseAudio.stop()
                                    if (!isFatihahPlaying) {
                                        showInlineSurah = true
                                    }
                                    inlineSurahAudio.toggleFullSurah()
                                }
                                .padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(
                                imageVector = if (isFatihahPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                contentDescription = if (isBn) "ফাতিহা শুনুন" else "Play Al-Fatihah",
                                tint = if (isFatihahPlaying) palette.onBrandPine else palette.onSurface,
                                modifier = Modifier.size(16.dp),
                            )
                            Text(
                                text = if (sState.isLoading) {
                                    if (isBn) "লোড..." else "Loading"
                                } else if (sState.isPlaying) {
                                    if (isBn) "চলছে" else "Playing"
                                } else {
                                    if (isBn) "শুনুন" else "Play"
                                },
                                maxLines = 1,
                                softWrap = false,
                                style = banglaStyle(
                                    TextStyle(
                                        color = if (isFatihahPlaying) palette.onBrandPine else palette.onSurface,
                                        fontSize = theme.chromeSp(14f),
                                        fontWeight = FontWeight.Bold,
                                    ),
                                ),
                            )
                        }
                        Icon(
                            imageVector = if (showInlineSurah) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                            contentDescription = null,
                            tint = palette.mutedText,
                        )
                    }
                }

                AnimatedVisibility(
                    visible = showInlineSurah,
                    enter = expandVertically(
                        animationSpec = tween(240, easing = MuqimeMotion.EmphasizedDecelerate),
                    ) + fadeIn(tween(200)),
                    exit = shrinkVertically(
                        animationSpec = tween(180, easing = MuqimeMotion.EmphasizedAccelerate),
                    ) + fadeOut(tween(140)),
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        val err = if (isBn) sState.errorBn else sState.errorEn
                        if (!err.isNullOrBlank()) {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    text = err,
                                    style = banglaStyle(
                                        TextStyle(
                                            color = palette.destructiveInk,
                                            fontSize = theme.sp(14f),
                                            lineHeight = theme.sp(20f),
                                        ),
                                    ),
                                )
                                if (sState.isOfflineMissingError && onOpenOfflineAudioSettings != null) {
                                    Text(
                                        text = if (isBn) "সেটিংস → অফলাইন অডিও" else "Settings → Offline Audio",
                                        style = banglaStyle(
                                            TextStyle(
                                                color = palette.brandPine,
                                                fontSize = theme.sp(14f),
                                                fontWeight = FontWeight.SemiBold,
                                            ),
                                        ),
                                        modifier = Modifier
                                            .clickable(role = Role.Button) { onOpenOfflineAudioSettings() }
                                            .padding(vertical = 8.dp),
                                    )
                                }
                            }
                        }
                        inlineSurahStep.ayahs.forEach { ayah ->
                            val isActiveAyah = sState.activeAyahNumber == ayah.number && sState.isPlaying
                            HorizontalDivider(thickness = 1.dp, color = palette.hairline)
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(
                                        if (isActiveAyah) palette.surfaceRecessed.copy(alpha = 0.52f) else Color.Transparent,
                                    )
                                    .clickable {
                                        phraseAudio.stop()
                                        inlineSurahAudio.toggleAyah(ayah)
                                    }
                                    .padding(vertical = 8.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                val ayahArabic = if (scriptStyle == QuranScriptStyle.INDOPAK && ayah.arabicIndopak.isNotBlank()) {
                                    ayah.arabicIndopak
                                } else {
                                    ayah.arabic
                                }
                                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                    Text(
                                        text = "${ayahArabic} ﴿${if (isBn) toBnDigits(ayah.number) else ayah.number}﴾",
                                        color = if (isActiveAyah) palette.brandPine else palette.onSurface,
                                        style = TextStyle(
                                            fontFamily = quranFont,
                                            fontSize = theme.sp(23f),
                                            lineHeight = theme.sp(48f),
                                            textAlign = TextAlign.Start,
                                            platformStyle = PlatformTextStyle(includeFontPadding = true),
                                        ),
                                        modifier = Modifier.fillMaxWidth(),
                                    )
                                }
                                Text(
                                    text = if (isBn) ayah.bn else ayah.en,
                                    style = banglaStyle(
                                        TextStyle(
                                            color = palette.secondaryText,
                                            fontSize = theme.sp(14f),
                                            lineHeight = theme.sp(22f),
                                        ),
                                    ),
                                )
                            }
                        }
                    }
                }
            }
        }

        // 5. Seamless Open-Spine Takeaways (for Unit 1 & Lesson 2.5 — zero square icon boxes!)
        val points = if (isBn) step.keyPointsBn else step.keyPointsEn
        if (points.isNotEmpty()) {
            Column(modifier = Modifier.fillMaxWidth()) {
                points.forEachIndexed { idx, pt ->
                    if (idx > 0) {
                        HorizontalDivider(thickness = 1.dp, color = palette.hairline)
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp),
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Icon(
                            imageVector = takeawayIconFor(step.id, idx, step.ruleBadgeTone),
                            contentDescription = null,
                            tint = if (step.ruleBadgeTone == "warning") {
                                palette.destructiveInk
                            } else {
                                palette.brandPine
                            },
                            modifier = Modifier.padding(top = 2.dp).size(20.dp),
                        )
                        Text(
                            text = pt,
                            style = banglaStyle(
                                TextStyle(
                                    color = palette.onSurface,
                                    fontSize = theme.sp(15f),
                                    lineHeight = theme.sp(23.5f),
                                ),
                            ),
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
        }

        val src = step.sourceEdition
        if (!src.isNullOrBlank()) {
            Text(
                text = if (isBn) "সূত্র: $src" else "Source: $src",
                style = banglaStyle(
                    TextStyle(
                        color = palette.mutedText,
                        fontSize = theme.sp(14f),
                        lineHeight = theme.sp(21f),
                    ),
                ),
            )
        }
    }
}

/**
 * Clean open-canvas visual blueprint for Lesson 4.1-s1 ("12 Daily Sunnah Mu'akkadah Rak'ahs"),
 * replacing the non-contextual sunrise icon with an at-a-glance structured summary.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SunnahTwelveRakahBlueprint(isBn: Boolean) {
    val theme = LocalMuqimeTheme.current
    val palette = theme.palette
    val slots = listOf(
        Triple(if (isBn) "ফজর" else "Fajr", if (isBn) "২" else "2", if (isBn) "আগে" else "Before"),
        Triple(if (isBn) "যোহর" else "Dhuhr", if (isBn) "৪+২" else "4+2", if (isBn) "আগে ও পরে" else "Before & After"),
        Triple(if (isBn) "মাগরিব" else "Maghrib", if (isBn) "২" else "2", if (isBn) "পরে" else "After"),
        Triple(if (isBn) "এশা" else "Isha", if (isBn) "২" else "2", if (isBn) "পরে" else "After"),
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(palette.surfaceRecessed.copy(alpha = 0.60f))
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalArrangement = Arrangement.spacedBy(6.dp),
            itemVerticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = if (isBn) "দৈনিক সুন্নতে মুআক্কাদাহ ছক" else "Daily Sunnah Mu'akkadah Map",
                style = banglaStyle(
                    TextStyle(
                        color = palette.brandPine,
                        fontSize = theme.chromeSp(14f),
                        fontWeight = FontWeight.Bold,
                    ),
                ),
            )
            MuqimePillBadge(
                text = if (isBn) "মোট ১২ রাকআত" else "Total 12 Rak'ahs",
                backgroundColor = palette.badgeSage,
                contentColor = palette.onBadgeSage,
                tabular = true,
            )
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            slots.forEach { (prayer, count, timing) ->
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(12.dp))
                        .background(palette.surfaceCard)
                        .padding(horizontal = 6.dp, vertical = 10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Text(
                        text = prayer,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis,
                        style = banglaStyle(
                            TextStyle(
                                color = palette.secondaryText,
                                fontSize = theme.chromeSp(14f),
                                fontWeight = FontWeight.SemiBold,
                            ),
                        ),
                    )
                    Text(
                        text = count,
                        maxLines = 1,
                        softWrap = false,
                        style = banglaTabularStyle(
                            TextStyle(
                                color = palette.brandPine,
                                fontSize = theme.chromeSp(18f),
                                fontWeight = FontWeight.Bold,
                            ),
                        ),
                    )
                    Text(
                        text = timing,
                        maxLines = 2,
                        textAlign = TextAlign.Center,
                        style = banglaStyle(
                            TextStyle(
                                color = palette.mutedText,
                                fontSize = theme.chromeSp(13f, minFloorSp = 13f),
                                lineHeight = theme.chromeSp(16f, minFloorSp = 16f),
                            ),
                        ),
                    )
                }
            }
        }
    }
}

@Composable
private fun ActionStagesTimeline(
    stages: List<SalahActionStage>,
    isBn: Boolean,
) {
    val theme = LocalMuqimeTheme.current
    val palette = theme.palette

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        stages.forEachIndexed { idx, stage ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min)
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Column(
                    modifier = Modifier.fillMaxHeight(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(palette.brandPine),
                        contentAlignment = Alignment.Center,
                    ) {
                        val numLabel = if (isBn) toBnDigits(idx + 1) else "${idx + 1}"
                        Text(
                            text = numLabel,
                            maxLines = 1,
                            softWrap = false,
                            style = banglaTabularStyle(
                                TextStyle(
                                    color = palette.onBrandPine,
                                    fontSize = theme.chromeSp(14f),
                                    fontWeight = FontWeight.Bold,
                                ),
                            ),
                        )
                    }
                    if (idx < stages.lastIndex) {
                        Box(
                            modifier = Modifier
                                .padding(top = 6.dp)
                                .width(1.5.dp)
                                .weight(1f)
                                .background(palette.hairline),
                        )
                    }
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(bottom = if (idx < stages.lastIndex) 12.dp else 2.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    val cue = if (isBn) stage.cueTagBn else stage.cueTagEn
                    if (!cue.isNullOrBlank()) {
                        Text(
                            text = cue,
                            style = banglaStyle(
                                TextStyle(
                                    color = palette.brandPine,
                                    fontSize = theme.sp(14f),
                                    fontWeight = FontWeight.Bold,
                                ),
                            ),
                        )
                    }
                    Text(
                        text = if (isBn) stage.titleBn else stage.titleEn,
                        style = banglaStyle(
                            TextStyle(
                                color = palette.onSurface,
                                fontSize = theme.sp(15.5f),
                                fontWeight = FontWeight.Bold,
                                lineHeight = theme.sp(22f),
                            ),
                        ),
                    )
                    Text(
                        text = if (isBn) stage.detailBn else stage.detailEn,
                        style = banglaStyle(
                            TextStyle(
                                color = palette.secondaryText,
                                fontSize = theme.sp(14.5f),
                                lineHeight = theme.sp(22f),
                            ),
                        ),
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MasbuqScenarioSection(
    stepId: String,
    scenarios: List<MasbuqScenario>,
    isBn: Boolean,
) {
    val theme = LocalMuqimeTheme.current
    val palette = theme.palette
    val haptics = LocalHapticFeedback.current
    var selectedIdx by rememberSaveable(stepId) { mutableIntStateOf(0) }
    val active = scenarios.getOrElse(selectedIdx) { scenarios.first() }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            scenarios.forEachIndexed { idx, sc ->
                val isSelected = idx == selectedIdx
                Surface(
                    onClick = {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        selectedIdx = idx
                    },
                    shape = RoundedCornerShape(MuqimeRadius.pill),
                    color = if (isSelected) palette.brandPine else palette.surfaceCard,
                    border = BorderStroke(1.dp, if (isSelected) palette.brandPine else palette.hairline),
                    shadowElevation = 0.dp,
                ) {
                    Text(
                        text = if (isBn) sc.tabBn else sc.tabEn,
                        style = banglaStyle(
                            TextStyle(
                                color = if (isSelected) palette.onBrandPine else palette.secondaryText,
                                fontSize = theme.sp(14f),
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            ),
                        ),
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                    )
                }
            }
        }

        // Open tonal callout band with left pine accent bar (no nested card border!)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min)
                .background(palette.surfaceRecessed.copy(alpha = 0.55f))
                .padding(horizontal = 14.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(
                modifier = Modifier
                    .width(3.dp)
                    .fillMaxHeight()
                    .clip(CircleShape)
                    .background(palette.brandPine),
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = if (isBn) active.summaryBn else active.summaryEn,
                    style = banglaStyle(
                        TextStyle(
                            color = palette.onSurface,
                            fontSize = theme.sp(14.5f),
                            fontWeight = FontWeight.SemiBold,
                            lineHeight = theme.sp(21.5f),
                        ),
                    ),
                )
                Text(
                    text = if (isBn) active.waitRuleBn else active.waitRuleEn,
                    style = banglaStyle(
                        TextStyle(
                            color = palette.secondaryText,
                            fontSize = theme.sp(14f),
                            lineHeight = theme.sp(21f),
                        ),
                    ),
                )
            }
        }

        Column(modifier = Modifier.fillMaxWidth()) {
            active.steps.forEachIndexed { rIdx, rStep ->
                if (rIdx > 0) {
                    HorizontalDivider(thickness = 1.dp, color = palette.hairline)
                }
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = if (isBn) rStep.titleBn else rStep.titleEn,
                        style = banglaStyle(
                            TextStyle(
                                color = palette.brandPine,
                                fontSize = theme.sp(15f),
                                fontWeight = FontWeight.Bold,
                            ),
                        ),
                    )
                    val pLabel = if (isBn) (rStep.primaryLabelBn ?: "কিরাত") else (rStep.primaryLabelEn ?: "Recitation")
                    Text(
                        text = "$pLabel: ${if (isBn) rStep.qiraatBn else rStep.qiraatEn}",
                        style = banglaStyle(
                            TextStyle(
                                color = palette.onSurface,
                                fontSize = theme.sp(14f),
                                lineHeight = theme.sp(21f),
                            ),
                        ),
                    )
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(
                                if (rStep.mustSit) palette.badgePeach else palette.surfaceRecessed,
                            )
                            .padding(horizontal = 10.dp, vertical = 5.dp),
                    ) {
                        val bLabel = if (isBn) (rStep.badgeLabelBn ?: "বৈঠক") else (rStep.badgeLabelEn ?: "Sitting")
                        Text(
                            text = "$bLabel: ${if (isBn) rStep.qadahBn else rStep.qadahEn}",
                            style = banglaStyle(
                                TextStyle(
                                    color = if (rStep.mustSit) palette.onBadgePeach else palette.secondaryText,
                                    fontSize = theme.sp(14f),
                                    fontWeight = FontWeight.SemiBold,
                                    lineHeight = theme.sp(21f),
                                ),
                            ),
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun LearnQuizScreen(
    unitId: String,
    onBack: () -> Unit,
    onProgressChanged: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val theme = LocalMuqimeTheme.current
    val strings = LocalMuqimeStrings.current
    val palette = theme.palette
    val haptics = LocalHapticFeedback.current
    val isBn = strings.lang == AppLanguage.BN

    val progressStore = remember(context) { LearnProgressStore(context) }
    val unit = remember(context, unitId) {
        runCatching { SalahContentRepository.loadFromAssets(context) }
            .getOrNull()
            ?.units
            ?.firstOrNull { it.id == unitId }
    }

    if (unit == null || unit.quiz.isEmpty()) {
        Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Button(onClick = onBack) { Text(if (isBn) "ফিরে যান" else "Back") }
        }
        return
    }

    val questions = unit.quiz
    var qIdx by rememberSaveable(unit.id) { mutableIntStateOf(0) }
    var selectedOption by rememberSaveable(unit.id, qIdx) { mutableStateOf<Int?>(null) }
    var correctCount by rememberSaveable(unit.id) { mutableIntStateOf(0) }
    var finished by rememberSaveable(unit.id) { mutableStateOf(false) }

    if (finished) {
        val scoreLine = if (isBn) {
            "সঠিক উত্তর: ${toBnDigits(correctCount)} / ${toBnDigits(questions.size)}"
        } else {
            "Score: $correctCount / ${questions.size} correct"
        }
        LessonCompletionView(
            title = if (isBn) "ইউনিট ${toBnDigits(unit.number)} কুইজ সম্পন্ন" else "Unit ${unit.number} Quiz Complete",
            subtitle = "$scoreLine · ${if (isBn) unit.titleBn else unit.titleEn}",
            isBn = isBn,
            onDone = onBack,
            modifier = modifier,
        )
        return
    }

    val q = questions[qIdx]

    val optionLetters = if (isBn) listOf("ক", "খ", "গ", "ঘ", "ঙ") else listOf("A", "B", "C", "D", "E")

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.size(48.dp),
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = if (isBn) "ফিরে যান" else "Back",
                    tint = palette.onSurface,
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (isBn) "ইউনিট ${toBnDigits(unit.number)} কুইজ" else "Unit ${unit.number} Quiz",
                    style = banglaStyle(
                        TextStyle(
                            color = palette.onSurface,
                            fontSize = theme.sp(18.5f),
                            fontWeight = FontWeight.Bold,
                        ),
                    ),
                )
                Text(
                    text = if (isBn) {
                        "প্রশ্ন ${toBnDigits(qIdx + 1)} / ${toBnDigits(questions.size)}"
                    } else {
                        "Question ${qIdx + 1} of ${questions.size}"
                    },
                    style = banglaTabularStyle(
                        TextStyle(
                            color = palette.mutedText,
                            fontSize = theme.sp(14f),
                        ),
                    ),
                )
            }
        }

        LinearProgressIndicator(
            progress = { (qIdx + 1f) / questions.size.toFloat() },
            modifier = Modifier
                .fillMaxWidth()
                .height(4.dp)
                .clip(CircleShape),
            color = palette.brandPine,
            trackColor = palette.surfaceRecessed,
            drawStopIndicator = {},
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            MuqimePillBadge(
                text = if (isBn) {
                    "প্রশ্ন ${toBnDigits(qIdx + 1)}"
                } else {
                    "Question ${qIdx + 1}"
                },
                backgroundColor = palette.badgeSage,
                contentColor = palette.onBadgeSage,
                cornerRadius = 10.dp,
                horizontalPadding = 10.dp,
                verticalPadding = 4.dp,
                tabular = true,
            )
            Text(
                text = if (isBn) q.questionBn else q.questionEn,
                style = banglaStyle(
                    TextStyle(
                        color = palette.onSurface,
                        fontSize = theme.sp(19.5f),
                        fontWeight = FontWeight.Bold,
                        lineHeight = theme.sp(28f),
                    ),
                ),
            )
            val opts = if (isBn) q.optionsBn else q.optionsEn
            val quizMotionEnabled = MuqimeMotion.rememberEnabled()
            opts.forEachIndexed { idx, optText ->
                val isPicked = selectedOption == idx
                val isCorrect = idx == q.correctIndex
                val bg = when {
                    selectedOption == null -> palette.surfaceRecessed.copy(alpha = 0.72f)
                    isPicked && isCorrect -> palette.navIndicator
                    isPicked && !isCorrect -> palette.destructiveBg
                    isCorrect -> palette.navIndicator.copy(alpha = 0.6f)
                    else -> palette.surfaceRecessed.copy(alpha = 0.45f)
                }
                val markerBg = when {
                    selectedOption != null && isCorrect -> palette.brandPine
                    selectedOption != null && isPicked && !isCorrect -> palette.destructiveInk
                    else -> palette.surfaceCard
                }
                val markerFg = when {
                    selectedOption != null && (isCorrect || isPicked) -> Color.White
                    else -> palette.onSurface
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 58.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(bg)
                        .clickable(enabled = selectedOption == null, role = Role.RadioButton) {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            selectedOption = idx
                            if (idx == q.correctIndex) correctCount++
                        }
                        .padding(horizontal = 14.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(markerBg),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = optionLetters.getOrElse(idx) { "${idx + 1}" },
                            maxLines = 1,
                            softWrap = false,
                            style = banglaStyle(
                                TextStyle(
                                    color = markerFg,
                                    fontSize = theme.chromeSp(14f),
                                    fontWeight = FontWeight.Bold,
                                ),
                            ),
                        )
                    }
                    Text(
                        text = optText,
                        style = banglaStyle(
                            TextStyle(
                                color = palette.onSurface,
                                fontSize = theme.sp(15.5f),
                                fontWeight = if (isPicked) FontWeight.Bold else FontWeight.Medium,
                                lineHeight = theme.sp(23.5f),
                            ),
                        ),
                        modifier = Modifier.weight(1f),
                    )
                    if (selectedOption != null && (isCorrect || isPicked)) {
                        Icon(
                            imageVector = if (isCorrect) Icons.Rounded.CheckCircle else Icons.Rounded.Cancel,
                            contentDescription = if (isCorrect) {
                                if (isBn) "সঠিক উত্তর" else "Correct answer"
                            } else {
                                if (isBn) "ভুল উত্তর" else "Incorrect answer"
                            },
                            tint = if (isCorrect) palette.brandPine else palette.destructiveInk,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                }
            }

            AnimatedVisibility(
                visible = selectedOption != null,
                enter = expandVertically(MuqimeMotion.decelTween(200, quizMotionEnabled)) +
                    fadeIn(MuqimeMotion.decelTween(180, quizMotionEnabled)),
                exit = shrinkVertically(MuqimeMotion.accelTween(160, quizMotionEnabled)) +
                    fadeOut(MuqimeMotion.accelTween(120, quizMotionEnabled)),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(IntrinsicSize.Min)
                        .clip(RoundedCornerShape(12.dp))
                        .background(palette.surfaceRecessed.copy(alpha = 0.55f))
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .width(3.dp)
                            .fillMaxHeight()
                            .clip(CircleShape)
                            .background(palette.brandPine),
                    )
                    Text(
                        text = if (isBn) q.explanationBn else q.explanationEn,
                        style = banglaStyle(
                            TextStyle(
                                color = palette.secondaryText,
                                fontSize = theme.sp(14.5f),
                                lineHeight = theme.sp(23f),
                            ),
                        ),
                    )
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
                    progressStore.markQuizCompleted(unit.id)
                    onProgressChanged()
                    finished = true
                }
            },
            enabled = selectedOption != null,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 50.dp),
            contentPadding = MuqimeButtonContentPadding,
            shape = RoundedCornerShape(MuqimeRadius.pill),
            colors = if (isLast) {
                ButtonDefaults.buttonColors(
                    containerColor = palette.primary,
                    contentColor = palette.onPrimary,
                )
            } else {
                ButtonDefaults.buttonColors(
                    containerColor = palette.brandPine,
                    contentColor = palette.onBrandPine,
                )
            },
        ) {
            Text(
                text = when {
                    !isLast && isBn -> "পরবর্তী প্রশ্ন"
                    !isLast -> "Next Question"
                    isBn -> "কুইজ সম্পন্ন করুন"
                    else -> "Finish Quiz"
                },
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis,
                style = banglaStyle(TextStyle(fontSize = theme.chromeSp(15f), fontWeight = FontWeight.Bold)),
            )
        }
    }
}

@Composable
private fun LessonCompletionView(
    title: String,
    subtitle: String,
    isBn: Boolean,
    onDone: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val theme = LocalMuqimeTheme.current
    val palette = theme.palette

    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Image(
                painter = painterResource(id = R.drawable.lesson_complete_trophy_clay),
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier.size(104.dp),
            )
            Text(
                text = title,
                style = banglaStyle(
                    TextStyle(
                        color = palette.onSurface,
                        fontSize = theme.sp(21f),
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                    ),
                ),
            )
            Text(
                text = subtitle,
                style = banglaStyle(
                    TextStyle(
                        color = palette.secondaryText,
                        fontSize = theme.sp(14.5f),
                        lineHeight = theme.sp(22f),
                        textAlign = TextAlign.Center,
                    ),
                ),
            )
            Spacer(Modifier.height(4.dp))
            Button(
                onClick = onDone,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 50.dp),
                contentPadding = MuqimeButtonContentPadding,
                shape = RoundedCornerShape(MuqimeRadius.pill),
                colors = ButtonDefaults.buttonColors(
                    containerColor = palette.primary,
                    contentColor = palette.onPrimary,
                ),
            ) {
                Text(
                    text = if (isBn) "শেখার তালিকায় ফিরুন" else "Back to Learn",
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis,
                    style = banglaStyle(TextStyle(fontSize = theme.chromeSp(15f), fontWeight = FontWeight.Bold)),
                )
            }
        }
    }
}

private fun extractSurahIndex(curriculum: SalahCurriculum): List<SurahIndexEntry> {
    val out = mutableListOf<SurahIndexEntry>()
    val surahBadges = mapOf(
        "3.2-s1" to "1",
        "3.5-s3" to "2:255",
        "3.3-s1" to "105",
        "3.3-s2" to "106",
        "3.3-s3" to "107",
        "3.3-s4" to "108",
        "3.3-s5" to "109",
        "3.3-s6" to "110",
        "3.3-s7" to "111",
        "3.3-s8" to "112",
        "3.3-s9" to "113",
        "3.3-s10" to "114",
    )
    curriculum.units.flatMap { it.lessons }.forEach { lesson ->
        lesson.steps.forEachIndexed { idx, step ->
            if (step.ayahs.isNotEmpty()) {
                out.add(
                    SurahIndexEntry(
                        lessonId = lesson.id,
                        stepIndex = idx,
                        step = step,
                        badgeNum = surahBadges[step.id] ?: "${out.size + 1}",
                    ),
                )
            }
        }
    }
    return out
}

private fun extractDuaGroups(curriculum: SalahCurriculum): List<DuaSectionGroup> {
    val labels = mapOf(
        "3.1" to ("নামাজের শুরু ও রুকু-সিজদা" to "Opening, Ruku & Sujud"),
        "3.4" to ("বৈঠক ও সালামের আগে" to "Tashahhud, Durood & Closing"),
        "3.5" to ("সালামের পরের যিকির" to "Post-Salah Adhkar"),
        "3.6" to ("ওযু, আযান ও মসজিদ" to "Wudu, Adhan & Mosque"),
    )
    val groups = mutableListOf<DuaSectionGroup>()
    curriculum.units.flatMap { it.lessons }.forEach { lesson ->
        val duaSteps = lesson.steps.mapIndexedNotNull { idx, st ->
            if (st.duas.isNotEmpty()) idx to st else null
        }
        if (duaSteps.isNotEmpty()) {
            val (bn, en) = labels[lesson.id] ?: (lesson.titleBn to lesson.titleEn)
            groups.add(
                DuaSectionGroup(
                    titleBn = bn,
                    titleEn = en,
                    lessonId = lesson.id,
                    entries = duaSteps,
                ),
            )
        }
    }
    return groups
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

@DrawableRes
private fun unitIconRes(unitNumber: Int): Int = when (unitNumber) {
    1 -> R.drawable.wudu_hero_clay
    2 -> R.drawable.fard_salah_unit_clay
    3 -> R.drawable.surah_library_mushaf_clay
    4 -> R.drawable.unit_4_sunnah_clay
    5 -> R.drawable.unit_5_special_prayers_clay
    6 -> R.drawable.lesson_2_5_scale_sahw
    7 -> R.drawable.azan_bell_clay
    else -> R.drawable.wudu_hero_clay
}

private data class UnitMineralStyle(
    val bgStart: Color,
    val bgEnd: Color,
    val accent: Color,
    val border: Color,
)

private fun unitMineralBannerStyle(unitNumber: Int, isDark: Boolean): UnitMineralStyle = when (unitNumber) {
    1 -> if (isDark) {
        UnitMineralStyle(Color(0xFF152B30), Color(0xFF0E1D21), Color(0xFF7FD4E3), Color(0x287FD4E3))
    } else {
        UnitMineralStyle(Color(0xFFE5F4F7), Color(0xFFF3FAFB), Color(0xFF0E5668), Color(0x220E5668))
    }
    2 -> if (isDark) {
        UnitMineralStyle(Color(0xFF2B231B), Color(0xFF1A1511), Color(0xFFF2C194), Color(0x28F2C194))
    } else {
        UnitMineralStyle(Color(0xFFF7EDE1), Color(0xFFFDF8F2), Color(0xFF7A421D), Color(0x227A421D))
    }
    3 -> if (isDark) {
        UnitMineralStyle(Color(0xFF172B1F), Color(0xFF0F1C15), Color(0xFFA8EA3B), Color(0x28A8EA3B))
    } else {
        UnitMineralStyle(Color(0xFFE6F3E4), Color(0xFFF4FAF3), Color(0xFF14422B), Color(0x2214422B))
    }
    4 -> if (isDark) {
        UnitMineralStyle(Color(0xFF2B2416), Color(0xFF1B170F), Color(0xFFF5D27F), Color(0x28F5D27F))
    } else {
        UnitMineralStyle(Color(0xFFF8F0DC), Color(0xFFFEFBF3), Color(0xFF7D530E), Color(0x227D530E))
    }
    5 -> if (isDark) {
        UnitMineralStyle(Color(0xFF1A212D), Color(0xFF11161E), Color(0xFFB3C7EC), Color(0x28B3C7EC))
    } else {
        UnitMineralStyle(Color(0xFFEAEEF6), Color(0xFFF6F8FC), Color(0xFF2A4268), Color(0x222A4268))
    }
    6 -> if (isDark) {
        UnitMineralStyle(Color(0xFF261D29), Color(0xFF18121B), Color(0xFFD9B4E8), Color(0x28D9B4E8))
    } else {
        UnitMineralStyle(Color(0xFFF3ECF6), Color(0xFFFAF6FC), Color(0xFF5D346E), Color(0x225D346E))
    }
    7 -> if (isDark) {
        UnitMineralStyle(Color(0xFF152726), Color(0xFF0E1B1A), Color(0xFF7CE0CE), Color(0x287CE0CE))
    } else {
        UnitMineralStyle(Color(0xFFE3F4F0), Color(0xFFF3FAF8), Color(0xFF0D5B52), Color(0x220D5B52))
    }
    else -> if (isDark) {
        UnitMineralStyle(Color(0xFF172B1F), Color(0xFF0F1C15), Color(0xFFA8EA3B), Color(0x28A8EA3B))
    } else {
        UnitMineralStyle(Color(0xFFE6F3E4), Color(0xFFF4FAF3), Color(0xFF14422B), Color(0x2214422B))
    }
}

@DrawableRes
private fun lessonIconRes(lessonId: String): Int = when (lessonId) {
    "1.1" -> R.drawable.taharah_importance_clay
    "1.2" -> R.drawable.learn_1_2_wudu_steps
    "1.3" -> R.drawable.learn_1_3_wudu_nullifiers
    "2.0" -> R.drawable.learn_1_1_conditions
    "2.1" -> R.drawable.learn_2_1_postures
    "2.2" -> R.drawable.learn_2_2_fajr_2rakah
    "2.3" -> R.drawable.learn_2_3_maghrib_3rakah
    "2.4" -> R.drawable.learn_2_4_four_rakah
    "2.5" -> R.drawable.learn_2_5_mistakes
    "3.1" -> R.drawable.learn_3_1_adhkar
    "3.2" -> R.drawable.learn_3_2_fatihah
    "3.3" -> R.drawable.learn_3_3_short_surahs
    "3.4" -> R.drawable.learn_3_4_closing
    "3.5" -> R.drawable.learn_3_5_post_salah_clay
    "3.6" -> R.drawable.learn_3_6_daily_duas_clay
    "4.1" -> R.drawable.unit_4_sunnah_clay
    "4.2" -> R.drawable.learn_2_2_fajr_2rakah
    "4.3" -> R.drawable.learn_2_4_four_rakah
    "4.4" -> R.drawable.lesson_2_5_scale_sahw
    "5.1" -> R.drawable.unit_5_special_prayers_clay
    "5.2" -> R.drawable.home_sanctuary_lantern_clay
    "5.3" -> R.drawable.calendar_hijri_clay
    "5.4" -> R.drawable.learn_3_5_post_salah_clay
    "6.1" -> R.drawable.pose_qiyam
    "6.2" -> R.drawable.calendar_hijri_clay
    "6.3" -> R.drawable.learn_2_4_four_rakah
    "6.4" -> R.drawable.lesson_2_5_scale_sahw
    "6.5" -> R.drawable.kaaba_qibla_clay
    "6.6" -> R.drawable.lesson_1_1_purity
    "7.1" -> R.drawable.azan_bell_clay
    "7.2" -> R.drawable.jummah_minbar_clay
    "7.3" -> R.drawable.learn_3_6_daily_duas_clay
    "7.4" -> R.drawable.home_sanctuary_lantern_clay
    else -> R.drawable.wudu_hero_clay
}

@DrawableRes
private fun stepIllustrationOrNull(assetName: String): Int? = when (assetName) {
    "pose_takbir" -> R.drawable.pose_takbir
    "pose_qiyam" -> R.drawable.pose_qiyam
    "pose_ruku" -> R.drawable.pose_ruku
    "pose_qawmah" -> R.drawable.pose_qawmah
    "pose_sujud" -> R.drawable.pose_sujud
    "pose_tashahhud" -> R.drawable.pose_tashahhud
    "pose_salam" -> R.drawable.pose_salam
    "pose_woman_takbir" -> R.drawable.pose_woman_takbir
    "pose_woman_qiyam" -> R.drawable.pose_woman_qiyam
    "pose_woman_ruku" -> R.drawable.pose_woman_ruku
    "pose_woman_qawmah" -> R.drawable.pose_woman_qawmah
    "pose_woman_sujud" -> R.drawable.pose_woman_sujud
    "pose_woman_tashahhud" -> R.drawable.pose_woman_tashahhud
    "pose_woman_salam" -> R.drawable.pose_woman_salam
    "wudu_step_1_hands_wrists" -> R.drawable.wudu_step_1_hands_wrists
    "wudu_step_2_mouth" -> R.drawable.wudu_step_2_mouth
    "wudu_step_3_nose" -> R.drawable.wudu_step_3_nose
    "wudu_step_4_face" -> R.drawable.wudu_step_4_face
    "wudu_step_5_arms_elbows" -> R.drawable.wudu_step_5_arms_elbows
    "wudu_step_6_masah_head_ears" -> R.drawable.wudu_step_6_masah_head_ears
    "wudu_step_7_feet_ankles" -> R.drawable.wudu_step_7_feet_ankles
    "wudu_woman_mouth" -> R.drawable.wudu_woman_mouth
    "wudu_woman_nose" -> R.drawable.wudu_woman_nose
    "wudu_woman_face" -> R.drawable.wudu_woman_face
    "wudu_woman_masah" -> R.drawable.wudu_woman_masah
    "taharah_importance_clay" -> R.drawable.taharah_importance_clay
    "ghusl_purification_clay" -> R.drawable.ghusl_purification_clay
    "nullifier_excretion_clay" -> R.drawable.nullifier_excretion_clay
    "nullifier_flowing_drop_clay" -> R.drawable.nullifier_flowing_drop_clay
    "nullifier_vomit_clay" -> R.drawable.nullifier_vomit_clay
    "nullifier_faint_laughter_clay" -> R.drawable.nullifier_faint_laughter_clay
    "unit_4_sunnah_clay" -> R.drawable.unit_4_sunnah_clay
    "unit_5_special_prayers_clay" -> R.drawable.unit_5_special_prayers_clay
    "lesson_1_1_purity" -> R.drawable.lesson_1_1_purity
    "lesson_1_1_satr" -> R.drawable.lesson_1_1_satr
    "kaaba_qibla_clay" -> R.drawable.kaaba_qibla_clay
    "lesson_1_1_niyyah" -> R.drawable.lesson_1_1_niyyah
    "wudu_hero_clay" -> R.drawable.wudu_hero_clay
    "lesson_1_2_mouth_nose" -> R.drawable.lesson_1_2_mouth_nose
    "lesson_1_2_wash_limbs" -> R.drawable.lesson_1_2_wash_limbs
    "lesson_1_2_masah" -> R.drawable.lesson_1_2_masah
    "learn_1_2_wudu_steps" -> R.drawable.learn_1_2_wudu_steps
    "learn_1_3_wudu_nullifiers" -> R.drawable.learn_1_3_wudu_nullifiers
    "lesson_1_3_sleep" -> R.drawable.lesson_1_3_sleep
    "lesson_1_3_valid_shield" -> R.drawable.lesson_1_3_valid_shield
    "learn_2_3_maghrib_3rakah" -> R.drawable.learn_2_3_maghrib_3rakah
    "learn_2_2_fajr_2rakah" -> R.drawable.learn_2_2_fajr_2rakah
    "learn_2_1_postures" -> R.drawable.learn_2_1_postures
    "learn_2_4_four_rakah" -> R.drawable.learn_2_4_four_rakah
    "sunrise_clay" -> R.drawable.sunrise_clay
    "isha_night_clay" -> R.drawable.isha_night_clay
    "home_sanctuary_lantern_clay" -> R.drawable.home_sanctuary_lantern_clay
    "calendar_hijri_clay" -> R.drawable.calendar_hijri_clay
    "learn_2_5_mistakes" -> R.drawable.learn_2_5_mistakes
    "lesson_2_5_scale_sahw" -> R.drawable.lesson_2_5_scale_sahw
    "learn_3_5_post_salah_clay" -> R.drawable.learn_3_5_post_salah_clay
    "learn_3_6_daily_duas_clay" -> R.drawable.learn_3_6_daily_duas_clay
    "azan_bell_clay" -> R.drawable.azan_bell_clay
    "jummah_minbar_clay" -> R.drawable.jummah_minbar_clay
    else -> null
}

@Composable
private fun CompactGenderTogglePill(
    selected: LearnerGender,
    isBn: Boolean,
    onSelect: (LearnerGender) -> Unit,
) {
    val theme = LocalMuqimeTheme.current
    val palette = theme.palette
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(MuqimeRadius.pill))
            .background(palette.surfaceRecessed)
            .padding(3.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        listOf(
            LearnerGender.MEN to if (isBn) "পুরুষ" else "Men",
            LearnerGender.WOMEN to if (isBn) "নারী" else "Women",
        ).forEach { (gender, label) ->
            val active = selected == gender
            Box(
                modifier = Modifier
                    .heightIn(min = 36.dp)
                    .clip(RoundedCornerShape(MuqimeRadius.pill))
                    .background(if (active) palette.brandPine else Color.Transparent)
                    .clickable(role = Role.RadioButton) { onSelect(gender) }
                    .padding(horizontal = 11.dp, vertical = 6.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = label,
                    maxLines = 1,
                    softWrap = false,
                    style = banglaStyle(
                        TextStyle(
                            color = if (active) palette.onBrandPine else palette.secondaryText,
                            fontSize = theme.chromeSp(13.5f, minFloorSp = 13f),
                            fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                        ),
                    ),
                )
            }
        }
    }
}

@Composable
private fun WomenRuleCalloutBlock(
    title: String,
    body: String,
    points: List<String>,
) {
    val theme = LocalMuqimeTheme.current
    val palette = theme.palette
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
            .clip(RoundedCornerShape(14.dp))
            .background(
                if (theme.isDark) Color(0xFF172620) else palette.badgeSage.copy(alpha = 0.55f),
            )
            .padding(horizontal = 14.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Box(
            modifier = Modifier
                .width(3.5.dp)
                .fillMaxHeight()
                .clip(CircleShape)
                .background(palette.brandPine),
        )
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(
                text = title,
                style = banglaStyle(
                    TextStyle(
                        color = palette.brandPine,
                        fontSize = theme.sp(14.5f),
                        fontWeight = FontWeight.Bold,
                    ),
                ),
            )
            Text(
                text = body,
                style = banglaStyle(
                    TextStyle(
                        color = palette.onSurface,
                        fontSize = theme.sp(14.5f),
                        lineHeight = theme.sp(23f),
                    ),
                ),
            )
            points.forEach { pt ->
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.Top,
                ) {
                    Text(
                        text = "•",
                        color = palette.brandPine,
                        fontWeight = FontWeight.Bold,
                        fontSize = theme.sp(15f),
                    )
                    Text(
                        text = pt,
                        style = banglaStyle(
                            TextStyle(
                                color = palette.secondaryText,
                                fontSize = theme.sp(14f),
                                lineHeight = theme.sp(21.5f),
                            ),
                        ),
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

@Composable
private fun SinglePageScrollLessonView(
    lesson: SalahLesson,
    curriculum: SalahCurriculum?,
    isBn: Boolean,
    scriptStyle: QuranScriptStyle,
    showIkhtilafDefault: Boolean,
    learnerGender: LearnerGender,
    showGenderSwitcher: Boolean,
    onChangeLearnerGender: (LearnerGender) -> Unit,
    onBack: () -> Unit,
    onComplete: () -> Unit,
    onOpenOfflineAudioSettings: (() -> Unit)?,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val theme = LocalMuqimeTheme.current
    val palette = theme.palette
    val haptics = LocalHapticFeedback.current
    val motionEnabled = MuqimeMotion.rememberEnabled()
    val quranFont = remember(scriptStyle) {
        FontFamily(
            Font(
                if (scriptStyle == QuranScriptStyle.INDOPAK) R.font.indopak_quran else R.font.amiri_quran,
            ),
        )
    }

    // Unified offline audio controller across all inline Arabic phrases on this single page
    val allPageTracks = remember(lesson.id) {
        lesson.steps.flatMap { step ->
            step.inlinePhrases.mapNotNull { phrase ->
                val key = phrase.audioAsset
                if (!key.isNullOrBlank()) AssetAudioTrack(phrase.id, key, phrase.labelBn, phrase.labelEn) else null
            }
        }
    }
    val pageAudio = remember(lesson.id, allPageTracks) {
        DuaAudioController(context = context, tracks = allPageTracks)
    }
    val surahScope = rememberCoroutineScope()
    val inlineSurahStepsById = remember(curriculum, lesson.id) {
        val neededIds = lesson.steps.mapNotNull { it.inlineSurahStepId }.toSet()
        if (neededIds.isEmpty()) emptyMap()
        else curriculum?.units
            ?.flatMap { it.lessons }
            ?.flatMap { it.steps }
            ?.filter { it.id in neededIds }
            ?.associateBy { it.id }
            .orEmpty()
    }
    val primaryInlineSurahStep = remember(inlineSurahStepsById) {
        inlineSurahStepsById.values.firstOrNull()
    }
    val inlineSurahAudio = remember(lesson.id, primaryInlineSurahStep?.id) {
        primaryInlineSurahStep?.let {
            SurahAudioController(context = context, ayahs = it.ayahs, scope = surahScope)
        }
    }
    DisposableEffect(lesson.id) {
        onDispose {
            pageAudio.release()
            inlineSurahAudio?.release()
        }
    }
    val audioState = pageAudio.state

    val hasSemanticGroups = remember(lesson.id) {
        lesson.steps.any { !it.sectionGroup.isNullOrBlank() }
    }
    val walkthroughSteps = remember(lesson.id, lesson.steps) {
        lesson.steps.filter { it.masbuqScenarios.isEmpty() }
    }
    val scope = rememberCoroutineScope()
    val scrollListState = rememberLazyListState()
    val jumpStripState = rememberLazyListState()
    val totalScrollItems = lesson.steps.size + if (!lesson.summaryTitleBn.isNullOrBlank()) 1 else 0
    val activeJumpIndex by remember(totalScrollItems) {
        derivedStateOf {
            scrollListState.firstVisibleItemIndex.coerceIn(0, (totalScrollItems - 1).coerceAtLeast(0))
        }
    }
    val scrollProgress by remember(totalScrollItems) {
        derivedStateOf {
            if (totalScrollItems <= 1) 1f
            else ((activeJumpIndex + 1f) / totalScrollItems.toFloat()).coerceIn(0.08f, 1f)
        }
    }
    LaunchedEffect(activeJumpIndex) {
        if (!hasSemanticGroups && lesson.steps.size >= 3) {
            jumpStripState.animateScrollToItem(activeJumpIndex.coerceAtLeast(0))
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp, vertical = 10.dp),
    ) {
        // Sticky Clean Top Header (Back + Title + Optional Men/Women Switcher)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.size(48.dp),
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = if (isBn) "ফিরে যান" else "Back",
                    tint = palette.onSurface,
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (isBn) lesson.titleBn else lesson.titleEn,
                    style = banglaStyle(
                        TextStyle(
                            color = palette.onSurface,
                            fontSize = theme.sp(18.5f),
                            fontWeight = FontWeight.Bold,
                        ),
                    ),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = if (isBn) {
                        "${toBnDigits(lesson.durationMin)} মিনিট · এক-পেইজ পূর্ণ গাইড"
                    } else {
                        "${lesson.durationMin} min · Complete single-page guide"
                    },
                    style = banglaTabularStyle(
                        TextStyle(
                            color = palette.mutedText,
                            fontSize = theme.sp(13.5f),
                        ),
                    ),
                )
            }
            if (showGenderSwitcher) {
                CompactGenderTogglePill(
                    selected = learnerGender,
                    isBn = isBn,
                    onSelect = { next ->
                        if (next != learnerGender) {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onChangeLearnerGender(next)
                        }
                    },
                )
            }
        }

        // Live Sticky Scroll Progress Line
        LinearProgressIndicator(
            progress = { scrollProgress },
            modifier = Modifier
                .fillMaxWidth()
                .height(3.dp)
                .clip(CircleShape),
            color = palette.brandPine,
            trackColor = palette.surfaceRecessed,
            drawStopIndicator = {},
        )

        // Sticky 1-Tap Step Jump Strip for multi-step single-page guides (Wudu, Taharah, Shurut, Postures)
        if (!hasSemanticGroups && lesson.steps.size >= 3) {
            LazyRow(
                state = jumpStripState,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp, bottom = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                itemsIndexed(lesson.steps, key = { _, st -> "jump_${st.id}" }) { idx, st ->
                    val isCurrent = activeJumpIndex == idx
                    val shortTitle = (if (isBn) st.headingBn else st.headingEn)
                        .replace(Regex("^[০-৯0-9]+\\.\\s*"), "")
                        .substringBefore(" (")
                        .substringBefore(" —")
                        .trim()
                        .let { if (it.length > 16) it.take(15).trimEnd() + "…" else it }
                    val numPrefix = if (isBn) "${toBnDigits(idx + 1)}." else "${idx + 1}."
                    Box(
                        modifier = Modifier
                            .heightIn(min = 36.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .background(if (isCurrent) palette.brandPine else palette.surfaceRecessed)
                            .clickable(role = Role.Tab) {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                scope.launch { scrollListState.animateScrollToItem(idx) }
                            }
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "$numPrefix $shortTitle",
                            maxLines = 1,
                            softWrap = false,
                            style = banglaTabularStyle(
                                TextStyle(
                                    color = if (isCurrent) palette.onBrandPine else palette.secondaryText,
                                    fontSize = theme.chromeSp(13.5f, minFloorSp = 13f),
                                    fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Medium,
                                ),
                            ),
                        )
                    }
                }
                if (!lesson.summaryTitleBn.isNullOrBlank()) {
                    item(key = "jump_summary") {
                        val isCurrent = activeJumpIndex >= lesson.steps.size
                        Box(
                            modifier = Modifier
                                .heightIn(min = 36.dp)
                                .clip(RoundedCornerShape(999.dp))
                                .background(if (isCurrent) palette.brandPine else palette.surfaceRecessed)
                                .clickable(role = Role.Tab) {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    scope.launch { scrollListState.animateScrollToItem(lesson.steps.size) }
                                }
                                .padding(horizontal = 12.dp, vertical = 6.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = if (isBn) "এক নজরে" else "Summary",
                                maxLines = 1,
                                softWrap = false,
                                style = banglaStyle(
                                    TextStyle(
                                        color = if (isCurrent) palette.onBrandPine else palette.secondaryText,
                                        fontSize = theme.chromeSp(13.5f, minFloorSp = 13f),
                                        fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Medium,
                                    ),
                                ),
                            )
                        }
                    }
                }
            }
        }

        HorizontalDivider(thickness = 1.dp, color = palette.hairline)

        LazyColumn(
            state = scrollListState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(top = 14.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            if (hasSemanticGroups) {
                // Semantic 2-Color Section Layout (Lesson 1.3 Wudu Nullifiers & Lesson 2.5 Salah Invalidators)
                val breaksSteps = lesson.steps.filter { it.sectionGroup == "breaks" }
                val safeSteps = lesson.steps.filter { it.sectionGroup == "safe" }
                val isSalahInvalidators = lesson.id == "2.5"

                if (breaksSteps.isNotEmpty()) {
                    item(key = "grp_breaks_header") {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(palette.destructiveBg.copy(alpha = if (theme.isDark) 0.55f else 0.72f))
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(4.dp)
                                    .height(20.dp)
                                    .clip(CircleShape)
                                    .background(palette.destructiveInk),
                            )
                            Text(
                                text = if (isSalahInvalidators) {
                                    if (isBn) "যেসব কারণে নামাজ ভেঙে যায় (পুনরায় পড়তে হবে)" else "What Invalidates Salah (Must Restart)"
                                } else {
                                    if (isBn) {
                                        "যেসব কারণে ওযু ভেঙে যায় (${toBnDigits(breaksSteps.size)}টি মূল কারণ)"
                                    } else {
                                        "What Breaks Wudu (${breaksSteps.size} Core Nullifiers)"
                                    }
                                },
                                style = banglaStyle(
                                    TextStyle(
                                        color = palette.destructiveInk,
                                        fontSize = theme.sp(15.5f),
                                        fontWeight = FontWeight.Bold,
                                    ),
                                ),
                            )
                        }
                    }

                    itemsIndexed(breaksSteps, key = { _, st -> "null_break_${st.id}" }) { idx, step ->
                        SemanticNullifierRow(
                            step = step,
                            isWarning = true,
                            isBn = isBn,
                            showIkhtilafDefault = showIkhtilafDefault,
                            motionEnabled = motionEnabled,
                            showTopDivider = idx > 0,
                        )
                    }
                }

                if (safeSteps.isNotEmpty()) {
                    item(key = "grp_safe_header") {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 6.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(palette.badgeSage.copy(alpha = if (theme.isDark) 0.55f else 0.72f))
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(4.dp)
                                    .height(20.dp)
                                    .clip(CircleShape)
                                    .background(palette.brandPine),
                            )
                            Text(
                                text = if (isSalahInvalidators) {
                                    if (isBn) "সাহু সিজদার মূলনীতি ও সাধারণ ভুল (প্রশান্ত থাকুন)" else "Sajdah al-Sahw & Common Beginner Mistakes"
                                } else {
                                    if (isBn) "যেসব কাজে ওযু ভাঙে না (নিশ্চিন্ত থাকুন)" else "What Does NOT Break Wudu"
                                },
                                style = banglaStyle(
                                    TextStyle(
                                        color = palette.onBadgeSage,
                                        fontSize = theme.sp(15.5f),
                                        fontWeight = FontWeight.Bold,
                                    ),
                                ),
                            )
                        }
                    }

                    itemsIndexed(safeSteps, key = { _, st -> "null_safe_${st.id}" }) { idx, step ->
                        SemanticNullifierRow(
                            step = step,
                            isWarning = false,
                            isBn = isBn,
                            showIkhtilafDefault = showIkhtilafDefault,
                            motionEnabled = motionEnabled,
                            showTopDivider = idx > 0,
                        )
                    }
                }
            } else {
                // Continuous Visual Step-by-Step Timeline on One Seamless Page
                itemsIndexed(lesson.steps, key = { _, st -> "scroll_step_${st.id}" }) { idx, step ->
                    val stepInlineSurah = step.inlineSurahStepId?.let { inlineSurahStepsById[it] }
                    ScrollTimelineStepSection(
                        stepIndex = idx,
                        totalSteps = lesson.steps.size,
                        lessonId = lesson.id,
                        step = step,
                        inlineSurahStep = stepInlineSurah,
                        inlineSurahAudio = if (stepInlineSurah?.id == primaryInlineSurahStep?.id) inlineSurahAudio else null,
                        isBn = isBn,
                        scriptStyle = scriptStyle,
                        quranFont = quranFont,
                        learnerGender = learnerGender,
                        showIkhtilafDefault = showIkhtilafDefault,
                        motionEnabled = motionEnabled,
                        allPageTracks = allPageTracks,
                        audioState = audioState,
                        onToggleTrack = { tr ->
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            inlineSurahAudio?.stop()
                            pageAudio.toggleTrack(tr)
                        },
                        onStopPageAudio = { pageAudio.stop() },
                        onOpenOfflineAudioSettings = onOpenOfflineAudioSettings,
                    )
                }
            }

            // Interactive Step-by-Step Visual Walkthrough & Active-Recall Simulator
            if (!hasSemanticGroups && walkthroughSteps.size >= 3) {
                item(key = "lesson_visual_walkthrough") {
                    LessonVisualWalkthroughPlayer(
                        lessonId = lesson.id,
                        steps = walkthroughSteps,
                        isBn = isBn,
                        scriptStyle = scriptStyle,
                        quranFont = quranFont,
                        learnerGender = learnerGender,
                        motionEnabled = motionEnabled,
                        allPageTracks = allPageTracks,
                        audioState = audioState,
                        onToggleTrack = { tr ->
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            inlineSurahAudio?.stop()
                            pageAudio.toggleTrack(tr)
                        },
                    )
                }
            }

            // Bottom Quick-Summary Recap Block ("এক নজরে পূর্ণ ওযু" / "এক নজরে পবিত্রতা")
            val sumTitle = if (isBn) lesson.summaryTitleBn else lesson.summaryTitleEn
            val sumHighlight = if (isBn) lesson.summaryHighlightBn else lesson.summaryHighlightEn
            val sumPoints = if (isBn) lesson.summaryPointsBn else lesson.summaryPointsEn
            if (!sumTitle.isNullOrBlank()) {
                item(key = "lesson_summary_recap") {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 6.dp),
                        shape = RoundedCornerShape(20.dp),
                        color = if (theme.isDark) Color(0xFF15241B) else Color(0xFFEBF3EA),
                        border = BorderStroke(1.dp, palette.hairline),
                        shadowElevation = 0.dp,
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Text(
                                text = sumTitle,
                                style = banglaStyle(
                                    TextStyle(
                                        color = palette.brandPine,
                                        fontSize = theme.sp(17.5f),
                                        fontWeight = FontWeight.Bold,
                                    ),
                                ),
                            )
                            if (!sumHighlight.isNullOrBlank()) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(IntrinsicSize.Min)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(palette.badgePeach.copy(alpha = if (theme.isDark) 0.7f else 0.9f))
                                        .padding(horizontal = 12.dp, vertical = 10.dp),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .width(3.dp)
                                            .fillMaxHeight()
                                            .clip(CircleShape)
                                            .background(palette.onBadgePeach),
                                    )
                                    Text(
                                        text = sumHighlight,
                                        style = banglaStyle(
                                            TextStyle(
                                                color = palette.onBadgePeach,
                                                fontSize = theme.sp(14.5f),
                                                fontWeight = FontWeight.SemiBold,
                                                lineHeight = theme.sp(22f),
                                            ),
                                        ),
                                    )
                                }
                            }
                            sumPoints.forEach { pt ->
                                Text(
                                    text = pt,
                                    style = banglaStyle(
                                        TextStyle(
                                            color = palette.onSurface,
                                            fontSize = theme.sp(14.5f),
                                            lineHeight = theme.sp(22.5f),
                                        ),
                                    ),
                                )
                            }
                        }
                    }
                }
            }

            // Full-Width Primary Completion CTA at bottom of single-page flow
            item(key = "single_page_complete_cta") {
                Button(
                    onClick = {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onComplete()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp)
                        .heightIn(min = 52.dp),
                    contentPadding = MuqimeButtonContentPadding,
                    shape = RoundedCornerShape(MuqimeRadius.pill),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = palette.primary,
                        contentColor = palette.onPrimary,
                    ),
                ) {
                    Text(
                        text = if (isBn) "পাঠ সম্পন্ন করুন" else "Complete Lesson",
                        maxLines = 1,
                        softWrap = false,
                        style = banglaStyle(
                            TextStyle(
                                fontSize = theme.chromeSp(15.5f),
                                fontWeight = FontWeight.Bold,
                            ),
                        ),
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun LessonVisualWalkthroughPlayer(
    lessonId: String,
    steps: List<SalahStep>,
    isBn: Boolean,
    scriptStyle: QuranScriptStyle,
    quranFont: FontFamily,
    learnerGender: LearnerGender,
    motionEnabled: Boolean,
    allPageTracks: List<AssetAudioTrack>,
    audioState: DuaAudioState,
    onToggleTrack: (AssetAudioTrack) -> Unit,
) {
    if (steps.isEmpty()) return
    val theme = LocalMuqimeTheme.current
    val palette = theme.palette
    val haptics = LocalHapticFeedback.current

    var rawIdx by rememberSaveable(lessonId) { mutableIntStateOf(0) }
    val activeIdx = rawIdx.coerceIn(0, steps.lastIndex)
    var isRecallMode by rememberSaveable(lessonId) { mutableStateOf(false) }
    var isRevealed by remember(lessonId, activeIdx, isRecallMode) { mutableStateOf(false) }
    var isAutoPlaying by remember(lessonId) { mutableStateOf(false) }

    LaunchedEffect(isAutoPlaying, activeIdx, isRecallMode, steps.size) {
        if (isAutoPlaying && !isRecallMode) {
            delay(3500L)
            if (activeIdx < steps.lastIndex) {
                rawIdx = activeIdx + 1
            } else {
                isAutoPlaying = false
            }
        }
    }

    val activeStep = steps[activeIdx]
    val firstPhrase = activeStep.inlinePhrases.firstOrNull()
    val firstTrack = firstPhrase?.let { ph -> allPageTracks.firstOrNull { it.id == ph.id } }
    val isTrackPlaying = firstTrack != null && audioState.activeTrackId == firstTrack.id && audioState.isPlaying

    val stageGlowColor = if (theme.isDark) Color(0xFF28543B) else Color(0xFFD6ECD2)
    val surfaceBg = if (theme.isDark) Color(0xFF111D16) else Color(0xFFF3F7F1)

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 6.dp),
        shape = RoundedCornerShape(22.dp),
        color = surfaceBg,
        border = BorderStroke(1.dp, palette.hairline),
        shadowElevation = 0.dp,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // Header + Watch / Recall Mode Segmented Pill
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = if (isBn) "ধাপে ধাপে অনুশীলন" else "Step Walkthrough",
                        style = banglaStyle(
                            TextStyle(
                                color = palette.brandPine,
                                fontSize = theme.sp(17.5f),
                                fontWeight = FontWeight.Bold,
                            ),
                        ),
                    )
                    Text(
                        text = if (isBn) {
                            if (isRecallMode) "ছবি দেখে ধাপ ও দোয়া মনে করুন" else "শুরু থেকে শেষ পর্যন্ত এক নজরে দেখুন"
                        } else {
                            if (isRecallMode) "Look at the visual & recall the step" else "Step through every position in order"
                        },
                        style = banglaStyle(
                            TextStyle(
                                color = palette.secondaryText,
                                fontSize = theme.sp(14f),
                            ),
                        ),
                    )
                }

                // Compact Watch vs Recall Mode Toggle
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(palette.surfaceRecessed)
                        .border(1.dp, palette.hairline, RoundedCornerShape(999.dp))
                        .padding(3.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    val watchSelected = !isRecallMode
                    Box(
                        modifier = Modifier
                            .heightIn(min = 38.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .background(if (watchSelected) palette.brandPine else Color.Transparent)
                            .clickable(role = Role.Tab) {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                isRecallMode = false
                            }
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = if (isBn) "দেখুন" else "Watch",
                            maxLines = 1,
                            softWrap = false,
                            style = banglaStyle(
                                TextStyle(
                                    color = if (watchSelected) palette.onBrandPine else palette.secondaryText,
                                    fontSize = theme.chromeSp(14f),
                                    fontWeight = if (watchSelected) FontWeight.Bold else FontWeight.Medium,
                                ),
                            ),
                        )
                    }
                    val recallSelected = isRecallMode
                    Box(
                        modifier = Modifier
                            .heightIn(min = 38.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .background(if (recallSelected) palette.brandPine else Color.Transparent)
                            .clickable(role = Role.Tab) {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                isAutoPlaying = false
                                isRecallMode = true
                            }
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = if (isBn) "মুখস্থ" else "Recall",
                            maxLines = 1,
                            softWrap = false,
                            style = banglaStyle(
                                TextStyle(
                                    color = if (recallSelected) palette.onBrandPine else palette.secondaryText,
                                    fontSize = theme.chromeSp(14f),
                                    fontWeight = if (recallSelected) FontWeight.Bold else FontWeight.Medium,
                                ),
                            ),
                        )
                    }
                }
            }

            // Step Counter + Rule Badge Row
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(palette.brandPine.copy(alpha = if (theme.isDark) 0.22f else 0.12f))
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                ) {
                    Text(
                        text = if (isBn) {
                            "ধাপ ${toBnDigits(activeIdx + 1)} / ${toBnDigits(steps.size)}"
                        } else {
                            "Step ${activeIdx + 1} / ${steps.size}"
                        },
                        maxLines = 1,
                        softWrap = false,
                        style = banglaTabularStyle(
                            TextStyle(
                                color = palette.brandPine,
                                fontSize = theme.chromeSp(14f),
                                fontWeight = FontWeight.Bold,
                            ),
                        ),
                    )
                }
                val badgeText = if (isBn) activeStep.ruleBadgeBn else activeStep.ruleBadgeEn
                if (!badgeText.isNullOrBlank() && (!isRecallMode || isRevealed)) {
                    val (badgeBg, badgeFg) = when (activeStep.ruleBadgeTone) {
                        "fard" -> palette.badgePeach to palette.onBadgePeach
                        "warning" -> palette.destructiveBg to palette.destructiveInk
                        else -> palette.badgeSage to palette.onBadgeSage
                    }
                    MuqimePillBadge(
                        text = badgeText,
                        backgroundColor = badgeBg,
                        contentColor = badgeFg,
                        cornerRadius = 10.dp,
                        horizontalPadding = 10.dp,
                        verticalPadding = 4.dp,
                    )
                }
            }

            // Unboxed Visual Stage with Smooth Crossfade & Soft Ambient Glow
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(196.dp),
                contentAlignment = Alignment.Center,
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawRect(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                stageGlowColor.copy(alpha = if (theme.isDark) 0.45f else 0.65f),
                                Color.Transparent,
                            ),
                            center = Offset(size.width / 2f, size.height * 0.54f),
                            radius = size.minDimension * 0.65f,
                        ),
                    )
                }

                AnimatedContent(
                    targetState = Pair(activeIdx, learnerGender),
                    transitionSpec = {
                        if (motionEnabled) {
                            fadeIn(tween(220)) togetherWith fadeOut(tween(160))
                        } else {
                            fadeIn(tween(0)) togetherWith fadeOut(tween(0))
                        }
                    },
                    label = "walkthrough_visual_crossfade",
                ) { (idx, gender) ->
                    val st = steps[idx.coerceIn(0, steps.lastIndex)]
                    val assetKey = if (gender == LearnerGender.WOMEN && !st.womanIllustrationAsset.isNullOrBlank()) {
                        st.womanIllustrationAsset
                    } else {
                        st.illustrationAsset
                    }
                    val visualRes = assetKey?.let { stepIllustrationOrNull(it) } ?: lessonIconRes(lessonId)
                    Image(
                        painter = painterResource(id = visualRes),
                        contentDescription = if (isBn) st.headingBn else st.headingEn,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                    )
                }
            }

            // Tappable Horizontal Step Indicator Capsules
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                steps.indices.forEach { idx ->
                    val isCurrent = idx == activeIdx
                    val isVisited = idx < activeIdx
                    Box(
                        modifier = Modifier
                            .padding(horizontal = 3.dp)
                            .height(8.dp)
                            .width(if (isCurrent) 22.dp else 8.dp)
                            .clip(CircleShape)
                            .background(
                                when {
                                    isCurrent -> palette.brandPine
                                    isVisited -> palette.brandPine.copy(alpha = 0.42f)
                                    else -> palette.hairline
                                },
                            )
                            .clickable(role = Role.Tab) {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                isAutoPlaying = false
                                rawIdx = idx
                            },
                    )
                }
            }

            HorizontalDivider(thickness = 1.dp, color = palette.hairline)

            // Cue / Active-Recall Content Area
            if (isRecallMode && !isRevealed) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.VisibilityOff,
                            contentDescription = null,
                            tint = palette.secondaryText,
                            modifier = Modifier.size(18.dp),
                        )
                        Text(
                            text = if (isBn) {
                                "এই ধাপের নাম ও দোয়া মনে করার চেষ্টা করুন"
                            } else {
                                "Try to recall this step's name and dua"
                            },
                            textAlign = TextAlign.Center,
                            style = banglaStyle(
                                TextStyle(
                                    color = palette.secondaryText,
                                    fontSize = theme.sp(14.5f),
                                ),
                            ),
                        )
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(MuqimeRadius.pill))
                            .background(palette.primary)
                            .tactileClickable(role = Role.Button) {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                isRevealed = true
                            }
                            .padding(horizontal = 18.dp, vertical = 12.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Visibility,
                                contentDescription = null,
                                tint = palette.onPrimary,
                                modifier = Modifier.size(18.dp),
                            )
                            Text(
                                text = if (isBn) "উত্তর দেখুন" else "Reveal Answer",
                                maxLines = 1,
                                softWrap = false,
                                style = banglaStyle(
                                    TextStyle(
                                        color = palette.onPrimary,
                                        fontSize = theme.chromeSp(15f),
                                        fontWeight = FontWeight.Bold,
                                    ),
                                ),
                            )
                        }
                    }
                }
            } else {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = if (isBn) activeStep.headingBn else activeStep.headingEn,
                        style = banglaStyle(
                            TextStyle(
                                color = palette.onSurface,
                                fontSize = theme.sp(17.5f),
                                fontWeight = FontWeight.Bold,
                                lineHeight = theme.sp(25f),
                            ),
                        ),
                    )
                    val shortCue = remember(activeStep.id, isBn) {
                        val firstStage = activeStep.actionStages.firstOrNull()
                        if (firstStage != null) {
                            if (isBn) firstStage.titleBn else firstStage.titleEn
                        } else {
                            val body = if (isBn) activeStep.bodyBn else activeStep.bodyEn
                            val sep = if (isBn) '।' else '.'
                            val firstSentence = body.substringBefore(sep).trim()
                            if (firstSentence.isNotBlank()) "$firstSentence$sep" else body
                        }
                    }
                    Text(
                        text = shortCue,
                        style = banglaStyle(
                            TextStyle(
                                color = palette.secondaryText,
                                fontSize = theme.sp(14.5f),
                                lineHeight = theme.sp(22.5f),
                            ),
                        ),
                    )

                    if (firstPhrase != null) {
                        val arabicText = if (scriptStyle == QuranScriptStyle.INDOPAK && firstPhrase.arabicIndopak.isNotBlank()) {
                            firstPhrase.arabicIndopak
                        } else {
                            firstPhrase.arabic
                        }
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(palette.surfaceRecessed.copy(alpha = if (isTrackPlaying) 0.9f else 0.6f))
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(
                                    text = if (isBn) firstPhrase.labelBn else firstPhrase.labelEn,
                                    style = banglaStyle(
                                        TextStyle(
                                            color = palette.brandPine,
                                            fontSize = theme.sp(14f),
                                            fontWeight = FontWeight.SemiBold,
                                        ),
                                    ),
                                    modifier = Modifier.weight(1f).padding(end = 8.dp),
                                )
                                if (firstTrack != null) {
                                    Row(
                                        modifier = Modifier
                                            .heightIn(min = 38.dp)
                                            .clip(RoundedCornerShape(999.dp))
                                            .background(if (isTrackPlaying) palette.brandPine else palette.surfaceCard)
                                            .clickable(role = Role.Button) { onToggleTrack(firstTrack) }
                                            .padding(horizontal = 12.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    ) {
                                        Icon(
                                            imageVector = if (isTrackPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                            contentDescription = if (isBn) "শুনুন" else "Listen",
                                            tint = if (isTrackPlaying) palette.onBrandPine else palette.onSurface,
                                            modifier = Modifier.size(16.dp),
                                        )
                                        Text(
                                            text = if (isTrackPlaying) {
                                                if (isBn) "চলছে" else "Playing"
                                            } else {
                                                if (isBn) "শুনুন" else "Listen"
                                            },
                                            maxLines = 1,
                                            softWrap = false,
                                            style = banglaStyle(
                                                TextStyle(
                                                    color = if (isTrackPlaying) palette.onBrandPine else palette.onSurface,
                                                    fontSize = theme.chromeSp(14f),
                                                    fontWeight = FontWeight.Bold,
                                                ),
                                            ),
                                        )
                                    }
                                }
                            }
                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                Text(
                                    text = arabicText,
                                    modifier = Modifier.fillMaxWidth(),
                                    textAlign = TextAlign.Right,
                                    style = TextStyle(
                                        fontFamily = quranFont,
                                        color = palette.onSurface,
                                        fontSize = theme.sp(22f),
                                        lineHeight = theme.sp(40f),
                                        platformStyle = PlatformTextStyle(includeFontPadding = true),
                                    ),
                                )
                            }
                        }
                    }
                }
            }

            // Thumb-Friendly Transport Bar (Previous | Auto-Play | Next)
            // Uses tactile Box pills (no Material Button siblings in Row) for compact-width safety
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                val canPrev = activeIdx > 0
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .clip(RoundedCornerShape(MuqimeRadius.pill))
                        .background(palette.surfaceCard.copy(alpha = if (canPrev) 1f else 0.45f))
                        .border(1.dp, palette.hairline, RoundedCornerShape(MuqimeRadius.pill))
                        .then(
                            if (canPrev) {
                                Modifier.tactileClickable(role = Role.Button) {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    isAutoPlaying = false
                                    rawIdx = (activeIdx - 1).coerceAtLeast(0)
                                }
                            } else {
                                Modifier
                            },
                        )
                        .padding(horizontal = 8.dp, vertical = 10.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ChevronLeft,
                            contentDescription = null,
                            tint = if (canPrev) palette.onSurface else palette.secondaryText.copy(alpha = 0.5f),
                            modifier = Modifier.size(18.dp),
                        )
                        Text(
                            text = if (isBn) "আগের" else "Prev",
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis,
                            style = banglaStyle(
                                TextStyle(
                                    color = if (canPrev) palette.onSurface else palette.secondaryText.copy(alpha = 0.5f),
                                    fontSize = theme.chromeSp(14f),
                                    fontWeight = FontWeight.SemiBold,
                                ),
                            ),
                        )
                    }
                }

                // Center Auto-Play / Pause Pill (hidden in Recall mode to preserve active recall pacing)
                if (!isRecallMode) {
                    Box(
                        modifier = Modifier
                            .weight(1.25f)
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(MuqimeRadius.pill))
                            .background(if (isAutoPlaying) palette.brandPine else palette.primary)
                            .tactileClickable(role = Role.Button) {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                if (!isAutoPlaying && activeIdx >= steps.lastIndex) {
                                    rawIdx = 0
                                }
                                isAutoPlaying = !isAutoPlaying
                            }
                            .padding(horizontal = 10.dp, vertical = 10.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(
                                imageVector = if (isAutoPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                contentDescription = null,
                                tint = if (isAutoPlaying) palette.onBrandPine else palette.onPrimary,
                                modifier = Modifier.size(18.dp),
                            )
                            Text(
                                text = if (isAutoPlaying) {
                                    if (isBn) "বিরতি" else "Pause"
                                } else {
                                    if (isBn) "অটো-প্লে" else "Auto-Play"
                                },
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis,
                                style = banglaStyle(
                                    TextStyle(
                                        color = if (isAutoPlaying) palette.onBrandPine else palette.onPrimary,
                                        fontSize = theme.chromeSp(14f),
                                        fontWeight = FontWeight.Bold,
                                    ),
                                ),
                            )
                        }
                    }
                }

                val canNext = activeIdx < steps.lastIndex
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .clip(RoundedCornerShape(MuqimeRadius.pill))
                        .background(
                            if (canNext) {
                                if (isRecallMode) palette.brandPine else palette.surfaceCard
                            } else {
                                palette.surfaceCard.copy(alpha = 0.45f)
                            },
                        )
                        .border(
                            1.dp,
                            if (canNext && isRecallMode) palette.brandPine else palette.hairline,
                            RoundedCornerShape(MuqimeRadius.pill),
                        )
                        .then(
                            if (canNext) {
                                Modifier.tactileClickable(role = Role.Button) {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    isAutoPlaying = false
                                    rawIdx = (activeIdx + 1).coerceAtMost(steps.lastIndex)
                                }
                            } else {
                                Modifier
                            },
                        )
                        .padding(horizontal = 8.dp, vertical = 10.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        Text(
                            text = if (isBn) "পরবর্তী" else "Next",
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis,
                            style = banglaStyle(
                                TextStyle(
                                    color = when {
                                        !canNext -> palette.secondaryText.copy(alpha = 0.5f)
                                        isRecallMode -> palette.onBrandPine
                                        else -> palette.onSurface
                                    },
                                    fontSize = theme.chromeSp(14f),
                                    fontWeight = FontWeight.SemiBold,
                                ),
                            ),
                        )
                        Icon(
                            imageVector = Icons.Rounded.ChevronRight,
                            contentDescription = null,
                            tint = when {
                                !canNext -> palette.secondaryText.copy(alpha = 0.5f)
                                isRecallMode -> palette.onBrandPine
                                else -> palette.onSurface
                            },
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ScrollTimelineStepSection(
    stepIndex: Int,
    totalSteps: Int,
    lessonId: String,
    step: SalahStep,
    inlineSurahStep: SalahStep?,
    inlineSurahAudio: SurahAudioController?,
    isBn: Boolean,
    scriptStyle: QuranScriptStyle,
    quranFont: FontFamily,
    learnerGender: LearnerGender,
    showIkhtilafDefault: Boolean,
    motionEnabled: Boolean,
    allPageTracks: List<AssetAudioTrack>,
    audioState: DuaAudioState,
    onToggleTrack: (AssetAudioTrack) -> Unit,
    onStopPageAudio: () -> Unit,
    onOpenOfflineAudioSettings: (() -> Unit)?,
) {
    val theme = LocalMuqimeTheme.current
    val palette = theme.palette
    val haptics = LocalHapticFeedback.current
    var showIkhtilaf by remember(step.id, showIkhtilafDefault) { mutableStateOf(showIkhtilafDefault) }
    var showInlineSurah by rememberSaveable(step.id) { mutableStateOf(false) }

    val resolvedAssetKey = if (learnerGender == LearnerGender.WOMEN && !step.womanIllustrationAsset.isNullOrBlank()) {
        step.womanIllustrationAsset
    } else {
        step.illustrationAsset
    }
    val visualRes = resolvedAssetKey?.let { stepIllustrationOrNull(it) } ?: lessonIconRes(lessonId)
    val isDiagram = resolvedAssetKey?.startsWith("wudu_") == true || resolvedAssetKey?.startsWith("pose_") == true

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (stepIndex > 0) {
            HorizontalDivider(thickness = 1.dp, color = palette.hairline)
        }

        // Step Number Circle + Classification Badge Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .clip(CircleShape)
                    .background(if (step.ruleBadgeTone == "fard") palette.onBadgePeach else palette.brandPine),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = if (isBn) toBnDigits(stepIndex + 1) else "${stepIndex + 1}",
                    maxLines = 1,
                    softWrap = false,
                    style = banglaTabularStyle(
                        TextStyle(
                            color = if (step.ruleBadgeTone == "fard") {
                                if (theme.isDark) Color(0xFF2D160B) else Color.White
                            } else {
                                palette.onBrandPine
                            },
                            fontSize = theme.chromeSp(14f),
                            fontWeight = FontWeight.Bold,
                        ),
                    ),
                )
            }
            val badgeText = if (isBn) step.ruleBadgeBn else step.ruleBadgeEn
            if (!badgeText.isNullOrBlank()) {
                val (badgeBg, badgeFg) = when (step.ruleBadgeTone) {
                    "fard" -> palette.badgePeach to palette.onBadgePeach
                    "warning" -> palette.destructiveBg to palette.destructiveInk
                    else -> palette.badgeSage to palette.onBadgeSage
                }
                MuqimePillBadge(
                    text = badgeText,
                    backgroundColor = badgeBg,
                    contentColor = badgeFg,
                    cornerRadius = 10.dp,
                    horizontalPadding = 10.dp,
                    verticalPadding = 4.dp,
                )
            }
        }

        // Large Unboxed Transparent Visual Diagram / Clay Illustration OR 12-Rak'ah Sunnah Blueprint
        if (step.id == "4.1-s1") {
            SunnahTwelveRakahBlueprint(isBn = isBn)
        } else {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(if (isDiagram) 196.dp else 156.dp),
                contentAlignment = Alignment.Center,
            ) {
                Image(
                    painter = painterResource(id = visualRes),
                    contentDescription = if (isBn) step.headingBn else step.headingEn,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize(),
                )
            }
        }

        // Crisp Editorial Heading & Body Copy
        Text(
            text = if (isBn) step.headingBn else step.headingEn,
            style = banglaStyle(
                TextStyle(
                    color = palette.onSurface,
                    fontSize = theme.sp(19f),
                    fontWeight = FontWeight.Bold,
                    lineHeight = theme.sp(26f),
                ),
            ),
        )
        Text(
            text = if (isBn) step.bodyBn else step.bodyEn,
            style = banglaStyle(
                TextStyle(
                    color = palette.secondaryText,
                    fontSize = theme.sp(15f),
                    lineHeight = theme.sp(25f),
                ),
            ),
        )

        // Chronological Action Stages (e.g., Lesson 2.1–2.4 posture & Rak'ah breakdown)
        if (step.actionStages.isNotEmpty()) {
            ActionStagesTimeline(
                stages = step.actionStages,
                isBn = isBn,
            )
        }

        // Interactive Masbuq (Congregation Latecomer) Switcher & Rak'ah Breakdown
        if (step.masbuqScenarios.isNotEmpty()) {
            MasbuqScenarioSection(
                stepId = step.id,
                scenarios = step.masbuqScenarios,
                isBn = isBn,
            )
        }

        // Inline Arabic Phrases & Offline Audio right inside the step
        step.inlinePhrases.forEach { phrase ->
            val track = allPageTracks.firstOrNull { it.id == phrase.id }
            val isPlaying = track != null && audioState.activeTrackId == track.id && audioState.isPlaying
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(palette.surfaceRecessed.copy(alpha = if (isPlaying) 0.85f else 0.55f))
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = if (isBn) phrase.labelBn else phrase.labelEn,
                        style = banglaStyle(
                            TextStyle(
                                color = palette.brandPine,
                                fontSize = theme.sp(14.5f),
                                fontWeight = FontWeight.Bold,
                            ),
                        ),
                        modifier = Modifier.weight(1f).padding(end = 8.dp),
                    )
                    if (track != null) {
                        Row(
                            modifier = Modifier
                                .heightIn(min = 40.dp)
                                .clip(RoundedCornerShape(999.dp))
                                .background(if (isPlaying) palette.brandPine else palette.surfaceCard)
                                .clickable(role = Role.Button) { onToggleTrack(track) }
                                .padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(
                                imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                contentDescription = if (isBn) "শুনুন" else "Listen",
                                tint = if (isPlaying) palette.onBrandPine else palette.onSurface,
                                modifier = Modifier.size(16.dp),
                            )
                            Text(
                                text = if (isPlaying) {
                                    if (isBn) "চলছে" else "Playing"
                                } else {
                                    if (isBn) "শুনুন" else "Listen"
                                },
                                maxLines = 1,
                                softWrap = false,
                                style = banglaStyle(
                                    TextStyle(
                                        color = if (isPlaying) palette.onBrandPine else palette.onSurface,
                                        fontSize = theme.chromeSp(14f),
                                        fontWeight = FontWeight.Bold,
                                    ),
                                ),
                            )
                        }
                    }
                }
                val arabicText = if (scriptStyle == QuranScriptStyle.INDOPAK && phrase.arabicIndopak.isNotBlank()) {
                    phrase.arabicIndopak
                } else {
                    phrase.arabic
                }
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Text(
                        text = arabicText,
                        color = palette.onSurface,
                        style = TextStyle(
                            fontFamily = quranFont,
                            fontSize = theme.sp(25f),
                            lineHeight = theme.sp(52f),
                            textAlign = TextAlign.Start,
                            platformStyle = PlatformTextStyle(includeFontPadding = true),
                        ),
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                val pron = if (isBn) phrase.transliterationBn else phrase.transliterationEn
                if (pron.isNotBlank()) {
                    Text(
                        text = if (isBn) "উচ্চারণ: $pron" else pron,
                        style = banglaStyle(
                            TextStyle(
                                color = palette.onSurface.copy(alpha = 0.88f),
                                fontSize = theme.sp(14f),
                                fontWeight = FontWeight.Medium,
                                lineHeight = theme.sp(22f),
                            ),
                        ),
                    )
                }
                Text(
                    text = if (isBn) phrase.bn else phrase.en,
                    style = banglaStyle(
                        TextStyle(
                            color = palette.secondaryText,
                            fontSize = theme.sp(14.5f),
                            lineHeight = theme.sp(23f),
                        ),
                    ),
                )
                val ref = if (isBn) phrase.referenceBn else phrase.referenceEn
                if (!ref.isNullOrBlank()) {
                    Text(
                        text = ref,
                        style = banglaStyle(
                            TextStyle(
                                color = palette.mutedText,
                                fontSize = theme.sp(13.5f),
                            ),
                        ),
                    )
                }
            }
        }

        // Women-Specific Guidance Callout when Women mode is active
        val womanNoteBody = if (isBn) step.womanNoteBn else step.womanNoteEn
        if (learnerGender == LearnerGender.WOMEN && !womanNoteBody.isNullOrBlank()) {
            WomenRuleCalloutBlock(
                title = (if (isBn) step.womanNoteTitleBn else step.womanNoteTitleEn)
                    ?: if (isBn) "নারীর জন্য বিশেষ নিয়ম" else "Women's Guide",
                body = womanNoteBody,
                points = if (isBn) step.womanKeyPointsBn else step.womanKeyPointsEn,
            )
        }

        // Inline Expandable Surah (e.g. Surah Al-Fatihah inside Qiyam — zero cross-navigation!)
        if (inlineSurahStep != null && inlineSurahAudio != null) {
            val sState = inlineSurahAudio.state
            val isFatihahPlaying = sState.isPlaying || sState.isLoading
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(palette.surfaceRecessed.copy(alpha = 0.45f))
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            showInlineSurah = !showInlineSurah
                        },
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                        Text(
                            text = if (isBn) "সূরা আল-ফাতিহা (৭ আয়াত)" else "Surah Al-Fatihah (7 Ayahs)",
                            style = banglaStyle(
                                TextStyle(
                                    color = palette.onSurface,
                                    fontSize = theme.sp(15.5f),
                                    fontWeight = FontWeight.Bold,
                                ),
                            ),
                        )
                        Text(
                            text = if (showInlineSurah) {
                                if (isBn) "লুকান" else "Collapse"
                            } else {
                                if (isBn) "পূর্ণ আরবি, অর্থ ও তিলাওয়াত এখানেই খুলুন" else "Tap to expand full text & recitation inline"
                            },
                            style = banglaStyle(
                                TextStyle(
                                    color = palette.brandPine,
                                    fontSize = theme.sp(14f),
                                    fontWeight = FontWeight.Medium,
                                ),
                            ),
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Row(
                            modifier = Modifier
                                .heightIn(min = 40.dp)
                                .clip(RoundedCornerShape(999.dp))
                                .background(if (isFatihahPlaying) palette.brandPine else palette.surfaceCard)
                                .clickable(role = Role.Button) {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onStopPageAudio()
                                    if (!isFatihahPlaying) {
                                        showInlineSurah = true
                                    }
                                    inlineSurahAudio.toggleFullSurah()
                                }
                                .padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(
                                imageVector = if (isFatihahPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                contentDescription = if (isBn) "ফাতিহা শুনুন" else "Play Al-Fatihah",
                                tint = if (isFatihahPlaying) palette.onBrandPine else palette.onSurface,
                                modifier = Modifier.size(16.dp),
                            )
                            Text(
                                text = when {
                                    sState.isLoading -> if (isBn) "লোড..." else "Loading"
                                    sState.isPlaying -> if (isBn) "চলছে" else "Playing"
                                    else -> if (isBn) "শুনুন" else "Play"
                                },
                                maxLines = 1,
                                softWrap = false,
                                style = banglaStyle(
                                    TextStyle(
                                        color = if (isFatihahPlaying) palette.onBrandPine else palette.onSurface,
                                        fontSize = theme.chromeSp(14f),
                                        fontWeight = FontWeight.Bold,
                                    ),
                                ),
                            )
                        }
                        Icon(
                            imageVector = if (showInlineSurah) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                            contentDescription = null,
                            tint = palette.mutedText,
                        )
                    }
                }

                AnimatedVisibility(
                    visible = showInlineSurah,
                    enter = expandVertically(MuqimeMotion.decelTween(220, motionEnabled)) + fadeIn(MuqimeMotion.decelTween(180, motionEnabled)),
                    exit = shrinkVertically(MuqimeMotion.accelTween(180, motionEnabled)) + fadeOut(MuqimeMotion.accelTween(140, motionEnabled)),
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        val err = if (isBn) sState.errorBn else sState.errorEn
                        if (!err.isNullOrBlank()) {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    text = err,
                                    style = banglaStyle(
                                        TextStyle(
                                            color = palette.destructiveInk,
                                            fontSize = theme.sp(14f),
                                            lineHeight = theme.sp(20f),
                                        ),
                                    ),
                                )
                                if (sState.isOfflineMissingError && onOpenOfflineAudioSettings != null) {
                                    Text(
                                        text = if (isBn) "সেটিংস → অফলাইন অডিও" else "Settings → Offline Audio",
                                        style = banglaStyle(
                                            TextStyle(
                                                color = palette.brandPine,
                                                fontSize = theme.sp(14f),
                                                fontWeight = FontWeight.SemiBold,
                                            ),
                                        ),
                                        modifier = Modifier
                                            .clickable(role = Role.Button) { onOpenOfflineAudioSettings() }
                                            .padding(vertical = 6.dp),
                                    )
                                }
                            }
                        }
                        inlineSurahStep.ayahs.forEach { ayah ->
                            val isActiveAyah = sState.activeAyahNumber == ayah.number && sState.isPlaying
                            HorizontalDivider(thickness = 1.dp, color = palette.hairline)
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (isActiveAyah) palette.surfaceCard else Color.Transparent)
                                    .clickable {
                                        onStopPageAudio()
                                        inlineSurahAudio.toggleAyah(ayah)
                                    }
                                    .padding(horizontal = 6.dp, vertical = 8.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                val ayahArabic = if (scriptStyle == QuranScriptStyle.INDOPAK && ayah.arabicIndopak.isNotBlank()) {
                                    ayah.arabicIndopak
                                } else {
                                    ayah.arabic
                                }
                                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                    Text(
                                        text = "${ayahArabic} ﴿${if (isBn) toBnDigits(ayah.number) else ayah.number}﴾",
                                        color = if (isActiveAyah) palette.brandPine else palette.onSurface,
                                        style = TextStyle(
                                            fontFamily = quranFont,
                                            fontSize = theme.sp(23f),
                                            lineHeight = theme.sp(48f),
                                            textAlign = TextAlign.Start,
                                            platformStyle = PlatformTextStyle(includeFontPadding = true),
                                        ),
                                        modifier = Modifier.fillMaxWidth(),
                                    )
                                }
                                val pronBn = ayah.transliterationBn
                                if (isBn && !pronBn.isNullOrBlank()) {
                                    Text(
                                        text = pronBn,
                                        style = banglaStyle(
                                            TextStyle(
                                                color = palette.mutedText,
                                                fontSize = theme.sp(14f),
                                                lineHeight = theme.sp(21f),
                                            ),
                                        ),
                                    )
                                }
                                Text(
                                    text = if (isBn) ayah.bn else ayah.en,
                                    style = banglaStyle(
                                        TextStyle(
                                            color = palette.secondaryText,
                                            fontSize = theme.sp(14.5f),
                                            lineHeight = theme.sp(22f),
                                        ),
                                    ),
                                )
                            }
                        }
                    }
                }
            }
        }

        // Concise Open-Spine Takeaways
        val points = if (isBn) step.keyPointsBn else step.keyPointsEn
        points.forEach { pt ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.Top,
            ) {
                Icon(
                    imageVector = Icons.Rounded.CheckCircleOutline,
                    contentDescription = null,
                    tint = palette.brandPine,
                    modifier = Modifier.padding(top = 3.dp).size(18.dp),
                )
                Text(
                    text = pt,
                    style = banglaStyle(
                        TextStyle(
                            color = palette.onSurface,
                            fontSize = theme.sp(14.5f),
                            lineHeight = theme.sp(22.5f),
                        ),
                    ),
                    modifier = Modifier.weight(1f),
                )
            }
        }

        // Collapsible Ikhtilaf Note if present
        val ikhtilafText = if (isBn) step.ikhtilafBn else step.ikhtilafEn
        if (!ikhtilafText.isNullOrBlank()) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(role = Role.Button) { showIkhtilaf = !showIkhtilaf }
                        .padding(vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = if (isBn) "ইখতিলাফ নোট (অন্যান্য গ্রহণযোগ্য মত)" else "Scholarly Note (Ikhtilaf)",
                        style = banglaStyle(
                            TextStyle(
                                color = palette.brandPine,
                                fontSize = theme.sp(14f),
                                fontWeight = FontWeight.SemiBold,
                            ),
                        ),
                        modifier = Modifier.weight(1f),
                    )
                    Icon(
                        imageVector = if (showIkhtilaf) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                        contentDescription = null,
                        tint = palette.mutedText,
                    )
                }
                AnimatedVisibility(
                    visible = showIkhtilaf,
                    enter = expandVertically(MuqimeMotion.decelTween(200, motionEnabled)) + fadeIn(MuqimeMotion.decelTween(160, motionEnabled)),
                    exit = shrinkVertically(MuqimeMotion.accelTween(160, motionEnabled)) + fadeOut(MuqimeMotion.accelTween(120, motionEnabled)),
                ) {
                    Text(
                        text = ikhtilafText,
                        style = banglaStyle(
                            TextStyle(
                                color = palette.secondaryText,
                                fontSize = theme.sp(14f),
                                lineHeight = theme.sp(22f),
                            ),
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(palette.surfaceRecessed.copy(alpha = 0.55f))
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun SemanticNullifierRow(
    step: SalahStep,
    isWarning: Boolean,
    isBn: Boolean,
    showIkhtilafDefault: Boolean,
    motionEnabled: Boolean,
    showTopDivider: Boolean,
) {
    val theme = LocalMuqimeTheme.current
    val palette = theme.palette
    var showIkhtilaf by remember(step.id, showIkhtilafDefault) { mutableStateOf(showIkhtilafDefault) }
    val visualRes = step.illustrationAsset?.let { stepIllustrationOrNull(it) } ?: R.drawable.learn_1_3_wudu_nullifiers

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        if (showTopDivider) {
            HorizontalDivider(thickness = 1.dp, color = palette.hairline)
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Image(
                painter = painterResource(id = visualRes),
                contentDescription = if (isBn) step.headingBn else step.headingEn,
                contentScale = ContentScale.Fit,
                modifier = Modifier.size(64.dp),
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                val badgeText = if (isBn) step.ruleBadgeBn else step.ruleBadgeEn
                if (!badgeText.isNullOrBlank()) {
                    val (badgeBg, badgeFg) = when {
                        isWarning || step.ruleBadgeTone == "warning" -> palette.destructiveBg to palette.destructiveInk
                        step.ruleBadgeTone == "wajib" || step.ruleBadgeTone == "fard" -> palette.badgePeach to palette.onBadgePeach
                        else -> palette.badgeSage to palette.onBadgeSage
                    }
                    MuqimePillBadge(
                        text = badgeText,
                        backgroundColor = badgeBg,
                        contentColor = badgeFg,
                        cornerRadius = 8.dp,
                        horizontalPadding = 8.dp,
                        verticalPadding = 3.dp,
                    )
                }
                Text(
                    text = if (isBn) step.headingBn else step.headingEn,
                    style = banglaStyle(
                        TextStyle(
                            color = palette.onSurface,
                            fontSize = theme.sp(17f),
                            fontWeight = FontWeight.Bold,
                            lineHeight = theme.sp(23f),
                        ),
                    ),
                )
                Text(
                    text = if (isBn) step.bodyBn else step.bodyEn,
                    style = banglaStyle(
                        TextStyle(
                            color = palette.secondaryText,
                            fontSize = theme.sp(14.5f),
                            lineHeight = theme.sp(23f),
                        ),
                    ),
                )
            }
        }

        val points = if (isBn) step.keyPointsBn else step.keyPointsEn
        points.forEach { pt ->
            Row(
                modifier = Modifier.fillMaxWidth().padding(start = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.Top,
            ) {
                Icon(
                    imageVector = if (isWarning) Icons.Rounded.WarningAmber else Icons.Rounded.VerifiedUser,
                    contentDescription = null,
                    tint = if (isWarning) palette.destructiveInk else palette.brandPine,
                    modifier = Modifier.padding(top = 3.dp).size(18.dp),
                )
                Text(
                    text = pt,
                    style = banglaStyle(
                        TextStyle(
                            color = palette.onSurface,
                            fontSize = theme.sp(14.5f),
                            lineHeight = theme.sp(22.5f),
                        ),
                    ),
                    modifier = Modifier.weight(1f),
                )
            }
        }

        val ikhtilafText = if (isBn) step.ikhtilafBn else step.ikhtilafEn
        if (!ikhtilafText.isNullOrBlank()) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(role = Role.Button) { showIkhtilaf = !showIkhtilaf }
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = if (isBn) "ইখতিলাফ নোট (অন্যান্য গ্রহণযোগ্য মত)" else "Scholarly Note (Ikhtilaf)",
                        style = banglaStyle(
                            TextStyle(
                                color = palette.brandPine,
                                fontSize = theme.sp(14f),
                                fontWeight = FontWeight.SemiBold,
                            ),
                        ),
                        modifier = Modifier.weight(1f),
                    )
                    Icon(
                        imageVector = if (showIkhtilaf) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                        contentDescription = null,
                        tint = palette.mutedText,
                    )
                }
                AnimatedVisibility(
                    visible = showIkhtilaf,
                    enter = expandVertically(MuqimeMotion.decelTween(200, motionEnabled)) + fadeIn(MuqimeMotion.decelTween(160, motionEnabled)),
                    exit = shrinkVertically(MuqimeMotion.accelTween(160, motionEnabled)) + fadeOut(MuqimeMotion.accelTween(120, motionEnabled)),
                ) {
                    Text(
                        text = ikhtilafText,
                        style = banglaStyle(
                            TextStyle(
                                color = palette.secondaryText,
                                fontSize = theme.sp(14f),
                                lineHeight = theme.sp(22f),
                            ),
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(palette.surfaceRecessed.copy(alpha = 0.55f))
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                    )
                }
            }
        }
    }
}

private fun takeawayIconFor(stepId: String, index: Int, tone: String?): ImageVector = when {
    stepId == "1.1-s1" -> when (index) {
        0 -> Icons.Rounded.WaterDrop
        1 -> Icons.Rounded.Checkroom
        else -> Icons.Rounded.CheckCircleOutline
    }
    stepId == "1.1-s2" -> Icons.Rounded.Checkroom
    stepId == "1.1-s3" -> when (index) {
        0, 1 -> Icons.Rounded.Explore
        else -> Icons.Rounded.Schedule
    }
    stepId == "1.1-s4" -> Icons.Rounded.FavoriteBorder
    stepId.startsWith("1.2") -> when (index % 3) {
        0 -> Icons.Rounded.WaterDrop
        1 -> Icons.Rounded.PanTool
        else -> Icons.Rounded.CheckCircleOutline
    }
    stepId == "1.3-s2" -> when (index) {
        0, 1 -> Icons.Rounded.Bedtime
        2 -> Icons.Rounded.WarningAmber
        else -> Icons.AutoMirrored.Rounded.VolumeOff
    }
    stepId == "1.3-s3" -> Icons.Rounded.VerifiedUser
    stepId.startsWith("2.1") -> when (index % 3) {
        0 -> Icons.Rounded.AutoStories
        1 -> Icons.Rounded.Visibility
        else -> Icons.Rounded.CheckCircleOutline
    }
    stepId.startsWith("2.4-s1") -> when (index) {
        0 -> Icons.AutoMirrored.Rounded.VolumeOff
        1 -> Icons.Rounded.RecordVoiceOver
        else -> Icons.Rounded.AutoStories
    }
    tone == "warning" -> Icons.Rounded.WarningAmber
    else -> when (index % 3) {
        0 -> Icons.Rounded.CheckCircleOutline
        1 -> Icons.Rounded.AutoStories
        else -> Icons.Rounded.Schedule
    }
}
