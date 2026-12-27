package com.muqime.app.feature.learn

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.muqime.app.core.designsystem.AppLanguage
import com.muqime.app.core.designsystem.LocalMuqimeStrings
import com.muqime.app.core.designsystem.LocalMuqimeTheme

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
                            "ধাপ ${activeStepIdx + 1} / ${steps.size}"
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
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(22.dp),
                        color = palette.surfaceCard,
                        border = BorderStroke(1.dp, palette.hairline),
                        shadowElevation = 0.dp,
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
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

                // Honest Placeholder Status & Progress Card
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
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = if (isBn) "হানাফি (ডিফল্ট)" else "Hanafi (Default)",
                                color = palette.brandPine,
                                fontSize = theme.sp(13f),
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = if (isBn) "$doneCount / $totalLessons সম্পন্ন" else "$doneCount of $totalLessons done",
                                color = palette.mutedText,
                                fontSize = theme.sp(13f),
                                fontWeight = FontWeight.Medium,
                            )
                        }
                        LinearProgressIndicator(
                            progress = { if (totalLessons == 0) 0f else doneCount / totalLessons.toFloat() },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(CircleShape),
                            color = palette.brandPine,
                            trackColor = palette.surfaceRecessed,
                        )
                        if (!data.scholarVerified) {
                            Text(
                                text = if (isBn) {
                                    "নোট: বর্তমানে [PLACEHOLDER] পাঠ্যক্রম প্রিভিউ চলছে। আলেমদের যাচাইকৃত আরবি ও দোয়া পরবর্তী ধাপে যুক্ত হবে।"
                                } else {
                                    "Preview mode: [PLACEHOLDER] curriculum. Scholar-verified Arabic & rulings will be imported before release."
                                },
                                color = palette.mutedText,
                                fontSize = theme.sp(12.5f),
                                lineHeight = theme.sp(18f),
                            )
                        }
                    }
                }

                // 3 Curriculum Units
                data.units.forEach { unit ->
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(22.dp),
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
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = if (isBn) "ইউনিট ${unit.number}" else "Unit ${unit.number}",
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
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable(role = Role.Button) {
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
                                        modifier = Modifier
                                            .size(30.dp)
                                            .clip(CircleShape)
                                            .background(if (isDone) palette.onSurface else palette.surfaceRecessed),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        if (isDone) {
                                            Icon(
                                                imageVector = Icons.Rounded.Check,
                                                contentDescription = null,
                                                tint = palette.surface,
                                                modifier = Modifier.size(16.dp),
                                            )
                                        } else {
                                            Text(
                                                text = item.id,
                                                color = palette.onSurface,
                                                fontSize = theme.sp(12f),
                                                fontWeight = FontWeight.Bold,
                                            )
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
                                            text = if (isBn) "~${item.durationMin} মি" else "~${item.durationMin}m",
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
