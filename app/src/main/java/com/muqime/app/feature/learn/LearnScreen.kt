package com.muqime.app.feature.learn

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.muqime.app.R
import com.muqime.app.core.designsystem.AppLanguage
import com.muqime.app.core.designsystem.LocalMuqimeStrings
import com.muqime.app.core.designsystem.LocalMuqimeTheme
import com.muqime.app.core.designsystem.SculptedCard
import com.muqime.app.core.designsystem.tactileClickable

@Composable
fun LearnScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val theme = LocalMuqimeTheme.current
    val strings = LocalMuqimeStrings.current
    val palette = theme.palette
    val haptics = LocalHapticFeedback.current
    val isBn = strings.lang == AppLanguage.BN

    val progressStore = remember(context) { LearnProgressStore(context) }
    var completedIds by remember { mutableStateOf(progressStore.completedLessonIds()) }

    var curriculum by remember { mutableStateOf<SalahCurriculum?>(null) }
    var loadError by remember { mutableStateOf(false) }
    var reloadKey by remember { mutableIntStateOf(0) }

    var activeLesson by remember { mutableStateOf<SalahLesson?>(null) }
    var activeStepIdx by remember { mutableIntStateOf(0) }
    var showIkhtilaf by remember { mutableStateOf(false) }

    LaunchedEffect(reloadKey) {
        loadError = false
        runCatching { SalahContentRepository.loadFromAssets(context) }
            .onSuccess { curriculum = it }
            .onFailure { loadError = true }
    }

    // Lesson Player View
    val lesson = activeLesson
    if (lesson != null) {
        val steps = lesson.steps
        val currentStep = steps.getOrNull(activeStepIdx) ?: steps.firstOrNull()
        val progress = if (steps.isEmpty()) 0f else (activeStepIdx + 1f) / steps.size.toFloat()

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
                IconButton(
                    onClick = {
                        activeLesson = null
                        activeStepIdx = 0
                        showIkhtilaf = false
                    },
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
                        color = palette.onSurface,
                        fontSize = theme.sp(18f),
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = if (isBn) {
                            "ধাপ ${toBnDigits(activeStepIdx + 1)} / ${toBnDigits(steps.size)}"
                        } else {
                            "Step ${activeStepIdx + 1} of ${steps.size}"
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
            )

            if (currentStep != null) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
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
                                    .size(60.dp)
                                    .align(Alignment.CenterHorizontally),
                            )
                            Text(
                                text = if (isBn) currentStep.headingBn else currentStep.headingEn,
                                color = palette.onSurface,
                                fontSize = theme.sp(18f),
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = if (isBn) currentStep.bodyBn else currentStep.bodyEn,
                                color = palette.secondaryText,
                                fontSize = theme.sp(15.5f),
                                lineHeight = theme.sp(24f),
                            )

                            val arabic = currentStep.arabicPlaceholder
                            if (!arabic.isNullOrBlank()) {
                                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(palette.surfaceRecessed)
                                            .padding(14.dp),
                                    ) {
                                        Text(
                                            text = arabic,
                                            color = palette.onSurface,
                                            fontSize = theme.sp(16f),
                                            lineHeight = theme.sp(26f),
                                        )
                                    }
                                }
                            }
                        }
                    }

                    val ikhtilafText = if (isBn) currentStep.ikhtilafBn else currentStep.ikhtilafEn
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
                OutlinedButton(
                    onClick = {
                        if (activeStepIdx > 0) {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            activeStepIdx--
                            showIkhtilaf = false
                        }
                    },
                    enabled = activeStepIdx > 0,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, palette.hairline),
                ) {
                    Text(
                        text = if (isBn) "আগের ধাপ" else "Previous",
                        fontSize = theme.sp(14.5f),
                    )
                }

                val isLastStep = activeStepIdx >= steps.lastIndex
                Button(
                    onClick = {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        if (!isLastStep) {
                            activeStepIdx++
                            showIkhtilaf = false
                        } else {
                            completedIds = progressStore.markCompleted(lesson.id)
                            activeLesson = null
                            activeStepIdx = 0
                            showIkhtilaf = false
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

    // Curriculum Hub View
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
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    color = palette.surfaceCard,
                    border = BorderStroke(1.dp, palette.hairline),
                    shadowElevation = 0.dp,
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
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
                                    "নোট: বর্তমানে [PLACEHOLDER] পাঠ্যক্রম প্রিভিউ চলছে। আলেমদের যাচাইকৃত আরবি ও দোয়া পরবর্তী ধাপে যুক্ত হবে।"
                                } else {
                                    "Preview mode: [PLACEHOLDER] curriculum. Scholar-verified Arabic & rulings will be imported before release."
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
                                        activeStepIdx = 0
                                        showIkhtilaf = false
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

                // 3 Curriculum Units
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
                                            activeStepIdx = 0
                                            showIkhtilaf = false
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
                                            text = if (isBn) item.titleBn else item.titleEn,
                                            color = palette.onSurface,
                                            fontSize = theme.sp(15f),
                                            fontWeight = FontWeight.SemiBold,
                                        )
                                        Text(
                                            text = if (isBn) "~${toBnDigits(item.durationMin)} মি" else "~${item.durationMin}m",
                                            color = palette.mutedText,
                                            fontSize = theme.sp(12.5f),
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
                }
            }
        }

        Spacer(Modifier.height(6.dp))
    }
}

private val bnDigitsMap = charArrayOf('০', '১', '২', '৩', '৪', '৫', '৬', '৭', '৮', '৯')

private fun toBnDigits(value: Int): String = toBnDigits(value.toString())

private fun toBnDigits(raw: String): String = buildString(raw.length) {
    for (ch in raw) {
        if (ch in '0'..'9') append(bnDigitsMap[ch - '0']) else append(ch)
    }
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
    else -> R.drawable.wudu_hero_clay
}
