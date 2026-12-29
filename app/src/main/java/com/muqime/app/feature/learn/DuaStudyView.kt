package com.muqime.app.feature.learn

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.RepeatOne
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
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
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.muqime.app.R
import com.muqime.app.core.designsystem.BanglaPlatformStyle
import com.muqime.app.core.designsystem.LocalMuqimeTheme
import com.muqime.app.core.designsystem.MuqimeMotion
import com.muqime.app.core.designsystem.banglaStyle
import com.muqime.app.core.designsystem.banglaTabularStyle
import com.muqime.app.core.designsystem.tactileClickable

@Composable
fun DuaStudyView(
    step: SalahStep,
    isBn: Boolean,
    isActivePage: Boolean,
    scriptStyle: QuranScriptStyle,
    onChangeScript: (QuranScriptStyle) -> Unit,
    showPronunciation: Boolean,
    onTogglePronunciation: () -> Unit,
    memorizedKeys: Set<String>,
    onToggleMemorized: (String) -> Unit,
    showStepHeading: Boolean = true,
    footerContent: (@Composable () -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val theme = LocalMuqimeTheme.current
    val palette = theme.palette
    val haptics = LocalHapticFeedback.current
    val motionEnabled = MuqimeMotion.rememberEnabled()
    val listState = rememberLazyListState()

    val indoPakFont = remember { FontFamily(Font(R.font.indopak_quran)) }
    val uthmaniFont = remember { FontFamily(Font(R.font.amiri_quran)) }
    val activeFont = if (scriptStyle == QuranScriptStyle.INDOPAK) indoPakFont else uthmaniFont

    val tracks = remember(step.duas) {
        step.duas.mapNotNull { dua ->
            dua.audioAsset?.takeIf { it.isNotBlank() }?.let { asset ->
                AssetAudioTrack(
                    id = dua.id,
                    assetKey = asset,
                    labelBn = dua.labelBn,
                    labelEn = dua.labelEn,
                )
            }
        }
    }
    val audioController = remember(step.id, tracks) {
        DuaAudioController(context = context, tracks = tracks)
    }
    DisposableEffect(step.id) {
        onDispose { audioController.release() }
    }
    LaunchedEffect(isActivePage) {
        if (!isActivePage) audioController.stop()
    }
    val audioState = audioController.state

    var mode by remember(step.id) { mutableStateOf(SurahStudyMode.READ) }
    var arabicSizeSp by remember { mutableFloatStateOf(28f) }
    val revealedMap = remember(step.id, mode) { mutableStateMapOf<String, Boolean>() }
    val repeatCounts = remember(step.id) { mutableStateMapOf<String, Int>() }

    val totalDuas = step.duas.size
    val memorizedInStep = step.duas.count { "${step.id}:${it.id}" in memorizedKeys }
    val showAudioDock = audioState.activeTrackId != null ||
        audioState.isPlaying ||
        !audioState.errorBn.isNullOrBlank() ||
        !audioState.errorEn.isNullOrBlank()

    LaunchedEffect(audioState.activeTrackId, audioState.isPlaying, mode) {
        val activeId = audioState.activeTrackId ?: return@LaunchedEffect
        if (!audioState.isPlaying) return@LaunchedEffect
        val duaIdx = step.duas.indexOfFirst { it.id == activeId }
        if (duaIdx < 0) return@LaunchedEffect
        val prefixCount = 1 + (if (mode != SurahStudyMode.READ) 1 else 0)
        val targetIndex = prefixCount + duaIdx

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
            item(key = "dua_controls_${step.id}") {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
        // 1. Heading + Memorized Count + Live Arabic Size Stepper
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
                        "মুখস্থ: ${toBnDigitsDua(memorizedInStep)} / ${toBnDigitsDua(totalDuas)} দোয়া"
                    } else {
                        "Memorized: $memorizedInStep / $totalDuas"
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
                            if (arabicSizeSp > 22f) {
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
                                color = if (arabicSizeSp > 22f) palette.onSurface else palette.disabledText,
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
                            if (arabicSizeSp < 40f) {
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
                                color = if (arabicSizeSp < 40f) palette.onSurface else palette.disabledText,
                                fontSize = theme.sp(14f),
                                fontWeight = FontWeight.Bold,
                            ),
                        ),
                    )
                }
            }
        }

        // 2. Script Switcher (Hafezi / Uthmani) + Pronunciation Toggle (FlowRow prevents compact crush)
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
                        label = "duaScriptBg_${style.name}",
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
                        if (showPronunciation) "উচ্চারণ: চালু" else "উচ্চারণ: বন্ধ"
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
                    label = "duaModeBg",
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

        // 3b. Clean 2-Row Offline Dua Audio Deck (zero internet needed, full title clarity)
        if (tracks.isNotEmpty()) {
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
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(palette.brandPine)
                            .clickable(role = Role.Button) {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                audioController.togglePlayAll()
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = if (audioState.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            contentDescription = if (isBn) "সব দোয়া শুনুন" else "Listen to duas",
                            tint = palette.onBrandPine,
                            modifier = Modifier.size(24.dp),
                        )
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        Text(
                            text = if (isBn) "দোয়া অডিও তিলাওয়াত" else "Offline Dua Audio",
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
                        val activeTrack = tracks.firstOrNull { it.id == audioState.activeTrackId }
                        val statusLine = when {
                            audioState.isPlaying && activeTrack != null -> {
                                if (isBn) "${activeTrack.labelBn} চলছে" else "Playing: ${activeTrack.labelEn}"
                            }
                            activeTrack != null -> {
                                if (isBn) "বিরতি · ${activeTrack.labelBn}" else "Paused · ${activeTrack.labelEn}"
                            }
                            else -> if (isBn) "অফলাইনে প্রস্তুত · যেকোনো সময় শুনুন" else "Ready offline anytime"
                        }
                        Text(
                            text = statusLine,
                            style = banglaStyle(
                                TextStyle(
                                    color = if (audioState.isPlaying) palette.brandPine else palette.mutedText,
                                    fontSize = theme.sp(14f),
                                ),
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }

                @OptIn(ExperimentalLayoutApi::class)
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    itemVerticalAlignment = Alignment.CenterVertically,
                ) {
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
                        Text(
                            text = if (audioState.speed < 0.95f) {
                                if (isBn) "গতি ০.৭৫×" else "Speed 0.75x"
                            } else {
                                if (isBn) "গতি ১×" else "Speed 1x"
                            },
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
                }
            }
        }
            }
        }

        if (mode != SurahStudyMode.READ) {
            item(key = "dua_recall_${step.id}") {
            val allRevealed = step.duas.all { revealedMap[it.id] == true }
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
                            step.duas.forEach { revealedMap[it.id] = target }
                        }
                        .padding(horizontal = 8.dp, vertical = 8.dp),
                )
            }
            }
        }

        // 4. Seamless Open-Canvas Dua Entries (zero stacked boxed cards)
        itemsIndexed(step.duas, key = { _, dua -> "dua_${step.id}_${dua.id}" }) { idx, dua ->
            val memKey = "${step.id}:${dua.id}"
            val isMemorized = memKey in memorizedKeys
            val isRevealed = revealedMap[dua.id] == true
            val reps = repeatCounts[dua.id] ?: 0
            val hideArabic = mode == SurahStudyMode.MEMORIZE && !isRevealed
            val hideMeaning = mode == SurahStudyMode.MEANING && !isRevealed
            val isThisActive = audioState.activeTrackId == dua.id
            val isThisPlaying = isThisActive && audioState.isPlaying
            val duaTrack = dua.audioAsset?.takeIf { it.isNotBlank() }?.let { asset ->
                AssetAudioTrack(dua.id, asset, dua.labelBn, dua.labelEn)
            }
            val rowBg by animateColorAsState(
                targetValue = if (isThisActive) palette.surfaceRecessed.copy(alpha = 0.72f) else Color.Transparent,
                label = "duaActiveBg",
            )

            Column(modifier = Modifier.fillMaxWidth()) {
                if (idx > 0 && !isThisActive) {
                    HorizontalDivider(thickness = 1.dp, color = palette.hairline)
                }
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(rowBg)
                        .then(
                            if (mode != SurahStudyMode.READ) {
                                Modifier.tactileClickable(pressedScale = 0.99f) {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    revealedMap[dua.id] = !isRevealed
                                }
                            } else {
                                Modifier
                            },
                        )
                        .padding(
                            horizontal = if (isThisActive) 12.dp else 2.dp,
                            vertical = 14.dp,
                        ),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    // Entry Header Row (FlowRow prevents label/hint crushing on 360dp phones)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        @OptIn(ExperimentalLayoutApi::class)
                        FlowRow(
                            modifier = Modifier.weight(1f),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                            itemVerticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (isMemorized) palette.badgeSage else palette.surfaceRecessed)
                                    .padding(horizontal = 10.dp, vertical = 5.dp),
                            ) {
                                Text(
                                    text = if (isBn) dua.labelBn else dua.labelEn,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                    style = banglaStyle(
                                        TextStyle(
                                            color = if (isMemorized) palette.onBadgeSage else palette.secondaryText,
                                            fontSize = theme.chromeSp(14f),
                                            fontWeight = FontWeight.Bold,
                                        ),
                                    ),
                                )
                            }

                            val repHint = if (isBn) dua.repeatHintBn else dua.repeatHintEn
                            if (!repHint.isNullOrBlank()) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(palette.badgeWajib)
                                        .padding(horizontal = 8.dp, vertical = 4.dp),
                                ) {
                                    Text(
                                        text = repHint,
                                        maxLines = 1,
                                        softWrap = false,
                                        style = banglaStyle(
                                            TextStyle(
                                                color = palette.onBadgeWajib,
                                                fontSize = theme.chromeSp(14f),
                                                fontWeight = FontWeight.SemiBold,
                                            ),
                                        ),
                                    )
                                }
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            if (duaTrack != null) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(CircleShape)
                                        .clickable(role = Role.Button) {
                                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            audioController.toggleTrack(duaTrack)
                                        },
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(36.dp)
                                            .clip(CircleShape)
                                            .background(if (isThisPlaying) palette.brandPine else palette.surfaceRecessed),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Icon(
                                            imageVector = if (isThisPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                            contentDescription = if (isBn) "${dua.labelBn} শুনুন" else "Play ${dua.labelEn}",
                                            tint = if (isThisPlaying) palette.onBrandPine else palette.onSurface,
                                            modifier = Modifier.size(19.dp),
                                        )
                                    }
                                }
                            }

                            if (mode == SurahStudyMode.MEMORIZE) {
                                Box(
                                    modifier = Modifier
                                        .heightIn(min = 38.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(if (reps >= 3) palette.badgeSage else palette.surfaceRecessed)
                                        .clickable(role = Role.Button) {
                                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            val next = if (reps >= 3) 0 else reps + 1
                                            repeatCounts[dua.id] = next
                                            if (next == 3 && !isMemorized) {
                                                onToggleMemorized(memKey)
                                            }
                                        }
                                        .padding(horizontal = 8.dp, vertical = 6.dp),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text = if (isBn) {
                                            "${toBnDigitsDua(reps)}/৩"
                                        } else {
                                            "$reps/3"
                                        },
                                        maxLines = 1,
                                        softWrap = false,
                                        style = banglaTabularStyle(
                                            TextStyle(
                                                color = if (reps >= 3) palette.onBadgeSage else palette.onSurface,
                                                fontSize = theme.chromeSp(14f),
                                                fontWeight = FontWeight.SemiBold,
                                            ),
                                        ),
                                    )
                                }
                            }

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

                    // Arabic Dua Block (RTL, generous 2.25x lineHeight)
                    val arabicText = if (scriptStyle == QuranScriptStyle.INDOPAK && dua.arabicIndopak.isNotBlank()) {
                        dua.arabicIndopak
                    } else {
                        dua.arabic
                    }

                    AnimatedContent(
                        targetState = hideArabic,
                        transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(120)) },
                        label = "duaArabicVeil",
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
                                    text = if (isBn) "আরবি দোয়া দেখতে ট্যাপ করুন" else "Tap to reveal Arabic dua",
                                    color = palette.onSurface,
                                    fontSize = theme.sp(14f),
                                    fontWeight = FontWeight.SemiBold,
                                )
                            }
                        } else {
                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                Text(
                                    text = arabicText,
                                    color = palette.onSurface,
                                    style = TextStyle(
                                        fontFamily = activeFont,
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

                    // Pure Bangla Pronunciation from Hisnul Muslim (hidden when Arabic is veiled in Memorize mode)
                    if (showPronunciation && !hideArabic) {
                        val pron = if (isBn) dua.transliterationBn else dua.transliterationEn
                        if (pron.isNotBlank()) {
                            Text(
                                text = if (isBn) "উচ্চারণ: $pron" else pron,
                                style = banglaStyle(
                                    TextStyle(
                                        color = palette.secondaryText,
                                        fontSize = theme.sp(14f),
                                        lineHeight = theme.sp(22f),
                                        fontWeight = FontWeight.Normal,
                                    ),
                                ),
                            )
                        }
                    }

                    // Paired Bangla / English Meaning
                    AnimatedContent(
                        targetState = hideMeaning,
                        transitionSpec = {
                            fadeIn(MuqimeMotion.decelTween(180, motionEnabled)) togetherWith
                                fadeOut(MuqimeMotion.accelTween(120, motionEnabled))
                        },
                        label = "duaMeaningVeil",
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
                                    style = banglaStyle(
                                        TextStyle(
                                            color = palette.mutedText,
                                            fontSize = theme.sp(14f),
                                            fontWeight = FontWeight.Medium,
                                        ),
                                    ),
                                )
                            }
                        } else {
                            Text(
                                text = if (isBn) dua.bn else dua.en,
                                style = banglaStyle(
                                    TextStyle(
                                        color = palette.onSurface.copy(alpha = 0.92f),
                                        fontSize = theme.sp(15.5f),
                                        lineHeight = theme.sp(26f),
                                    ),
                                ),
                            )
                        }
                    }

                    // Reference / Hadith Virtue Note
                    val ref = if (isBn) dua.referenceBn else dua.referenceEn
                    if (!ref.isNullOrBlank()) {
                        Text(
                            text = ref,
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
        }

        // Clean Source Footer
        val src = step.sourceEdition
        if (!src.isNullOrBlank()) {
            item(key = "dua_source_${step.id}") {
            Text(
                text = if (isBn) {
                    "সূত্র: হিসনুল মুসলিম (সহীহ বুখারী ও মুসলিম)"
                } else {
                    "Source: Hisnul Muslim (Sahih al-Bukhari & Muslim)"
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
            item(key = "dua_footer_${step.id}") {
                footerContent()
            }
        }
        }

        // Sticky Bottom-Revealing Audio Dock for Dua Library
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
            val activeTrack = tracks.firstOrNull { it.id == audioState.activeTrackId }
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = if (theme.isDark) Color(0xFF1A221D) else palette.surfaceCard,
                border = BorderStroke(1.dp, palette.brandPine.copy(alpha = 0.24f)),
                shadowElevation = 0.dp,
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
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
                                audioController.togglePlayAll()
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = if (audioState.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            contentDescription = if (isBn) "চালান বা বিরতি দিন" else "Play or pause",
                            tint = palette.onBrandPine,
                            modifier = Modifier.size(22.dp),
                        )
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(1.dp),
                    ) {
                        Text(
                            text = if (activeTrack != null) {
                                if (isBn) activeTrack.labelBn else activeTrack.labelEn
                            } else {
                                if (isBn) step.headingBn else step.headingEn
                            },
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
                        val stateTxt = when {
                            !audioState.errorBn.isNullOrBlank() && isBn -> audioState.errorBn
                            !audioState.errorEn.isNullOrBlank() && !isBn -> audioState.errorEn
                            audioState.isPlaying -> if (isBn) "অফলাইন অডিও চলছে" else "Playing offline audio"
                            else -> if (isBn) "বিরতি" else "Paused"
                        }
                        Text(
                            text = stateTxt,
                            style = banglaStyle(
                                TextStyle(
                                    color = if (!audioState.errorBn.isNullOrBlank()) palette.destructiveInk else palette.brandPine,
                                    fontSize = theme.sp(14f),
                                    fontWeight = FontWeight.SemiBold,
                                ),
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }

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
            }
        }
    }
}

private val bnDuaDigits = charArrayOf('০', '১', '২', '৩', '৪', '৫', '৬', '৭', '৮', '৯')

private fun toBnDigitsDua(value: Int): String = value.toString().map { ch ->
    if (ch in '0'..'9') bnDuaDigits[ch - '0'] else ch
}.joinToString("")
