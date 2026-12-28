package com.muqime.app.feature.learn

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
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
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.muqime.app.R
import com.muqime.app.core.designsystem.BanglaPlatformStyle
import com.muqime.app.core.designsystem.LocalMuqimeTheme
import com.muqime.app.core.designsystem.tactileClickable

@Composable
fun DuaStudyView(
    step: SalahStep,
    isBn: Boolean,
    scriptStyle: QuranScriptStyle,
    onChangeScript: (QuranScriptStyle) -> Unit,
    showPronunciation: Boolean,
    onTogglePronunciation: () -> Unit,
    memorizedKeys: Set<String>,
    onToggleMemorized: (String) -> Unit,
    footerContent: (@Composable () -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val theme = LocalMuqimeTheme.current
    val palette = theme.palette
    val haptics = LocalHapticFeedback.current
    val listState = rememberLazyListState()

    val indoPakFont = remember { FontFamily(Font(R.font.indopak_quran)) }
    val uthmaniFont = remember { FontFamily(Font(R.font.amiri_quran)) }
    val activeFont = if (scriptStyle == QuranScriptStyle.INDOPAK) indoPakFont else uthmaniFont

    var mode by remember(step.id) { mutableStateOf(SurahStudyMode.READ) }
    var arabicSizeSp by remember { mutableFloatStateOf(28f) }
    val revealedMap = remember(step.id, mode) { mutableStateMapOf<String, Boolean>() }
    val repeatCounts = remember(step.id) { mutableStateMapOf<String, Int>() }

    val totalDuas = step.duas.size
    val memorizedInStep = step.duas.count { "${step.id}:${it.id}" in memorizedKeys }

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(top = 2.dp, bottom = 12.dp),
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
                Text(
                    text = if (isBn) step.headingBn else step.headingEn,
                    color = palette.onSurface,
                    fontSize = theme.sp(18f),
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = if (isBn) {
                        "মুখস্থ: ${toBnDigitsDua(memorizedInStep)} / ${toBnDigitsDua(totalDuas)} দোয়া"
                    } else {
                        "Memorized: $memorizedInStep / $totalDuas"
                    },
                    color = if (memorizedInStep > 0) palette.brandPine else palette.mutedText,
                    fontSize = theme.sp(12.5f),
                    fontWeight = FontWeight.SemiBold,
                )
            }

            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(palette.surfaceRecessed)
                    .border(BorderStroke(1.dp, palette.hairline), RoundedCornerShape(12.dp))
                    .padding(3.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(width = 40.dp, height = 34.dp)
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
                        color = if (arabicSizeSp > 22f) palette.onSurface else palette.disabledText,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }
                Box(
                    modifier = Modifier
                        .size(width = 40.dp, height = 34.dp)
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
                        color = if (arabicSizeSp < 40f) palette.onSurface else palette.disabledText,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }

        // 2. Script Switcher (Hafezi / Uthmani) + Pronunciation Toggle
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(palette.surfaceRecessed)
                    .border(BorderStroke(1.dp, palette.hairline), RoundedCornerShape(12.dp))
                    .padding(3.dp),
                horizontalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                val scriptOptions = listOf(
                    QuranScriptStyle.INDOPAK to (if (isBn) "হাফেজী" else "Indo-Pak"),
                    QuranScriptStyle.UTHMANI to (if (isBn) "উসমানি" else "Uthmani"),
                )
                scriptOptions.forEach { (style, label) ->
                    val selected = style == scriptStyle
                    val chipBg = if (selected) {
                        if (theme.isDark) palette.onSurface.copy(alpha = 0.12f) else palette.surfaceCard
                    } else {
                        Color.Transparent
                    }
                    Box(
                        modifier = Modifier
                            .height(32.dp)
                            .clip(RoundedCornerShape(9.dp))
                            .background(chipBg)
                            .then(
                                if (selected) {
                                    Modifier.border(BorderStroke(1.dp, palette.hairline), RoundedCornerShape(9.dp))
                                } else {
                                    Modifier
                                },
                            )
                            .clickable(role = Role.RadioButton) {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onChangeScript(style)
                            }
                            .padding(horizontal = 12.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = label,
                            color = if (selected) palette.onSurface else palette.mutedText,
                            fontSize = theme.sp(12.5f),
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        )
                    }
                }
            }

            Box(
                modifier = Modifier
                    .height(38.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (showPronunciation) palette.badgeSage else palette.surfaceRecessed)
                    .border(
                        BorderStroke(
                            1.dp,
                            if (showPronunciation) palette.brandPine.copy(alpha = 0.35f) else palette.hairline,
                        ),
                        RoundedCornerShape(12.dp),
                    )
                    .clickable(role = Role.Switch) {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onTogglePronunciation()
                    }
                    .padding(horizontal = 12.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = if (isBn) {
                        if (showPronunciation) "উচ্চারণ: চালু" else "উচ্চারণ: বন্ধ"
                    } else {
                        if (showPronunciation) "Phonetic: On" else "Phonetic: Off"
                    },
                    color = if (showPronunciation) palette.onBadgeSage else palette.mutedText,
                    fontSize = theme.sp(12.5f),
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }

        // 3. 3-Mode Pill Switcher: Read / Memorize / Meaning
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(palette.surfaceRecessed)
                .border(BorderStroke(1.dp, palette.hairline), RoundedCornerShape(14.dp))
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
                val selectedSurface = if (theme.isDark) palette.onSurface.copy(alpha = 0.12f) else palette.surfaceCard
                val bg by animateColorAsState(
                    targetValue = if (selected) selectedSurface else Color.Transparent,
                    label = "duaModeBg",
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(38.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(bg)
                        .then(
                            if (selected) {
                                Modifier.border(BorderStroke(1.dp, palette.hairline), RoundedCornerShape(10.dp))
                            } else {
                                Modifier
                            },
                        )
                        .clickable(role = Role.Tab) {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            mode = m
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = label,
                        color = if (selected) palette.onSurface else palette.mutedText,
                        fontSize = theme.sp(13.5f),
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                    )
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
                    color = palette.mutedText,
                    fontSize = theme.sp(12f),
                    modifier = Modifier.weight(1f),
                )
                Spacer(Modifier.size(8.dp))
                Text(
                    text = if (allRevealed) {
                        if (isBn) "সব লুকান" else "Hide All"
                    } else {
                        if (isBn) "সব দেখান" else "Show All"
                    },
                    color = palette.brandPine,
                    fontSize = theme.sp(12.5f),
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable(role = Role.Button) {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            val target = !allRevealed
                            step.duas.forEach { revealedMap[it.id] = target }
                        }
                        .padding(horizontal = 8.dp, vertical = 4.dp),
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

            Column(modifier = Modifier.fillMaxWidth()) {
                if (idx > 0) {
                    HorizontalDivider(thickness = 1.dp, color = palette.hairline)
                }
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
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
                        .padding(horizontal = 2.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    // Card Header Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (isMemorized) palette.badgeSage else palette.surfaceRecessed)
                                    .padding(horizontal = 10.dp, vertical = 5.dp),
                            ) {
                                Text(
                                    text = if (isBn) dua.labelBn else dua.labelEn,
                                    color = if (isMemorized) palette.onBadgeSage else palette.secondaryText,
                                    fontSize = theme.sp(12.5f),
                                    fontWeight = FontWeight.Bold,
                                )
                            }

                            val repHint = if (isBn) dua.repeatHintBn else dua.repeatHintEn
                            if (!repHint.isNullOrBlank()) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(palette.badgeWajib)
                                        .padding(horizontal = 8.dp, vertical = 5.dp),
                                ) {
                                    Text(
                                        text = repHint,
                                        color = palette.onBadgeWajib,
                                        fontSize = theme.sp(11.5f),
                                        fontWeight = FontWeight.SemiBold,
                                    )
                                }
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            if (mode == SurahStudyMode.MEMORIZE) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(if (reps >= 3) palette.badgeSage else palette.surfaceRecessed)
                                        .border(
                                            BorderStroke(
                                                1.dp,
                                                if (reps >= 3) palette.brandPine.copy(alpha = 0.35f) else palette.hairline,
                                            ),
                                            RoundedCornerShape(10.dp),
                                        )
                                        .clickable(role = Role.Button) {
                                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            val next = if (reps >= 3) 0 else reps + 1
                                            repeatCounts[dua.id] = next
                                            if (next == 3 && !isMemorized) {
                                                onToggleMemorized(memKey)
                                            }
                                        }
                                        .padding(horizontal = 10.dp, vertical = 6.dp),
                                ) {
                                    Text(
                                        text = if (isBn) {
                                            "পড়া ${toBnDigitsDua(reps)}/৩"
                                        } else {
                                            "Repeat $reps/3"
                                        },
                                        color = if (reps >= 3) palette.onBadgeSage else palette.onSurface,
                                        fontSize = theme.sp(12f),
                                        fontWeight = FontWeight.SemiBold,
                                    )
                                }
                            }

                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .clickable(role = Role.Checkbox) {
                                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onToggleMemorized(memKey)
                                    },
                                contentAlignment = Alignment.Center,
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(28.dp)
                                        .clip(CircleShape)
                                        .background(if (isMemorized) palette.brandPine else palette.surfaceRecessed)
                                        .border(
                                            BorderStroke(1.dp, if (isMemorized) palette.brandPine else palette.hairline),
                                            CircleShape,
                                        ),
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
                                color = palette.onSurface.copy(alpha = 0.85f),
                                style = TextStyle(
                                    fontSize = theme.sp(14f),
                                    lineHeight = theme.sp(22f),
                                    fontWeight = FontWeight.Medium,
                                    platformStyle = BanglaPlatformStyle,
                                ),
                            )
                        }
                    }

                    // Paired Bangla / English Meaning
                    AnimatedContent(
                        targetState = hideMeaning,
                        transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(120)) },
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
                                    color = palette.mutedText,
                                    fontSize = theme.sp(13.5f),
                                    fontWeight = FontWeight.Medium,
                                )
                            }
                        } else {
                            Text(
                                text = if (isBn) dua.bn else dua.en,
                                color = palette.secondaryText,
                                style = TextStyle(
                                    fontSize = theme.sp(15f),
                                    lineHeight = theme.sp(25f),
                                    platformStyle = BanglaPlatformStyle,
                                ),
                            )
                        }
                    }

                    // Reference / Hadith Virtue Note
                    val ref = if (isBn) dua.referenceBn else dua.referenceEn
                    if (!ref.isNullOrBlank()) {
                        Text(
                            text = ref,
                            color = palette.mutedText,
                            style = TextStyle(
                                fontSize = theme.sp(12f),
                                lineHeight = theme.sp(18f),
                                platformStyle = BanglaPlatformStyle,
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
                color = palette.mutedText,
                fontSize = theme.sp(11.5f),
                textAlign = TextAlign.Center,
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
    }
}

private val bnDuaDigits = charArrayOf('০', '১', '২', '৩', '৪', '৫', '৬', '৭', '৮', '৯')

private fun toBnDigitsDua(value: Int): String = value.toString().map { ch ->
    if (ch in '0'..'9') bnDuaDigits[ch - '0'] else ch
}.joinToString("")
