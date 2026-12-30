package com.muqime.app.feature.dua

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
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
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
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
import com.muqime.app.core.designsystem.LocalMuqimeStrings
import com.muqime.app.core.designsystem.LocalMuqimeTheme
import com.muqime.app.core.designsystem.MuqimeMotion
import com.muqime.app.core.designsystem.MuqimePillBadge
import com.muqime.app.core.designsystem.MuqimeRadius
import com.muqime.app.core.designsystem.banglaStyle
import com.muqime.app.core.designsystem.banglaTabularStyle
import com.muqime.app.core.designsystem.tactileClickable

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DuaTrainerScreen(
    initialDuaId: String,
    initialStage: Int = 0,
    showPronunciationDefault: Boolean = true,
    onProgressChanged: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val theme = LocalMuqimeTheme.current
    val strings = LocalMuqimeStrings.current
    val palette = theme.palette
    val haptics = LocalHapticFeedback.current
    val motionEnabled = MuqimeMotion.rememberEnabled()
    val isBn = strings.lang == AppLanguage.BN

    val treasury = remember { runCatching { DailyDuaRepository.loadFromAssets(context) }.getOrNull() }
    val store = remember { DuaTrainerStore(context) }

    val allDuas = treasury?.duas.orEmpty()
    val initialDua = remember(allDuas, initialDuaId) {
        allDuas.firstOrNull { it.id == initialDuaId } ?: allDuas.firstOrNull()
    }
    val siblingDuas = remember(allDuas, initialDua?.categoryId) {
        val cid = initialDua?.categoryId
        if (cid != null) allDuas.filter { it.categoryId == cid } else allDuas
    }

    var currentDuaId by rememberSaveable(initialDuaId) { mutableStateOf(initialDua?.id ?: "") }
    val currentIdx = siblingDuas.indexOfFirst { it.id == currentDuaId }.coerceAtLeast(0)
    val dua = siblingDuas.getOrNull(currentIdx) ?: return

    var stage by rememberSaveable(currentDuaId, initialStage) { mutableIntStateOf(initialStage.coerceIn(0, 2)) }
    var useIndoPak by rememberSaveable { mutableStateOf(true) }
    var showPronunciation by rememberSaveable(showPronunciationDefault) { mutableStateOf(showPronunciationDefault) }
    var record by remember(currentDuaId) { mutableStateOf(store.getRecord(dua.id)) }
    var statusBannerBn by remember(currentDuaId) { mutableStateOf<String?>(null) }

    // Stage 2: Active Recall state
    var fullHideMode by rememberSaveable(currentDuaId) { mutableStateOf(false) }
    var recallRevealed by remember(currentDuaId, fullHideMode) { mutableStateOf(false) }

    // Stage 3: Repeat Counter state (matches authentic Sunnah repeat counts: 3x, 7x, 33x, 100x)
    val defaultTarget = remember(dua.id) {
        when (dua.repeatCount) {
            3, 7, 33, 100 -> dua.repeatCount
            else -> 3
        }
    }
    var repeatGoal by remember(dua.id) { mutableIntStateOf(defaultTarget) }
    var repeatDone by remember(dua.id) { mutableIntStateOf(0) }

    val audioScope = rememberCoroutineScope()
    val audio = remember { DailyDuaAudioController(context, audioScope) }
    DisposableEffect(Unit) {
        onDispose { audio.release() }
    }

    val indoPakFont = remember { FontFamily(Font(R.font.indopak_quran)) }
    val uthmaniFont = remember { FontFamily(Font(R.font.amiri_quran)) }
    val activeFont = if (useIndoPak) indoPakFont else uthmaniFont
    val activeArabic = if (useIndoPak) dua.arabicIndopak else dua.arabicUthmani
    val hasPlayableAudio = !dua.audioAsset.isNullOrBlank() || !dua.remoteAudioUrl.isNullOrBlank()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(palette.surface)
            .padding(horizontal = 20.dp, vertical = 10.dp),
    ) {
        // Top Header with Script Toggle
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            IconButton(
                onClick = {
                    audio.stop()
                    onBack()
                },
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
                    text = if (isBn) dua.titleBn else dua.titleEn,
                    style = banglaStyle(
                        TextStyle(
                            color = palette.onSurface,
                            fontSize = theme.sp(17.5f),
                            fontWeight = FontWeight.Bold,
                        ),
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = if (isBn) {
                        "দোয়া ${toBnDigitsDua(currentIdx + 1)} / ${toBnDigitsDua(siblingDuas.size)}"
                    } else {
                        "Dua ${currentIdx + 1} / ${siblingDuas.size}"
                    },
                    style = banglaTabularStyle(
                        TextStyle(
                            color = palette.mutedText,
                            fontSize = theme.sp(14f),
                        ),
                    ),
                )
            }

            // Compact Script Toggle (IndoPak / Uthmani)
            Box(
                modifier = Modifier
                    .heightIn(min = 38.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(palette.surfaceRecessed)
                    .border(1.dp, palette.hairline, RoundedCornerShape(999.dp))
                    .clickable(role = Role.Button) {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        useIndoPak = !useIndoPak
                    }
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = if (useIndoPak) {
                        if (isBn) "ইন্দো-পাক" else "Indo-Pak"
                    } else {
                        if (isBn) "উসমানী" else "Uthmani"
                    },
                    maxLines = 1,
                    softWrap = false,
                    style = banglaStyle(
                        TextStyle(
                            color = palette.brandPine,
                            fontSize = theme.chromeSp(13.5f, minFloorSp = 13f),
                            fontWeight = FontWeight.Bold,
                        ),
                    ),
                )
            }
        }

        // 3-Stage Guided Memorization Switcher Bar (Stage 4 = Spaced Review happens automatically!)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(palette.surfaceRecessed)
                .border(1.dp, palette.hairline, RoundedCornerShape(14.dp))
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            val stageLabels = if (isBn) {
                listOf("১. পড়ুন", "২. মুখস্থ", "৩. গণনা")
            } else {
                listOf("1. Read", "2. Recall", "3. Drill")
            }
            stageLabels.forEachIndexed { idx, label ->
                val selected = stage == idx
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 42.dp)
                        .clip(RoundedCornerShape(11.dp))
                        .background(if (selected) palette.brandPine else Color.Transparent)
                        .clickable(role = Role.Tab) {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            stage = idx
                        }
                        .padding(horizontal = 6.dp, vertical = 8.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = label,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis,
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

        Spacer(modifier = Modifier.height(8.dp))

        // Main Stage Content
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(top = 6.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            if (!statusBannerBn.isNullOrBlank()) {
                item(key = "status_banner") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(palette.badgeSage)
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            tint = palette.onBadgeSage,
                            modifier = Modifier.size(18.dp),
                        )
                        Text(
                            text = statusBannerBn!!,
                            style = banglaStyle(
                                TextStyle(
                                    color = palette.onBadgeSage,
                                    fontSize = theme.sp(14f),
                                    fontWeight = FontWeight.SemiBold,
                                ),
                            ),
                        )
                    }
                }
            }

            item(key = "stage_content_$stage") {
                AnimatedContent(
                    targetState = stage,
                    transitionSpec = {
                        if (motionEnabled) {
                            fadeIn(tween(200)) togetherWith fadeOut(tween(140))
                        } else {
                            fadeIn(tween(0)) togetherWith fadeOut(tween(0))
                        }
                    },
                    label = "dua_trainer_stage",
                ) { activeStage ->
                    when (activeStage) {
                        0 -> Stage1ReadAndChunk(
                            dua = dua,
                            activeArabic = activeArabic,
                            activeFont = activeFont,
                            isBn = isBn,
                            showPronunciation = showPronunciation,
                            onTogglePronunciation = { showPronunciation = !showPronunciation },
                            audio = audio,
                            hasPlayableAudio = hasPlayableAudio,
                            onGoToRecall = {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                record = store.recordPractice(dua.id, 1)
                                onProgressChanged()
                                stage = 1
                            },
                        )
                        1 -> Stage2ActiveRecall(
                            dua = dua,
                            activeArabic = activeArabic,
                            activeFont = activeFont,
                            isBn = isBn,
                            fullHideMode = fullHideMode,
                            onSelectFullHide = { fullHideMode = it },
                            revealed = recallRevealed,
                            onReveal = {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                recallRevealed = true
                            },
                            audio = audio,
                            hasPlayableAudio = hasPlayableAudio,
                            onNeedsMorePractice = {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                record = store.markNeedsReview(dua.id)
                                onProgressChanged()
                                statusBannerBn = if (isBn) {
                                    "অনুশীলন তালিকায় রাখা হলো — আগামীকাল রিভিশনে আসবে।"
                                } else {
                                    "Scheduled for tomorrow's review queue."
                                }
                                stage = 0
                            },
                            onRecalledCorrectly = {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                record = store.markMemorized(dua.id)
                                onProgressChanged()
                                val nextDays = DuaSpacedScheduler.intervalForBox(record.leitnerBox)
                                statusBannerBn = if (isBn) {
                                    "মাশাআল্লাহ! মুখস্থ হিসেবে সংরক্ষিত — ${toBnDigitsDua(nextDays.toInt())} দিন পর রিভিশনে আসবে।"
                                } else {
                                    "Memorized! Next spaced review in $nextDays day(s)."
                                }
                                stage = 2
                            },
                        )
                        else -> Stage3HapticCounter(
                            dua = dua,
                            activeArabic = activeArabic,
                            activeFont = activeFont,
                            isBn = isBn,
                            repeatGoal = repeatGoal,
                            repeatDone = repeatDone,
                            onChangeGoal = { nextGoal ->
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                repeatGoal = nextGoal
                                if (repeatDone > nextGoal) repeatDone = 0
                            },
                            onIncrement = {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                if (repeatDone < repeatGoal) {
                                    repeatDone += 1
                                    if (repeatDone == repeatGoal) {
                                        record = store.recordPractice(dua.id, repeatGoal)
                                        onProgressChanged()
                                    }
                                }
                            },
                            onReset = {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                repeatDone = 0
                            },
                            onSaveMemorized = {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                record = store.markMemorized(dua.id)
                                onProgressChanged()
                                val nextDays = DuaSpacedScheduler.intervalForBox(record.leitnerBox)
                                statusBannerBn = if (isBn) {
                                    "মুখস্থ সম্পন্ন! ${toBnDigitsDua(nextDays.toInt())} দিন পর অটো-রিভিশন হবে।"
                                } else {
                                    "Saved as Memorized! Next review in $nextDays day(s)."
                                }
                            },
                            isMemorized = record.mastery == DuaMasteryLevel.MEMORIZED,
                        )
                    }
                }
            }
        }

        // Bottom Prev / Next Dua Navigation Bar (uses tactile Box pills — ZERO Material Button siblings)
        if (siblingDuas.size > 1) {
            HorizontalDivider(thickness = 1.dp, color = palette.hairline)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                val canPrev = currentIdx > 0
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
                                    audio.stop()
                                    currentDuaId = siblingDuas[currentIdx - 1].id
                                    stage = 0
                                }
                            } else Modifier,
                        )
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ChevronLeft,
                            contentDescription = null,
                            tint = if (canPrev) palette.onSurface else palette.mutedText,
                            modifier = Modifier.size(18.dp),
                        )
                        Text(
                            text = if (isBn) "আগের দোয়া" else "Previous",
                            maxLines = 1,
                            softWrap = false,
                            style = banglaStyle(
                                TextStyle(
                                    color = if (canPrev) palette.onSurface else palette.mutedText,
                                    fontSize = theme.chromeSp(14f),
                                    fontWeight = FontWeight.SemiBold,
                                ),
                            ),
                        )
                    }
                }

                val canNext = currentIdx < siblingDuas.lastIndex
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .clip(RoundedCornerShape(MuqimeRadius.pill))
                        .background(if (canNext) palette.brandPine else palette.surfaceCard.copy(alpha = 0.45f))
                        .then(
                            if (canNext) {
                                Modifier.tactileClickable(role = Role.Button) {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    audio.stop()
                                    currentDuaId = siblingDuas[currentIdx + 1].id
                                    stage = 0
                                }
                            } else Modifier,
                        )
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text(
                            text = if (isBn) "পরবর্তী দোয়া" else "Next Dua",
                            maxLines = 1,
                            softWrap = false,
                            style = banglaStyle(
                                TextStyle(
                                    color = if (canNext) palette.onBrandPine else palette.mutedText,
                                    fontSize = theme.chromeSp(14f),
                                    fontWeight = FontWeight.Bold,
                                ),
                            ),
                        )
                        Icon(
                            imageVector = Icons.Rounded.ChevronRight,
                            contentDescription = null,
                            tint = if (canNext) palette.onBrandPine else palette.mutedText,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Stage1ReadAndChunk(
    dua: DailyDuaItem,
    activeArabic: String,
    activeFont: FontFamily,
    isBn: Boolean,
    showPronunciation: Boolean,
    onTogglePronunciation: () -> Unit,
    audio: DailyDuaAudioController,
    hasPlayableAudio: Boolean,
    onGoToRecall: () -> Unit,
) {
    val theme = LocalMuqimeTheme.current
    val palette = theme.palette
    val haptics = LocalHapticFeedback.current
    val isPlayingThis = audio.activeDuaId == dua.id && audio.isPlaying
    val isLoadingThis = audio.activeDuaId == dua.id && audio.isLoading

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // Occasion + Authenticity Badges
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            MuqimePillBadge(
                text = when (dua.grading) {
                    "sahih" -> if (isBn) "সহীহ হাদীস" else "Sahih Hadith"
                    else -> if (isBn) "হাসান হাদীস" else "Hasan Hadith"
                },
                backgroundColor = palette.badgeSage,
                contentColor = palette.onBadgeSage,
                cornerRadius = 10.dp,
                horizontalPadding = 10.dp,
                verticalPadding = 4.dp,
            )
            if (dua.repeatCount > 1) {
                MuqimePillBadge(
                    text = if (isBn) "সুন্নত: ${toBnDigitsDua(dua.repeatCount)} বার" else "Sunnah: ${dua.repeatCount}x",
                    backgroundColor = palette.badgePeach,
                    contentColor = palette.onBadgePeach,
                    cornerRadius = 10.dp,
                    horizontalPadding = 10.dp,
                    verticalPadding = 4.dp,
                )
            }
        }

        Text(
            text = if (isBn) "কখন পড়বেন: ${dua.occasionBn}" else "When to recite: ${dua.occasionEn}",
            style = banglaStyle(
                TextStyle(
                    color = palette.brandPine,
                    fontSize = theme.sp(15f),
                    fontWeight = FontWeight.SemiBold,
                ),
            ),
        )

        // Primary Arabic & Meaning Surface (clean single surface, zero nesting!)
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            color = palette.surfaceCard,
            border = BorderStroke(1.dp, palette.hairline),
            shadowElevation = 0.dp,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Text(
                        text = activeArabic,
                        textAlign = TextAlign.Right,
                        style = TextStyle(
                            fontFamily = activeFont,
                            color = palette.onSurface,
                            fontSize = theme.sp(27f),
                            lineHeight = theme.sp(54f),
                            platformStyle = PlatformTextStyle(includeFontPadding = true),
                        ),
                        modifier = Modifier.fillMaxWidth(),
                    )
                }

                // Built-in Local-First Audio Deck (Play/Pause + Speed + Loop)
                if (hasPlayableAudio) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1.35f)
                                .heightIn(min = 46.dp)
                                .clip(RoundedCornerShape(MuqimeRadius.pill))
                                .background(if (isPlayingThis || isLoadingThis) palette.brandPine else palette.primary)
                                .tactileClickable(role = Role.Button) {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    audio.togglePlay(dua)
                                }
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Icon(
                                    imageVector = if (isPlayingThis) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                    contentDescription = null,
                                    tint = if (isPlayingThis || isLoadingThis) palette.onBrandPine else palette.onPrimary,
                                    modifier = Modifier.size(18.dp),
                                )
                                Text(
                                    text = when {
                                        isLoadingThis -> if (isBn) "লোড হচ্ছে..." else "Loading..."
                                        isPlayingThis -> if (isBn) "বিরতি" else "Pause"
                                        else -> if (isBn) "অডিও শুনুন" else "Listen"
                                    },
                                    maxLines = 1,
                                    softWrap = false,
                                    style = banglaStyle(
                                        TextStyle(
                                            color = if (isPlayingThis || isLoadingThis) palette.onBrandPine else palette.onPrimary,
                                            fontSize = theme.chromeSp(14.5f),
                                            fontWeight = FontWeight.Bold,
                                        ),
                                    ),
                                )
                            }
                        }

                        // 0.75x / 1x Speed Pill
                        Box(
                            modifier = Modifier
                                .heightIn(min = 46.dp)
                                .clip(RoundedCornerShape(MuqimeRadius.pill))
                                .background(palette.surfaceRecessed)
                                .border(1.dp, palette.hairline, RoundedCornerShape(MuqimeRadius.pill))
                                .clickable(role = Role.Button) {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    audio.toggleSpeed()
                                }
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Speed,
                                    contentDescription = null,
                                    tint = palette.brandPine,
                                    modifier = Modifier.size(16.dp),
                                )
                                Text(
                                    text = if (audio.playbackSpeed < 0.9f) {
                                        if (isBn) "০.৭৫×" else "0.75x"
                                    } else {
                                        if (isBn) "১×" else "1x"
                                    },
                                    maxLines = 1,
                                    softWrap = false,
                                    style = banglaTabularStyle(
                                        TextStyle(
                                            color = palette.onSurface,
                                            fontSize = theme.chromeSp(14f),
                                            fontWeight = FontWeight.SemiBold,
                                        ),
                                    ),
                                )
                            }
                        }

                        // 1x / 3x / ∞ Loop Pill
                        Box(
                            modifier = Modifier
                                .heightIn(min = 46.dp)
                                .clip(RoundedCornerShape(MuqimeRadius.pill))
                                .background(if (audio.repeatTarget != 1) palette.badgeSage else palette.surfaceRecessed)
                                .border(1.dp, palette.hairline, RoundedCornerShape(MuqimeRadius.pill))
                                .clickable(role = Role.Button) {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    audio.cycleRepeatMode()
                                }
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Repeat,
                                    contentDescription = null,
                                    tint = palette.brandPine,
                                    modifier = Modifier.size(16.dp),
                                )
                                Text(
                                    text = when (audio.repeatTarget) {
                                        3 -> if (isBn) "৩×" else "3x"
                                        0 -> "∞"
                                        else -> if (isBn) "১×" else "1x"
                                    },
                                    maxLines = 1,
                                    softWrap = false,
                                    style = banglaTabularStyle(
                                        TextStyle(
                                            color = palette.onSurface,
                                            fontSize = theme.chromeSp(14f),
                                            fontWeight = FontWeight.SemiBold,
                                        ),
                                    ),
                                )
                            }
                        }
                    }
                    val audioErr = if (isBn) audio.errorBn else audio.errorEn
                    if (!audioErr.isNullOrBlank()) {
                        Text(
                            text = audioErr,
                            style = banglaStyle(
                                TextStyle(
                                    color = palette.destructiveInk,
                                    fontSize = theme.sp(14f),
                                    lineHeight = theme.sp(21f),
                                ),
                            ),
                        )
                    }
                }

                HorizontalDivider(thickness = 1.dp, color = palette.hairline)

                // Pronunciation Toggle + Display
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = if (isBn) "বাংলা উচ্চারণ ও অর্থ" else "Pronunciation & Meaning",
                        style = banglaStyle(
                            TextStyle(
                                color = palette.mutedText,
                                fontSize = theme.sp(14f),
                                fontWeight = FontWeight.SemiBold,
                            ),
                        ),
                    )
                    Text(
                        text = if (showPronunciation) {
                            if (isBn) "উচ্চারণ লুকান" else "Hide Phonetic"
                        } else {
                            if (isBn) "উচ্চারণ দেখুন" else "Show Phonetic"
                        },
                        style = banglaStyle(
                            TextStyle(
                                color = palette.brandPine,
                                fontSize = theme.sp(14f),
                                fontWeight = FontWeight.SemiBold,
                            ),
                        ),
                        modifier = Modifier
                            .clickable(role = Role.Button) { onTogglePronunciation() }
                            .padding(vertical = 4.dp, horizontal = 4.dp),
                    )
                }

                if (showPronunciation) {
                    Text(
                        text = if (isBn) dua.transliterationBn else dua.transliterationEn,
                        style = banglaStyle(
                            TextStyle(
                                color = palette.secondaryText,
                                fontSize = theme.sp(14.5f),
                                lineHeight = theme.sp(23f),
                            ),
                        ),
                    )
                }

                Text(
                    text = if (isBn) dua.translationBn else dua.translationEn,
                    style = banglaStyle(
                        TextStyle(
                            color = palette.onSurface,
                            fontSize = theme.sp(15.5f),
                            lineHeight = theme.sp(25f),
                        ),
                    ),
                )
            }
        }

        // Phrase-by-Phrase Memorization Breakdown (Chunks)
        if (dua.chunks.size >= 2) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(
                    text = if (isBn) "খণ্ডে খণ্ডে মুখস্থ করুন (${toBnDigitsDua(dua.chunks.size)} অংশ)" else "Memorize Phrase by Phrase (${dua.chunks.size} Parts)",
                    style = banglaStyle(
                        TextStyle(
                            color = palette.onSurface,
                            fontSize = theme.sp(16f),
                            fontWeight = FontWeight.Bold,
                        ),
                    ),
                )
                dua.chunks.forEachIndexed { idx, chunk ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(palette.surfaceRecessed.copy(alpha = 0.6f))
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(24.dp)
                                    .clip(CircleShape)
                                    .background(palette.brandPine),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = if (isBn) toBnDigitsDua(idx + 1) else "${idx + 1}",
                                    style = banglaTabularStyle(
                                        TextStyle(
                                            color = palette.onBrandPine,
                                            fontSize = theme.chromeSp(13f, minFloorSp = 13f),
                                            fontWeight = FontWeight.Bold,
                                        ),
                                    ),
                                )
                            }
                            Text(
                                text = chunk.bn,
                                style = banglaStyle(
                                    TextStyle(
                                        color = palette.onSurface,
                                        fontSize = theme.sp(14.5f),
                                        fontWeight = FontWeight.SemiBold,
                                    ),
                                ),
                                modifier = Modifier.weight(1f),
                            )
                        }
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                            Text(
                                text = chunk.arabic,
                                textAlign = TextAlign.Right,
                                style = TextStyle(
                                    fontFamily = activeFont,
                                    color = palette.onSurface,
                                    fontSize = theme.sp(22f),
                                    lineHeight = theme.sp(42f),
                                    platformStyle = PlatformTextStyle(includeFontPadding = true),
                                ),
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                        if (showPronunciation && chunk.pronBn.isNotBlank()) {
                            Text(
                                text = chunk.pronBn,
                                style = banglaStyle(
                                    TextStyle(
                                        color = palette.mutedText,
                                        fontSize = theme.sp(14f),
                                    ),
                                ),
                            )
                        }
                    }
                }
            }
        }

        // Virtue & Multi-Source Hadith Reference
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(palette.badgeSage.copy(alpha = if (theme.isDark) 0.45f else 0.55f))
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.VerifiedUser,
                    contentDescription = null,
                    tint = palette.brandPine,
                    modifier = Modifier.size(18.dp),
                )
                Text(
                    text = if (isBn) "ফজিলত ও প্রামাণ্য সূত্র" else "Virtue & Authentic Source",
                    style = banglaStyle(
                        TextStyle(
                            color = palette.brandPine,
                            fontSize = theme.sp(15f),
                            fontWeight = FontWeight.Bold,
                        ),
                    ),
                )
            }
            val virtue = if (isBn) dua.virtueBn else dua.virtueEn
            if (virtue.isNotBlank()) {
                Text(
                    text = virtue,
                    style = banglaStyle(
                        TextStyle(
                            color = palette.onSurface,
                            fontSize = theme.sp(14.5f),
                            lineHeight = theme.sp(22.5f),
                        ),
                    ),
                )
            }
            Text(
                text = if (isBn) "সূত্র: ${dua.referenceBn}" else "Source: ${dua.referenceEn}",
                style = banglaStyle(
                    TextStyle(
                        color = palette.secondaryText,
                        fontSize = theme.sp(14f),
                        fontWeight = FontWeight.Medium,
                    ),
                ),
            )
            val note = if (isBn) dua.fiqhNoteBn else dua.fiqhNoteEn
            if (!note.isNullOrBlank()) {
                HorizontalDivider(thickness = 1.dp, color = palette.hairline)
                Text(
                    text = note,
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

        // Next Stage CTA
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 50.dp)
                .clip(RoundedCornerShape(MuqimeRadius.pill))
                .background(palette.primary)
                .tactileClickable(role = Role.Button, onClick = onGoToRecall)
                .padding(horizontal = 18.dp, vertical = 12.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = if (isBn) "পরবর্তী ধাপ: মুখস্থ পরীক্ষা দিন →" else "Next Step: Test Your Recall →",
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

@Composable
private fun Stage2ActiveRecall(
    dua: DailyDuaItem,
    activeArabic: String,
    activeFont: FontFamily,
    isBn: Boolean,
    fullHideMode: Boolean,
    onSelectFullHide: (Boolean) -> Unit,
    revealed: Boolean,
    onReveal: () -> Unit,
    audio: DailyDuaAudioController,
    hasPlayableAudio: Boolean,
    onNeedsMorePractice: () -> Unit,
    onRecalledCorrectly: () -> Unit,
) {
    val theme = LocalMuqimeTheme.current
    val palette = theme.palette
    val haptics = LocalHapticFeedback.current
    val maskedArabic = remember(activeArabic) { buildClozeMaskedArabic(activeArabic) }
    val isPlayingThis = audio.activeDuaId == dua.id && audio.isPlaying

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // Difficulty Level Toggle: Fill-in-Blanks vs Full Recall
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(palette.surfaceRecessed)
                .padding(3.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            listOf(
                false to (if (isBn) "স্তর ১: শব্দ লুকানো" else "Level 1: Blanks"),
                true to (if (isBn) "স্তর ২: সম্পূর্ণ মুখস্থ" else "Level 2: Full Recall"),
            ).forEach { (isFull, label) ->
                val selected = fullHideMode == isFull
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 40.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (selected) palette.surfaceCard else Color.Transparent)
                        .clickable(role = Role.Tab) {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onSelectFullHide(isFull)
                        }
                        .padding(horizontal = 8.dp, vertical = 8.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = label,
                        maxLines = 1,
                        softWrap = false,
                        style = banglaStyle(
                            TextStyle(
                                color = if (selected) palette.brandPine else palette.secondaryText,
                                fontSize = theme.chromeSp(14f),
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            ),
                        ),
                    )
                }
            }
        }

        // Prompt Card (Meaning & Real-Life Trigger)
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            color = palette.surfaceCard,
            border = BorderStroke(1.dp, palette.hairline),
            shadowElevation = 0.dp,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text = if (isBn) "মুহূর্ত: ${dua.occasionBn}" else "Moment: ${dua.occasionEn}",
                    style = banglaStyle(
                        TextStyle(
                            color = palette.brandPine,
                            fontSize = theme.sp(14.5f),
                            fontWeight = FontWeight.Bold,
                        ),
                    ),
                )
                Text(
                    text = if (isBn) dua.translationBn else dua.translationEn,
                    style = banglaStyle(
                        TextStyle(
                            color = palette.onSurface,
                            fontSize = theme.sp(15.5f),
                            lineHeight = theme.sp(24f),
                        ),
                    ),
                )

                HorizontalDivider(thickness = 1.dp, color = palette.hairline)

                if (!revealed) {
                    if (!fullHideMode) {
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                            Text(
                                text = maskedArabic,
                                textAlign = TextAlign.Right,
                                style = TextStyle(
                                    fontFamily = activeFont,
                                    color = palette.onSurface,
                                    fontSize = theme.sp(25f),
                                    lineHeight = theme.sp(50f),
                                    platformStyle = PlatformTextStyle(includeFontPadding = true),
                                ),
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                    } else {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 18.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.VisibilityOff,
                                contentDescription = null,
                                tint = palette.mutedText,
                                modifier = Modifier.size(28.dp),
                            )
                            Text(
                                text = if (isBn) "মনে মনে সম্পূর্ণ আরবি দোয়াটি বলুন" else "Recite the full Arabic dua from memory",
                                textAlign = TextAlign.Center,
                                style = banglaStyle(
                                    TextStyle(
                                        color = palette.secondaryText,
                                        fontSize = theme.sp(15f),
                                    ),
                                ),
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 50.dp)
                            .clip(RoundedCornerShape(MuqimeRadius.pill))
                            .background(palette.primary)
                            .tactileClickable(role = Role.Button, onClick = onReveal)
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
                } else {
                    // Revealed Full Answer + Audio Verification + Honest Self-Rating
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                        Text(
                            text = activeArabic,
                            textAlign = TextAlign.Right,
                            style = TextStyle(
                                fontFamily = activeFont,
                                color = palette.onSurface,
                                fontSize = theme.sp(26f),
                                lineHeight = theme.sp(52f),
                                platformStyle = PlatformTextStyle(includeFontPadding = true),
                            ),
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                    Text(
                        text = if (isBn) dua.transliterationBn else dua.transliterationEn,
                        style = banglaStyle(
                            TextStyle(
                                color = palette.secondaryText,
                                fontSize = theme.sp(14.5f),
                                lineHeight = theme.sp(22f),
                            ),
                        ),
                    )
                    if (hasPlayableAudio) {
                        Box(
                            modifier = Modifier
                                .heightIn(min = 42.dp)
                                .clip(RoundedCornerShape(999.dp))
                                .background(palette.surfaceRecessed)
                                .clickable(role = Role.Button) { audio.togglePlay(dua) }
                                .padding(horizontal = 14.dp, vertical = 8.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Icon(
                                    imageVector = if (isPlayingThis) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                    contentDescription = null,
                                    tint = palette.brandPine,
                                    modifier = Modifier.size(18.dp),
                                )
                                Text(
                                    text = if (isPlayingThis) {
                                        if (isBn) "অডিও চলছে..." else "Playing..."
                                    } else {
                                        if (isBn) "অডিও শুনে মিলিয়ে নিন" else "Verify With Audio"
                                    },
                                    style = banglaStyle(
                                        TextStyle(
                                            color = palette.brandPine,
                                            fontSize = theme.chromeSp(14f),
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

        if (revealed) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = if (isBn) "আপনার কি সঠিকভাবে মনে পড়েছে?" else "Did you recall it accurately?",
                    style = banglaStyle(
                        TextStyle(
                            color = palette.onSurface,
                            fontSize = theme.sp(15f),
                            fontWeight = FontWeight.SemiBold,
                        ),
                    ),
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(MuqimeRadius.pill))
                            .background(palette.badgePeach)
                            .tactileClickable(role = Role.Button, onClick = onNeedsMorePractice)
                            .padding(horizontal = 10.dp, vertical = 12.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = if (isBn) "আবার প্র্যাকটিস" else "Practice Again",
                            maxLines = 1,
                            softWrap = false,
                            style = banglaStyle(
                                TextStyle(
                                    color = palette.onBadgePeach,
                                    fontSize = theme.chromeSp(14f),
                                    fontWeight = FontWeight.Bold,
                                ),
                            ),
                        )
                    }
                    Box(
                        modifier = Modifier
                            .weight(1.15f)
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(MuqimeRadius.pill))
                            .background(palette.primary)
                            .tactileClickable(role = Role.Button, onClick = onRecalledCorrectly)
                            .padding(horizontal = 10.dp, vertical = 12.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = if (isBn) "সঠিক মনে পড়েছে ✓" else "Recalled ✓",
                            maxLines = 1,
                            softWrap = false,
                            style = banglaStyle(
                                TextStyle(
                                    color = palette.onPrimary,
                                    fontSize = theme.chromeSp(14f),
                                    fontWeight = FontWeight.Bold,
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
private fun Stage3HapticCounter(
    dua: DailyDuaItem,
    activeArabic: String,
    activeFont: FontFamily,
    isBn: Boolean,
    repeatGoal: Int,
    repeatDone: Int,
    onChangeGoal: (Int) -> Unit,
    onIncrement: () -> Unit,
    onReset: () -> Unit,
    onSaveMemorized: () -> Unit,
    isMemorized: Boolean,
) {
    val theme = LocalMuqimeTheme.current
    val palette = theme.palette
    val ratio = if (repeatGoal <= 0) 0f else (repeatDone.toFloat() / repeatGoal.toFloat()).coerceIn(0f, 1f)
    val isFinished = repeatDone >= repeatGoal

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // Target Count Picker (3x / 7x / 33x / 100x — covers all Morning/Evening Sunnah counts!)
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            listOf(3, 7, 33, 100).forEach { goal ->
                val selected = repeatGoal == goal
                Box(
                    modifier = Modifier
                        .heightIn(min = 38.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(if (selected) palette.brandPine else palette.surfaceRecessed)
                        .clickable(role = Role.Tab) { onChangeGoal(goal) }
                        .padding(horizontal = 14.dp, vertical = 6.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = if (isBn) "${toBnDigitsDua(goal)} বার" else "${goal}x",
                        maxLines = 1,
                        softWrap = false,
                        style = banglaTabularStyle(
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

        // Compact Arabic Reminder
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Text(
                text = activeArabic,
                textAlign = TextAlign.Center,
                style = TextStyle(
                    fontFamily = activeFont,
                    color = palette.onSurface,
                    fontSize = theme.sp(22f),
                    lineHeight = theme.sp(42f),
                    platformStyle = PlatformTextStyle(includeFontPadding = true),
                ),
                modifier = Modifier.fillMaxWidth(),
            )
        }

        // Tactile Circular Haptic Tap Pad
        Box(
            modifier = Modifier
                .size(186.dp)
                .clip(CircleShape)
                .background(if (isFinished) palette.badgeSage else palette.surfaceCard)
                .tactileClickable(role = Role.Button, onClick = onIncrement),
            contentAlignment = Alignment.Center,
        ) {
            val ringTrack = palette.hairline
            val ringActive = if (isFinished) palette.primary else palette.brandPine
            Canvas(modifier = Modifier.fillMaxSize().padding(8.dp)) {
                val stroke = Stroke(width = 10.dp.toPx(), cap = StrokeCap.Round)
                drawArc(
                    color = ringTrack,
                    startAngle = -90f,
                    sweepAngle = 360f,
                    useCenter = false,
                    topLeft = Offset.Zero,
                    size = Size(size.width, size.height),
                    style = stroke,
                )
                drawArc(
                    color = ringActive,
                    startAngle = -90f,
                    sweepAngle = 360f * ratio,
                    useCenter = false,
                    topLeft = Offset.Zero,
                    size = Size(size.width, size.height),
                    style = stroke,
                )
            }
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = if (isBn) {
                        "${toBnDigitsDua(repeatDone)} / ${toBnDigitsDua(repeatGoal)}"
                    } else {
                        "$repeatDone / $repeatGoal"
                    },
                    style = banglaTabularStyle(
                        TextStyle(
                            color = palette.onSurface,
                            fontSize = theme.sp(28f),
                            fontWeight = FontWeight.Bold,
                        ),
                    ),
                )
                Text(
                    text = if (isFinished) {
                        if (isBn) "মাশাআল্লাহ, পূর্ণ!" else "Completed!"
                    } else {
                        if (isBn) "পড়ে ট্যাপ করুন" else "Tap each recital"
                    },
                    style = banglaStyle(
                        TextStyle(
                            color = palette.brandPine,
                            fontSize = theme.sp(14f),
                            fontWeight = FontWeight.SemiBold,
                        ),
                    ),
                )
            }
        }

        // Reset + Save Memorized Actions
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .clip(RoundedCornerShape(MuqimeRadius.pill))
                    .background(palette.surfaceRecessed)
                    .border(1.dp, palette.hairline, RoundedCornerShape(MuqimeRadius.pill))
                    .tactileClickable(role = Role.Button, onClick = onReset)
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                contentAlignment = Alignment.Center,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = null,
                        tint = palette.onSurface,
                        modifier = Modifier.size(18.dp),
                    )
                    Text(
                        text = if (isBn) "রিসেট" else "Reset",
                        maxLines = 1,
                        softWrap = false,
                        style = banglaStyle(
                            TextStyle(
                                color = palette.onSurface,
                                fontSize = theme.chromeSp(14f),
                                fontWeight = FontWeight.SemiBold,
                            ),
                        ),
                    )
                }
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .clip(RoundedCornerShape(MuqimeRadius.pill))
                    .background(palette.primary)
                    .tactileClickable(role = Role.Button, onClick = onSaveMemorized)
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = if (isMemorized) {
                        if (isBn) "মুখস্থ সংরক্ষিত ✓ (রিভিশন সেট)" else "Memorized ✓ (Review Set)"
                    } else {
                        if (isBn) "মুখস্থ হিসেবে সংরক্ষণ করুন" else "Mark as Memorized"
                    },
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis,
                    style = banglaStyle(
                        TextStyle(
                            color = palette.onPrimary,
                            fontSize = theme.chromeSp(14.5f),
                            fontWeight = FontWeight.Bold,
                        ),
                    ),
                )
            }
        }
    }
}

/**
 * Masks ~45% of Arabic words deterministically with calm blanks for Stage 2 Cloze Active Recall.
 */
internal fun buildClozeMaskedArabic(arabic: String): String {
    val words = arabic.trim().split(Regex("\\s+"))
    if (words.size <= 2) return "━━━━━"
    return words.mapIndexed { idx, w ->
        if (idx == 0 || idx % 2 == 0) w else "━━━━"
    }.joinToString(" ")
}
