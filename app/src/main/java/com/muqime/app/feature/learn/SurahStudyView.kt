package com.muqime.app.feature.learn

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.DownloadDone
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.RepeatOne
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.muqime.app.R
import com.muqime.app.core.audio.OfflineAudioManager
import com.muqime.app.core.designsystem.BanglaPlatformStyle
import com.muqime.app.core.designsystem.LocalMuqimeTheme
import com.muqime.app.core.designsystem.MuqimeMotion
import com.muqime.app.core.designsystem.banglaStyle
import com.muqime.app.core.designsystem.banglaTabularStyle
import com.muqime.app.core.designsystem.tactileClickable

enum class SurahStudyMode {
    READ,
    MEMORIZE,
    MEANING,
}

@Composable
fun SurahStudyView(
    step: SalahStep,
    isBn: Boolean,
    isActivePage: Boolean,
    scriptStyle: QuranScriptStyle,
    onChangeScript: (QuranScriptStyle) -> Unit,
    showPronunciation: Boolean,
    onTogglePronunciation: () -> Unit,
    memorizedKeys: Set<String>,
    onToggleMemorized: (String) -> Unit,
    onOpenOfflineAudioSettings: (() -> Unit)? = null,
    showStepHeading: Boolean = true,
    footerContent: (@Composable () -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val theme = LocalMuqimeTheme.current
    val palette = theme.palette
    val haptics = LocalHapticFeedback.current
    val motionEnabled = MuqimeMotion.rememberEnabled()
    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState()

    val indoPakFont = remember { FontFamily(Font(R.font.indopak_quran)) }
    val uthmaniFont = remember { FontFamily(Font(R.font.amiri_quran)) }
    val activeQuranFont = if (scriptStyle == QuranScriptStyle.INDOPAK) indoPakFont else uthmaniFont

    val audioController = remember(step.id) {
        SurahAudioController(context = context, ayahs = step.ayahs, scope = scope)
    }
    val cacheVersion by OfflineAudioManager.cacheVersion.collectAsState()
    LaunchedEffect(cacheVersion, step.id) {
        audioController.refreshCachedState()
    }
    DisposableEffect(step.id) {
        onDispose { audioController.release() }
    }
    LaunchedEffect(isActivePage) {
        if (!isActivePage) audioController.stop()
    }
    val audioState = audioController.state

    var mode by remember(step.id) { mutableStateOf(SurahStudyMode.READ) }
    var arabicSizeSp by remember { mutableFloatStateOf(30f) }
    val revealedMap = remember(step.id, mode) { mutableStateMapOf<Int, Boolean>() }
    val repeatCounts = remember(step.id) { mutableStateMapOf<Int, Int>() }

    val totalAyahs = step.ayahs.size
    val memorizedInStep = step.ayahs.count { "${step.id}:${it.number}" in memorizedKeys }
    val allOfflineCached = step.ayahs.isNotEmpty() &&
        step.ayahs.all { it.globalNumber in audioState.cachedGlobalNumbers }
    val bismillahText = if (scriptStyle == QuranScriptStyle.INDOPAK) {
        step.bismillahIndopak ?: step.bismillahArabic
    } else {
        step.bismillahArabic
    }
    val showAudioDock = audioState.activeAyahNumber != null ||
        audioState.isPlaying ||
        audioState.isLoading ||
        audioState.downloadingProgress != null ||
        !audioState.errorBn.isNullOrBlank() ||
        !audioState.errorEn.isNullOrBlank()

    // Smoothly auto-scroll active Ayah into comfortable center view whenever playback advances
    LaunchedEffect(audioState.activeAyahNumber, audioState.isPlaying, mode, bismillahText) {
        val activeNum = audioState.activeAyahNumber ?: return@LaunchedEffect
        if (!audioState.isPlaying && !audioState.isLoading) return@LaunchedEffect
        val ayahIdx = step.ayahs.indexOfFirst { it.number == activeNum }
        if (ayahIdx < 0) return@LaunchedEffect

        val prefixCount = 1 +
            (if (mode != SurahStudyMode.READ) 1 else 0) +
            (if (!bismillahText.isNullOrBlank()) 1 else 0)
        val targetIndex = prefixCount + ayahIdx

        val layoutInfo = listState.layoutInfo
        val viewportHeight = (layoutInfo.viewportEndOffset - layoutInfo.viewportStartOffset).coerceAtLeast(0)
        val visibleItem = layoutInfo.visibleItemsInfo.firstOrNull { it.index == targetIndex }
        val itemHeight = visibleItem?.size ?: (viewportHeight / 3)
        val dockAllowance = if (viewportHeight > 320) 110 else 0
        val centerOffset = -(((viewportHeight - dockAllowance - itemHeight) / 2).coerceAtLeast(20))
        listState.animateScrollToItem(index = targetIndex, scrollOffset = centerOffset)
    }

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                top = 2.dp,
                bottom = if (showAudioDock) 98.dp else 12.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item(key = "surah_controls_${step.id}", contentType = "surah_controls") {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
        // 1. Surah Title + Memorized Counter + Arabic Size Controls
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                if (showStepHeading) {
                    Text(
                        text = if (isBn) step.headingBn else step.headingEn,
                        style = banglaStyle(
                            TextStyle(
                                color = palette.onSurface,
                                fontSize = theme.sp(18f),
                                fontWeight = FontWeight.Bold,
                            ),
                        ),
                    )
                }
                Text(
                    text = if (isBn) {
                        "মুখস্থ: ${toBnDigitsSurah(memorizedInStep)} / ${toBnDigitsSurah(totalAyahs)} আয়াত"
                    } else {
                        "Memorized: $memorizedInStep / $totalAyahs ayahs"
                    },
                    style = banglaTabularStyle(
                        TextStyle(
                            color = if (memorizedInStep > 0) palette.brandPine else palette.secondaryText,
                            fontSize = theme.sp(14.5f),
                            fontWeight = FontWeight.SemiBold,
                        ),
                    ),
                )
            }

            // Live Mushaf Font Size Stepper (অ- / অ+, borderless tonal pill, >=42dp touch height)
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(palette.surfaceRecessed)
                    .padding(3.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(width = 44.dp, height = 40.dp)
                        .clip(RoundedCornerShape(9.dp))
                        .background(palette.surfaceCard)
                        .clickable(role = Role.Button) {
                            if (arabicSizeSp > 24f) {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                arabicSizeSp -= 2f
                            }
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = if (isBn) "অ−" else "A−",
                        style = banglaStyle(
                            TextStyle(
                                color = if (arabicSizeSp > 24f) palette.onSurface else palette.disabledText,
                                fontSize = theme.sp(14f),
                                fontWeight = FontWeight.Bold,
                            ),
                        ),
                    )
                }
                Box(
                    modifier = Modifier
                        .size(width = 44.dp, height = 40.dp)
                        .clip(RoundedCornerShape(9.dp))
                        .background(palette.surfaceCard)
                        .clickable(role = Role.Button) {
                            if (arabicSizeSp < 42f) {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                arabicSizeSp += 2f
                            }
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = if (isBn) "অ+" else "A+",
                        style = banglaStyle(
                            TextStyle(
                                color = if (arabicSizeSp < 42f) palette.onSurface else palette.disabledText,
                                fontSize = theme.sp(14f),
                                fontWeight = FontWeight.Bold,
                            ),
                        ),
                    )
                }
            }
        }

        // 2. Reading Script Switcher (Indo-Pak Hafezi default <-> Uthmani) + Pronunciation Toggle
        @OptIn(ExperimentalLayoutApi::class)
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalArrangement = Arrangement.spacedBy(8.dp),
            itemVerticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(palette.surfaceRecessed)
                    .padding(3.dp),
                horizontalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                val scriptOptions = listOf(
                    QuranScriptStyle.INDOPAK to (if (isBn) "হাফেজী" else "Indo-Pak"),
                    QuranScriptStyle.UTHMANI to (if (isBn) "উসমানি" else "Uthmani"),
                )
                scriptOptions.forEach { (style, label) ->
                    val selected = style == scriptStyle
                    val chipBg by animateColorAsState(
                        targetValue = if (selected) {
                            if (theme.isDark) palette.onSurface.copy(alpha = 0.14f) else palette.surfaceCard
                        } else {
                            Color.Transparent
                        },
                        animationSpec = MuqimeMotion.colorTween(160, motionEnabled),
                        label = "scriptBg_${style.name}",
                    )
                    Box(
                        modifier = Modifier
                            .heightIn(min = 40.dp)
                            .clip(RoundedCornerShape(9.dp))
                            .background(chipBg)
                            .clickable(role = Role.RadioButton) {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onChangeScript(style)
                            }
                            .padding(horizontal = 13.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = label,
                            maxLines = 1,
                            softWrap = false,
                            style = banglaStyle(
                                TextStyle(
                                    color = if (selected) palette.onSurface else palette.mutedText,
                                    fontSize = theme.chromeSp(14f),
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                ),
                            ),
                        )
                    }
                }
            }

            // Pronunciation Toggle Pill (borderless tonal state)
            Box(
                modifier = Modifier
                    .heightIn(min = 44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (showPronunciation) palette.badgeSage else palette.surfaceRecessed)
                    .clickable(role = Role.Switch) {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onTogglePronunciation()
                    }
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = if (isBn) {
                        if (showPronunciation) "বাংলা উচ্চারণ: চালু" else "বাংলা উচ্চারণ: বন্ধ"
                    } else {
                        if (showPronunciation) "Phonetic: On" else "Phonetic: Off"
                    },
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis,
                    style = banglaStyle(
                        TextStyle(
                            color = if (showPronunciation) palette.onBadgeSage else palette.mutedText,
                            fontSize = theme.chromeSp(14f),
                            fontWeight = FontWeight.SemiBold,
                        ),
                    ),
                )
            }
        }

        // 3. 3-Mode Borderless Tonal Switcher: Read / Memorize / Meaning
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min)
                .clip(RoundedCornerShape(14.dp))
                .background(palette.surfaceRecessed)
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            val modeOptions = listOf(
                SurahStudyMode.READ to (if (isBn) "পড়ুন" else "Read"),
                SurahStudyMode.MEMORIZE to (if (isBn) "মুখস্থ" else "Memorize"),
                SurahStudyMode.MEANING to (if (isBn) "অর্থ পরীক্ষা" else "Meaning"),
            )
            modeOptions.forEach { (m, label) ->
                val selected = m == mode
                val selectedSurface = if (theme.isDark) palette.onSurface.copy(alpha = 0.14f) else palette.surfaceCard
                val bg by animateColorAsState(
                    targetValue = if (selected) selectedSurface else Color.Transparent,
                    animationSpec = MuqimeMotion.colorTween(160, motionEnabled),
                    label = "surahModeBg",
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .heightIn(min = 42.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(bg)
                        .clickable(role = Role.Tab) {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            mode = m
                        }
                        .padding(horizontal = 4.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = label,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis,
                        style = banglaStyle(
                            TextStyle(
                                color = if (selected) palette.onSurface else palette.mutedText,
                                fontSize = theme.chromeSp(14f),
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            ),
                        ),
                    )
                }
            }
        }

        // 4. Clean 2-Row Surah Audio Player Bar (gives reciter & status full width without crowding)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(palette.surfaceRecessed.copy(alpha = 0.65f))
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                // Play / Pause Full Surah Button (48dp)
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(palette.brandPine)
                        .clickable(role = Role.Button) {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            audioController.toggleFullSurah()
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    if (audioState.isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.dp,
                            color = palette.onBrandPine,
                        )
                    } else {
                        Icon(
                            imageVector = if (audioState.isPlaying) {
                                Icons.Rounded.Pause
                            } else {
                                Icons.Rounded.PlayArrow
                            },
                            contentDescription = if (isBn) "সম্পূর্ণ সূরা শুনুন" else "Play full surah",
                            tint = palette.onBrandPine,
                            modifier = Modifier.size(24.dp),
                        )
                    }
                }

                // Reciter + Live Status (full breathing room!)
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Text(
                        text = if (isBn) "ক্বারী আল-হুসারী" else "Sheikh Al-Husary",
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        style = banglaStyle(
                            TextStyle(
                                color = palette.onSurface,
                                fontSize = theme.sp(15f),
                                fontWeight = FontWeight.Bold,
                            ),
                        ),
                    )
                    val statusText = when {
                        audioState.downloadingProgress != null -> {
                            val (done, total) = audioState.downloadingProgress
                            if (isBn) {
                                "সেভ হচ্ছে (${toBnDigitsSurah(done)}/${toBnDigitsSurah(total)})..."
                            } else {
                                "Saving ($done/$total)..."
                            }
                        }
                        audioState.isPlaying && audioState.activeAyahNumber != null -> {
                            val n = audioState.activeAyahNumber
                            if (isBn) "আয়াত ${toBnDigitsSurah(n)} চলছে" else "Playing Ayah $n"
                        }
                        audioState.isLoading -> if (isBn) "লোড হচ্ছে..." else "Loading..."
                        allOfflineCached -> if (isBn) "অফলাইনে সংরক্ষিত" else "Saved offline"
                        else -> if (isBn) "সম্পূর্ণ সূরা শুনুন" else "Listen to full surah"
                    }
                    Text(
                        text = statusText,
                        style = banglaTabularStyle(
                            TextStyle(
                                color = if (allOfflineCached && !audioState.isPlaying) palette.brandPine else palette.mutedText,
                                fontSize = theme.sp(14f),
                            ),
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            // Row 2: Speed, Repeat & Offline Save Chips (FlowRow guarantees zero squeeze at any scale)
            @OptIn(ExperimentalLayoutApi::class)
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                itemVerticalAlignment = Alignment.CenterVertically,
            ) {
                // Speed Control (1.0x / 0.75x)
                Box(
                    modifier = Modifier
                        .heightIn(min = 40.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (audioState.speed < 0.95f) palette.badgeSage else palette.surfaceCard)
                        .clickable(role = Role.Button) {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            audioController.toggleSpeed()
                        }
                        .padding(horizontal = 12.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    val speedLabel = if (audioState.speed < 0.95f) {
                        if (isBn) "গতি ০.৭৫×" else "Speed 0.75x"
                    } else {
                        if (isBn) "গতি ১×" else "Speed 1x"
                    }
                    Text(
                        text = speedLabel,
                        maxLines = 1,
                        softWrap = false,
                        style = banglaTabularStyle(
                            TextStyle(
                                color = if (audioState.speed < 0.95f) palette.onBadgeSage else palette.onSurface,
                                fontSize = theme.chromeSp(14f),
                                fontWeight = FontWeight.SemiBold,
                            ),
                        ),
                    )
                }

                // Repeat Control (1x -> 3x -> Loop)
                Box(
                    modifier = Modifier
                        .heightIn(min = 40.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(
                            if (audioState.repeatMode != AudioRepeatMode.ONCE) {
                                palette.badgeSage
                            } else {
                                palette.surfaceCard
                            },
                        )
                        .clickable(role = Role.Button) {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            audioController.cycleRepeatMode()
                        }
                        .padding(horizontal = 12.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(
                            imageVector = if (audioState.repeatMode == AudioRepeatMode.LOOP_AYAH) {
                                Icons.Rounded.RepeatOne
                            } else {
                                Icons.Rounded.Repeat
                            },
                            contentDescription = if (isBn) "পুনরাবৃত্তি মোড" else "Repeat mode",
                            tint = if (audioState.repeatMode != AudioRepeatMode.ONCE) {
                                palette.onBadgeSage
                            } else {
                                palette.secondaryText
                            },
                            modifier = Modifier.size(16.dp),
                        )
                        val repText = when (audioState.repeatMode) {
                            AudioRepeatMode.ONCE -> if (isBn) "১×" else "1x"
                            AudioRepeatMode.THREE_TIMES -> if (isBn) "৩×" else "3x"
                            AudioRepeatMode.LOOP_AYAH -> "∞"
                        }
                        Text(
                            text = repText,
                            maxLines = 1,
                            softWrap = false,
                            style = banglaTabularStyle(
                                TextStyle(
                                    color = if (audioState.repeatMode != AudioRepeatMode.ONCE) {
                                        palette.onBadgeSage
                                    } else {
                                        palette.onSurface
                                    },
                                    fontSize = theme.chromeSp(14f),
                                    fontWeight = FontWeight.Bold,
                                ),
                            ),
                        )
                    }
                }

                // 1-Tap Offline Save Surah Pill
                Box(
                    modifier = Modifier
                        .heightIn(min = 40.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (allOfflineCached) palette.badgeSage else palette.surfaceCard)
                        .clickable(
                            enabled = !allOfflineCached && audioState.downloadingProgress == null,
                            role = Role.Button,
                        ) {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            audioController.downloadAllOffline()
                        }
                        .padding(horizontal = 12.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        when {
                            audioState.downloadingProgress != null -> {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(15.dp),
                                    strokeWidth = 2.dp,
                                    color = palette.brandPine,
                                )
                            }
                            allOfflineCached -> {
                                Icon(
                                    imageVector = Icons.Rounded.DownloadDone,
                                    contentDescription = null,
                                    tint = palette.onBadgeSage,
                                    modifier = Modifier.size(17.dp),
                                )
                            }
                            else -> {
                                Icon(
                                    imageVector = Icons.Rounded.Download,
                                    contentDescription = null,
                                    tint = palette.onSurface,
                                    modifier = Modifier.size(17.dp),
                                )
                            }
                        }
                        Text(
                            text = when {
                                audioState.downloadingProgress != null -> if (isBn) "সেভ হচ্ছে..." else "Saving..."
                                allOfflineCached -> if (isBn) "অফলাইনে আছে" else "Offline"
                                else -> if (isBn) "অফলাইনে সেভ" else "Save offline"
                            },
                            maxLines = 1,
                            softWrap = false,
                            style = banglaStyle(
                                TextStyle(
                                    color = if (allOfflineCached) palette.onBadgeSage else palette.onSurface,
                                    fontSize = theme.chromeSp(14f),
                                    fontWeight = FontWeight.SemiBold,
                                ),
                            ),
                        )
                    }
                }
            }

            // Inline Offline/Playback Error Banner (graceful recovery)
            val err = if (isBn) audioState.errorBn else audioState.errorEn
            if (!err.isNullOrBlank() && !showAudioDock) {
                OfflineAudioErrorNotice(
                    message = err,
                    showSettingsJump = audioState.isOfflineMissingError && onOpenOfflineAudioSettings != null,
                    isBn = isBn,
                    onOpenSettings = { onOpenOfflineAudioSettings?.invoke() },
                )
            }
        }

        // Respectful Makhraj Educational Notice when Bangla Pronunciation is shown (open-canvas style)
        if (showPronunciation) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 2.dp, bottom = 4.dp),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Box(
                    modifier = Modifier
                        .padding(top = 3.dp)
                        .width(3.dp)
                        .height(36.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(palette.brandPine.copy(alpha = 0.55f)),
                )
                Text(
                    text = if (isBn) {
                        "বাংলা উচ্চারণে আরবির নিখুঁত মাখরাজ প্রকাশ পায় না; শুদ্ধ তেলাওয়াতের জন্য অনুগ্রহ করে বিল্ট-ইন অডিও অনুসরণ করুন।"
                    } else {
                        "Bangla transliteration cannot capture exact Arabic makhraj; please follow the built-in audio for accurate recitation."
                    },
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
            }
        }

        // Active-Recall Hint + Hide/Reveal All Bar (in Memorize & Meaning modes)
        if (mode != SurahStudyMode.READ) {
            item(key = "surah_recall_${step.id}") {
            val allRevealed = step.ayahs.all { revealedMap[it.number] == true }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(palette.surfaceRecessed.copy(alpha = 0.7f))
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = if (mode == SurahStudyMode.MEMORIZE) {
                        if (isBn) "অর্থ দেখে আরবি বলুন, যাচাইয়ে ট্যাপ করুন" else "Recall Arabic from meaning; tap to check"
                    } else {
                        if (isBn) "আরবি পড়ে অর্থ মনে করুন, যাচাইয়ে ট্যাপ করুন" else "Read Arabic, recall meaning; tap to check"
                    },
                    style = banglaStyle(
                        TextStyle(
                            color = palette.mutedText,
                            fontSize = theme.sp(14f),
                        ),
                    ),
                    modifier = Modifier.weight(1f),
                )
                Spacer(Modifier.size(8.dp))
                Text(
                    text = if (allRevealed) {
                        if (isBn) "সব লুকান" else "Hide All"
                    } else {
                        if (isBn) "সব দেখান" else "Show All"
                    },
                    maxLines = 1,
                    softWrap = false,
                    style = banglaStyle(
                        TextStyle(
                            color = palette.brandPine,
                            fontSize = theme.chromeSp(14f),
                            fontWeight = FontWeight.Bold,
                        ),
                    ),
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable(role = Role.Button) {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            val target = !allRevealed
                            step.ayahs.forEach { revealedMap[it.number] = target }
                        }
                        .padding(horizontal = 8.dp, vertical = 8.dp),
                )
            }
            }
        }

        // Centered Mushaf Bismillah Header (for Surahs 108, 112, 113, 114)
        if (!bismillahText.isNullOrBlank()) {
            item(key = "surah_bismillah_${step.id}") {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Text(
                    text = bismillahText,
                    color = palette.onSurface.copy(alpha = 0.92f),
                    style = TextStyle(
                        fontFamily = activeQuranFont,
                        fontSize = (arabicSizeSp * 0.88f).sp,
                        lineHeight = (arabicSizeSp * 2.0f).sp,
                        textAlign = TextAlign.Center,
                        platformStyle = PlatformTextStyle(includeFontPadding = true),
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                )
            }
            }
        }

        // Seamless Mushaf Ayah Sections directly on canvas (borderless illumination ONLY when playing!)
        itemsIndexed(step.ayahs, key = { _, ayah -> "surah_ayah_${step.id}_${ayah.number}" }) { idx, ayah ->
            val memKey = "${step.id}:${ayah.number}"
            val isMemorized = memKey in memorizedKeys
            val isRevealed = revealedMap[ayah.number] == true
            val reps = repeatCounts[ayah.number] ?: 0
            val hideArabic = mode == SurahStudyMode.MEMORIZE && !isRevealed
            val hideMeaning = mode == SurahStudyMode.MEANING && !isRevealed
            val isThisAyahActive = audioState.activeAyahNumber == ayah.number
            val isThisAyahPlaying = isThisAyahActive && audioState.isPlaying
            val isThisAyahLoading = isThisAyahActive && audioState.isLoading

            val rowBg by animateColorAsState(
                targetValue = if (isThisAyahActive) {
                    if (theme.isDark) Color(0xFF14271D) else Color(0xFFEAF5EC)
                } else {
                    Color.Transparent
                },
                animationSpec = MuqimeMotion.colorTween(200, motionEnabled),
                label = "ayahActiveBg",
            )
            val rowBorder by animateColorAsState(
                targetValue = if (isThisAyahActive) {
                    if (theme.isDark) Color(0xFF3E7B5A) else palette.brandPine.copy(alpha = 0.38f)
                } else {
                    Color.Transparent
                },
                animationSpec = MuqimeMotion.colorTween(200, motionEnabled),
                label = "ayahActiveBorder",
            )

            Column(modifier = Modifier.fillMaxWidth()) {
                if (idx > 0 && !isThisAyahActive) {
                    HorizontalDivider(thickness = 1.dp, color = palette.hairline)
                }
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(rowBg)
                        .then(
                            if (isThisAyahActive) {
                                Modifier.border(
                                    BorderStroke(1.5.dp, rowBorder),
                                    RoundedCornerShape(18.dp),
                                )
                            } else {
                                Modifier
                            },
                        )
                        .then(
                            if (mode != SurahStudyMode.READ) {
                                Modifier.tactileClickable(pressedScale = 0.99f) {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    revealedMap[ayah.number] = !isRevealed
                                }
                            } else {
                                Modifier
                            },
                        )
                        .padding(
                            horizontal = if (isThisAyahActive) 14.dp else 2.dp,
                            vertical = 14.dp,
                        ),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    // Ayah Header Row: Badge + Ayah Audio Play + Repeat Counter + Memorized Toggle
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            val badgeBg = when {
                                isThisAyahActive -> palette.brandPine
                                isMemorized -> palette.badgeSage
                                else -> palette.surfaceRecessed
                            }
                            val badgeFg = when {
                                isThisAyahActive -> palette.onBrandPine
                                isMemorized -> palette.onBadgeSage
                                else -> palette.secondaryText
                            }
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(badgeBg)
                                    .padding(horizontal = 10.dp, vertical = 5.dp),
                            ) {
                                Text(
                                    text = if (isBn) "আয়াত ${toBnDigitsSurah(ayah.number)}" else "Ayah ${ayah.number}",
                                    style = banglaTabularStyle(
                                        TextStyle(
                                            color = badgeFg,
                                            fontSize = theme.sp(14f),
                                            fontWeight = FontWeight.Bold,
                                        ),
                                    ),
                                )
                            }

                            // Per-Ayah Audio Play / Pause (44dp comfortable touch area wrapping 36dp circle)
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .clickable(role = Role.Button) {
                                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        audioController.toggleAyah(ayah)
                                    },
                                contentAlignment = Alignment.Center,
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(if (isThisAyahPlaying) palette.brandPine else palette.surfaceRecessed),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    if (isThisAyahLoading) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(16.dp),
                                            strokeWidth = 2.dp,
                                            color = palette.brandPine,
                                        )
                                    } else {
                                        Icon(
                                            imageVector = if (isThisAyahPlaying) {
                                                Icons.Rounded.Pause
                                            } else {
                                                Icons.Rounded.PlayArrow
                                            },
                                            contentDescription = if (isBn) {
                                                "আয়াত ${toBnDigitsSurah(ayah.number)} শুনুন"
                                            } else {
                                                "Play ayah ${ayah.number}"
                                            },
                                            tint = if (isThisAyahPlaying) palette.onBrandPine else palette.onSurface,
                                            modifier = Modifier.size(19.dp),
                                        )
                                    }
                                }
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            if (mode == SurahStudyMode.MEMORIZE) {
                                Box(
                                    modifier = Modifier
                                        .heightIn(min = 38.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(if (reps >= 3) palette.badgeSage else palette.surfaceRecessed)
                                        .clickable(role = Role.Button) {
                                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            val next = if (reps >= 3) 0 else reps + 1
                                            repeatCounts[ayah.number] = next
                                            if (next == 3 && !isMemorized) {
                                                onToggleMemorized(memKey)
                                            }
                                        }
                                        .padding(horizontal = 10.dp, vertical = 6.dp),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text = if (isBn) {
                                            "পড়া ${toBnDigitsSurah(reps)}/৩"
                                        } else {
                                            "Repeat $reps/3"
                                        },
                                        style = banglaTabularStyle(
                                            TextStyle(
                                                color = if (reps >= 3) palette.onBadgeSage else palette.onSurface,
                                                fontSize = theme.sp(14f),
                                                fontWeight = FontWeight.SemiBold,
                                            ),
                                        ),
                                    )
                                }
                            }

                            // 44dp comfortable touch target wrapping the crisp 30dp check circle
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .clickable(role = Role.Checkbox) {
                                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onToggleMemorized(memKey)
                                    },
                                contentAlignment = Alignment.Center,
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(30.dp)
                                        .clip(CircleShape)
                                        .background(if (isMemorized) palette.brandPine else palette.surfaceRecessed),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Check,
                                        contentDescription = if (isBn) "মুখস্থ চিহ্নিত করুন" else "Mark memorized",
                                        tint = if (isMemorized) palette.onBrandPine else palette.mutedText.copy(alpha = 0.55f),
                                        modifier = Modifier.size(16.dp),
                                    )
                                }
                            }
                        }
                    }

                    // Mushaf Arabic Block (Indo-Pak Hafezi default or Uthmani, RTL)
                    val ayahArabicText = if (scriptStyle == QuranScriptStyle.INDOPAK && ayah.arabicIndopak.isNotBlank()) {
                        ayah.arabicIndopak
                    } else {
                        ayah.arabic
                    }

                    AnimatedContent(
                        targetState = hideArabic,
                        transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(120)) },
                        label = "arabicVeil",
                    ) { veiled ->
                        if (veiled) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(palette.surfaceRecessed)
                                    .border(BorderStroke(1.dp, palette.hairline), RoundedCornerShape(14.dp))
                                    .padding(horizontal = 14.dp, vertical = 18.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Visibility,
                                    contentDescription = null,
                                    tint = palette.secondaryText,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(Modifier.size(8.dp))
                                Text(
                                    text = if (isBn) "আরবি আয়াত দেখতে ট্যাপ করুন" else "Tap to reveal Arabic verse",
                                    color = palette.onSurface,
                                    fontSize = theme.sp(14f),
                                    fontWeight = FontWeight.SemiBold,
                                )
                            }
                        } else {
                            val ayahEndMark = if (scriptStyle == QuranScriptStyle.INDOPAK) {
                                " \u06DD${toArabicIndicDigits(ayah.number)}"
                            } else {
                                " \uFD3F${toArabicIndicDigits(ayah.number)}\uFD3E"
                            }
                            val activeWordIdx = if (isThisAyahActive) audioState.activeWordIndex else null
                            val activeWordRange = remember(ayahArabicText, activeWordIdx) {
                                activeWordIdx?.let { findQuranWordRange(ayahArabicText, it) }
                            }
                            val activeWordInk = if (theme.isDark) Color(0xFFA8EA3B) else Color(0xFF0A6838)
                            val activeWordBg = if (theme.isDark) Color(0x2EA8EA3B) else Color(0x42A8EA3B)
                            val inactiveInk = if (activeWordRange != null) {
                                palette.onSurface.copy(alpha = 0.78f)
                            } else {
                                palette.onSurface
                            }
                            val endMarkInk = if (theme.isDark) Color(0xFF8CD99F) else palette.brandPine
                            val annotatedAyah = remember(
                                ayahArabicText,
                                ayahEndMark,
                                activeWordRange,
                                activeWordInk,
                                activeWordBg,
                                inactiveInk,
                                endMarkInk,
                            ) {
                                buildAnnotatedString {
                                    if (activeWordRange != null) {
                                        val start = activeWordRange.first
                                        val endExcl = (activeWordRange.last + 1).coerceAtMost(ayahArabicText.length)
                                        if (start > 0) {
                                            withStyle(SpanStyle(color = inactiveInk)) {
                                                append(ayahArabicText.substring(0, start))
                                            }
                                        }
                                        withStyle(
                                            SpanStyle(
                                                color = activeWordInk,
                                                background = activeWordBg,
                                            ),
                                        ) {
                                            append(ayahArabicText.substring(start, endExcl))
                                        }
                                        if (endExcl < ayahArabicText.length) {
                                            withStyle(SpanStyle(color = inactiveInk)) {
                                                append(ayahArabicText.substring(endExcl))
                                            }
                                        }
                                    } else {
                                        withStyle(SpanStyle(color = inactiveInk)) {
                                            append(ayahArabicText)
                                        }
                                    }
                                    withStyle(SpanStyle(color = endMarkInk)) {
                                        append(ayahEndMark)
                                    }
                                }
                            }
                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                Text(
                                    text = annotatedAyah,
                                    style = TextStyle(
                                        fontFamily = activeQuranFont,
                                        fontSize = arabicSizeSp.sp,
                                        lineHeight = (arabicSizeSp * 2.25f).sp,
                                        textAlign = TextAlign.Start,
                                        platformStyle = PlatformTextStyle(includeFontPadding = true),
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp),
                                )
                            }
                        }
                    }

                    // Pronunciation Line:
                    // - Pure Bangla ONLY in Bangla mode (never leaks English Latin text into Bangla UI!)
                    // - Verified English transliteration in English mode
                    // - Hidden when Arabic is veiled in Memorize mode so recall isn't spoiled
                    if (showPronunciation && !hideArabic) {
                        val bnPron = ayah.transliterationBn
                        val enPron = ayah.transliterationEn
                        val hasVerifiedBnPron = !bnPron.isNullOrBlank() && !bnPron.trimStart().startsWith("[PLACEHOLDER")

                        if (isBn && hasVerifiedBnPron) {
                            Text(
                                text = "উচ্চারণ: $bnPron",
                                style = banglaStyle(
                                    TextStyle(
                                        color = palette.secondaryText,
                                        fontSize = theme.sp(14f),
                                        lineHeight = theme.sp(22f),
                                        fontWeight = FontWeight.Normal,
                                    ),
                                ),
                            )
                        } else if (!isBn && !enPron.isNullOrBlank()) {
                            Text(
                                text = enPron,
                                color = palette.secondaryText,
                                fontSize = theme.sp(14f),
                                lineHeight = theme.sp(22f),
                                fontWeight = FontWeight.Normal,
                            )
                        }
                    }

                    // Paired Bangla / English Meaning directly below its exact Ayah (crisp primary readable copy)
                    AnimatedContent(
                        targetState = hideMeaning,
                        transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(120)) },
                        label = "meaningVeil",
                    ) { veiled ->
                        if (veiled) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(palette.surfaceRecessed)
                                    .padding(horizontal = 12.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.VisibilityOff,
                                    contentDescription = null,
                                    tint = palette.mutedText,
                                    modifier = Modifier.size(16.dp),
                                )
                                Spacer(Modifier.size(8.dp))
                                Text(
                                    text = if (isBn) "বাংলা অর্থ দেখতে ট্যাপ করুন" else "Tap to reveal meaning",
                                    color = palette.mutedText,
                                    fontSize = theme.sp(14f),
                                    fontWeight = FontWeight.Medium,
                                )
                            }
                        } else {
                            Text(
                                text = if (isBn) ayah.bn else ayah.en,
                                style = banglaStyle(
                                    TextStyle(
                                        color = palette.onSurface.copy(alpha = 0.92f),
                                        fontSize = theme.sp(15.5f),
                                        lineHeight = theme.sp(26f),
                                        fontWeight = FontWeight.Normal,
                                    ),
                                ),
                            )
                        }
                    }
                }
            }
        }

        // Seamless Open-Canvas Tafsir, Shaan-e-Nuzul & Virtues Section at bottom of every Surah
        step.surahTafsir?.let { tafsir ->
            item(key = "surah_tafsir_${step.id}", contentType = "surah_tafsir") {
                SurahTafsirCanvasSection(
                    tafsir = tafsir,
                    isBn = isBn,
                )
            }
        }

        // Clean Source & Audio Attribution Footer
        val src = step.sourceEdition
        if (!src.isNullOrBlank()) {
            item(key = "surah_source_${step.id}", contentType = "surah_source") {
            Text(
                text = if (isBn) {
                    "সূত্র: পবিত্র কুরআন (ডিজিটাল খাত্ত ও তানযিল) · ক্বারী আল-হুসারী"
                } else {
                    "Source: Holy Quran (DigitalKhatt & Tanzil) · Sheikh Al-Husary"
                },
                style = banglaStyle(
                    TextStyle(
                        color = palette.mutedText,
                        fontSize = theme.sp(14f),
                        textAlign = TextAlign.Center,
                    ),
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 2.dp),
            )
            }
        }

        if (footerContent != null) {
            item(key = "surah_footer_${step.id}") {
                footerContent()
            }
        }
        }

        // Sticky Bottom-Revealing Audio Player Dock (keeps active Ayah + controls continuously visible!)
        AnimatedVisibility(
            visible = showAudioDock,
            enter = slideInVertically(MuqimeMotion.decelTween(220, motionEnabled)) { it } +
                fadeIn(MuqimeMotion.decelTween(180, motionEnabled)),
            exit = slideOutVertically(MuqimeMotion.accelTween(180, motionEnabled)) { it } +
                fadeOut(MuqimeMotion.accelTween(140, motionEnabled)),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 8.dp),
        ) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = if (theme.isDark) Color(0xFF1A221D) else palette.surfaceCard,
                border = BorderStroke(1.dp, palette.brandPine.copy(alpha = 0.24f)),
                shadowElevation = 0.dp,
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(palette.brandPine)
                                .clickable(role = Role.Button) {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    audioController.toggleFullSurah()
                                },
                            contentAlignment = Alignment.Center,
                        ) {
                            if (audioState.isLoading) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    strokeWidth = 2.dp,
                                    color = palette.onBrandPine,
                                )
                            } else {
                                Icon(
                                    imageVector = if (audioState.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                    contentDescription = if (isBn) "চালান বা বিরতি দিন" else "Play or pause",
                                    tint = palette.onBrandPine,
                                    modifier = Modifier.size(22.dp),
                                )
                            }
                        }

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(1.dp),
                        ) {
                            Text(
                                text = (if (isBn) step.headingBn else step.headingEn).substringBefore(" ("),
                                style = banglaStyle(
                                    TextStyle(
                                        color = palette.onSurface,
                                        fontSize = theme.sp(14.5f),
                                        fontWeight = FontWeight.Bold,
                                    ),
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            val activeLabel = when {
                                audioState.downloadingProgress != null -> {
                                    val (d, t) = audioState.downloadingProgress
                                    if (isBn) "সেভ হচ্ছে (${toBnDigitsSurah(d)}/${toBnDigitsSurah(t)})" else "Saving ($d/$t)"
                                }
                                audioState.activeAyahNumber != null -> {
                                    val n = audioState.activeAyahNumber
                                    val activeAyahObj = step.ayahs.firstOrNull { it.number == n }
                                    val totalWords = activeAyahObj?.wordTimings?.maxOfOrNull { it.firstOrNull() ?: 0 } ?: 0
                                    val curWord = audioState.activeWordIndex
                                    if (audioState.isPlaying) {
                                        if (curWord != null && totalWords > 0) {
                                            if (isBn) {
                                                "আয়াত ${toBnDigitsSurah(n)}/${toBnDigitsSurah(totalAyahs)} · শব্দ ${toBnDigitsSurah(curWord)}/${toBnDigitsSurah(totalWords)}"
                                            } else {
                                                "Ayah $n/$totalAyahs · Word $curWord/$totalWords"
                                            }
                                        } else {
                                            if (isBn) "আয়াত ${toBnDigitsSurah(n)}/${toBnDigitsSurah(totalAyahs)} চলছে" else "Playing Ayah $n/$totalAyahs"
                                        }
                                    } else if (audioState.isLoading) {
                                        if (isBn) "আয়াত ${toBnDigitsSurah(n)} লোড হচ্ছে..." else "Loading Ayah $n..."
                                    } else {
                                        if (isBn) "বিরতি · আয়াত ${toBnDigitsSurah(n)}" else "Paused · Ayah $n"
                                    }
                                }
                                else -> if (isBn) "অডিও প্রস্তুত" else "Audio ready"
                            }
                            Text(
                                text = activeLabel,
                                style = banglaTabularStyle(
                                    TextStyle(
                                        color = palette.brandPine,
                                        fontSize = theme.sp(14f),
                                        fontWeight = FontWeight.SemiBold,
                                    ),
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }

                        // Speed Chip (0.75x / 1x, 40dp height)
                        Box(
                            modifier = Modifier
                                .heightIn(min = 40.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (audioState.speed < 0.95f) palette.badgeSage else palette.surfaceRecessed)
                                .clickable(role = Role.Button) {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    audioController.toggleSpeed()
                                }
                                .padding(horizontal = 7.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = if (audioState.speed < 0.95f) {
                                    if (isBn) "০.৭৫×" else "0.75x"
                                } else {
                                    if (isBn) "১×" else "1x"
                                },
                                maxLines = 1,
                                softWrap = false,
                                style = banglaTabularStyle(
                                    TextStyle(
                                        color = if (audioState.speed < 0.95f) palette.onBadgeSage else palette.onSurface,
                                        fontSize = theme.chromeSp(14f),
                                        fontWeight = FontWeight.Bold,
                                    ),
                                ),
                            )
                        }

                        // Repeat Chip (1x / 3x / ∞, 40dp height)
                        Box(
                            modifier = Modifier
                                .heightIn(min = 40.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (audioState.repeatMode != AudioRepeatMode.ONCE) palette.badgeSage else palette.surfaceRecessed)
                                .clickable(role = Role.Button) {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    audioController.cycleRepeatMode()
                                }
                                .padding(horizontal = 7.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            val repText = when (audioState.repeatMode) {
                                AudioRepeatMode.ONCE -> if (isBn) "১×" else "1x"
                                AudioRepeatMode.THREE_TIMES -> if (isBn) "৩×" else "3x"
                                AudioRepeatMode.LOOP_AYAH -> "∞"
                            }
                            Text(
                                text = repText,
                                maxLines = 1,
                                softWrap = false,
                                style = banglaTabularStyle(
                                    TextStyle(
                                        color = if (audioState.repeatMode != AudioRepeatMode.ONCE) palette.onBadgeSage else palette.onSurface,
                                        fontSize = theme.chromeSp(14f),
                                        fontWeight = FontWeight.Bold,
                                    ),
                                ),
                            )
                        }

                        IconButton(
                            onClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                audioController.stop()
                            },
                            modifier = Modifier.size(40.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = if (isBn) "অডিও বন্ধ করুন" else "Stop audio",
                                tint = palette.mutedText,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }

                    val dockErr = if (isBn) audioState.errorBn else audioState.errorEn
                    if (!dockErr.isNullOrBlank()) {
                        OfflineAudioErrorNotice(
                            message = dockErr,
                            showSettingsJump = audioState.isOfflineMissingError && onOpenOfflineAudioSettings != null,
                            isBn = isBn,
                            onOpenSettings = { onOpenOfflineAudioSettings?.invoke() },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun OfflineAudioErrorNotice(
    message: String,
    showSettingsJump: Boolean,
    isBn: Boolean,
    onOpenSettings: () -> Unit,
) {
    val theme = LocalMuqimeTheme.current
    val palette = theme.palette
    val haptics = LocalHapticFeedback.current
    val motionEnabled = MuqimeMotion.rememberEnabled()
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(palette.destructiveBg)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = message,
            style = banglaStyle(
                TextStyle(
                    color = palette.destructiveInk,
                    fontSize = theme.sp(14f),
                    lineHeight = theme.sp(21f),
                ),
            ),
        )
        if (showSettingsJump) {
            Box(
                modifier = Modifier
                    .heightIn(min = 44.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(palette.surfaceCard)
                    .border(BorderStroke(1.dp, palette.hairline), RoundedCornerShape(10.dp))
                    .clickable(role = Role.Button) {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onOpenOfflineAudioSettingsJump(onOpenSettings)
                    }
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = if (isBn) "সেটিংস → অফলাইন অডিও" else "Settings → Offline Audio",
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
}

private fun onOpenOfflineAudioSettingsJump(action: () -> Unit) = action()

@Composable
private fun SurahTafsirCanvasSection(
    tafsir: SurahTafsir,
    isBn: Boolean,
) {
    val theme = LocalMuqimeTheme.current
    val palette = theme.palette
    val haptics = LocalHapticFeedback.current
    val motionEnabled = MuqimeMotion.rememberEnabled()

    var expandedSections by remember {
        mutableStateOf(setOf("intro", "shaan", "summary", "virtues"))
    }

    val blocks = listOf(
        Triple(
            "intro",
            if (isBn) "সূরার পরিচিতি ও অবতীর্ণের সময়" else "Overview & Period of Revelation",
            if (isBn) tafsir.introBn else tafsir.introEn,
        ),
        Triple(
            "shaan",
            if (isBn) "শানে নুযূল ও প্রেক্ষাপট" else "Shaan-e-Nuzul & Historical Context",
            if (isBn) tafsir.shaanENuzulBn else tafsir.shaanENuzulEn,
        ),
        Triple(
            "summary",
            if (isBn) "মূল বিষয়বস্তু ও সহজ তাফসীর" else "Core Message & Tafsir Summary",
            if (isBn) tafsir.summaryBn else tafsir.summaryEn,
        ),
        Triple(
            "virtues",
            if (isBn) "ফজিলত ও কখন পড়া উত্তম" else "Authentic Virtues & Recommended Times",
            if (isBn) tafsir.virtuesBn else tafsir.virtuesEn,
        ),
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 18.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        HorizontalDivider(thickness = 1.dp, color = palette.hairline)
        Spacer(Modifier.height(6.dp))

        Text(
            text = if (isBn) "তাফসীর, প্রেক্ষাপট ও ফজিলত" else "Tafsir, Context & Virtues",
            style = banglaStyle(
                TextStyle(
                    color = palette.onSurface,
                    fontSize = theme.sp(18f),
                    fontWeight = FontWeight.Bold,
                ),
            ),
        )
        Text(
            text = if (isBn) tafsir.classificationBn else tafsir.classificationEn,
            style = banglaStyle(
                TextStyle(
                    color = palette.brandPine,
                    fontSize = theme.sp(14f),
                    fontWeight = FontWeight.SemiBold,
                ),
            ),
        )

        Spacer(Modifier.height(4.dp))

        blocks.forEachIndexed { idx, (key, title, body) ->
            val isOpen = key in expandedSections
            if (idx > 0) {
                HorizontalDivider(thickness = 1.dp, color = palette.hairline)
            }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .animateContentSize(
                        animationSpec = tween(
                            durationMillis = MuqimeMotion.duration(220, motionEnabled),
                            easing = MuqimeMotion.EmphasizedDecelerate,
                        ),
                    ),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .clickable(role = Role.Button) {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            expandedSections = if (isOpen) expandedSections - key else expandedSections + key
                        }
                        .padding(vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = title,
                        style = banglaStyle(
                            TextStyle(
                                color = palette.onSurface,
                                fontSize = theme.sp(15.5f),
                                fontWeight = FontWeight.SemiBold,
                            ),
                        ),
                        modifier = Modifier.weight(1f),
                    )
                    Spacer(Modifier.size(8.dp))
                    Icon(
                        imageVector = if (isOpen) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                        contentDescription = null,
                        tint = palette.mutedText,
                    )
                }

                AnimatedVisibility(
                    visible = isOpen,
                    enter = expandVertically(
                        animationSpec = tween(
                            durationMillis = MuqimeMotion.duration(220, motionEnabled),
                            easing = MuqimeMotion.EmphasizedDecelerate,
                        ),
                    ) + fadeIn(tween(MuqimeMotion.duration(180, motionEnabled))),
                    exit = shrinkVertically(
                        animationSpec = tween(
                            durationMillis = MuqimeMotion.duration(180, motionEnabled),
                            easing = MuqimeMotion.EmphasizedAccelerate,
                        ),
                    ) + fadeOut(tween(MuqimeMotion.duration(140, motionEnabled))),
                ) {
                    Text(
                        text = body,
                        style = banglaStyle(
                            TextStyle(
                                color = palette.onSurface.copy(alpha = 0.88f),
                                fontSize = theme.sp(15f),
                                lineHeight = theme.sp(25f),
                            ),
                        ),
                        modifier = Modifier.padding(bottom = 14.dp),
                    )
                }
            }
        }

        HorizontalDivider(thickness = 1.dp, color = palette.hairline)
        Text(
            text = if (isBn) {
                "প্রামাণ্য সূত্র: ${tafsir.sourcesBn}"
            } else {
                "Sources: ${tafsir.sourcesEn}"
            },
            style = banglaStyle(
                TextStyle(
                    color = palette.secondaryText,
                    fontSize = theme.sp(14f),
                    lineHeight = theme.sp(21f),
                ),
            ),
            modifier = Modifier.padding(top = 6.dp, bottom = 4.dp),
        )
    }
}

private val bnSurahDigits = charArrayOf('০', '১', '২', '৩', '৪', '৫', '৬', '৭', '৮', '৯')
private val arIndicDigits = charArrayOf('٠', '١', '٢', '٣', '٤', '٥', '٦', '٧', '٨', '٩')

private fun toBnDigitsSurah(value: Int): String = value.toString().map { ch ->
    if (ch in '0'..'9') bnSurahDigits[ch - '0'] else ch
}.joinToString("")

private fun toArabicIndicDigits(value: Int): String = value.toString().map { ch ->
    if (ch in '0'..'9') arIndicDigits[ch - '0'] else ch
}.joinToString("")
