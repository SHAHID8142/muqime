package com.muqime.app.feature.prayertimes

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.PageSize
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.muqime.app.core.designsystem.AppLanguage
import com.muqime.app.core.designsystem.LocalMuqimeStrings
import com.muqime.app.core.designsystem.LocalMuqimeTheme
import com.muqime.app.core.designsystem.MuqimeRadius
import com.muqime.app.core.designsystem.banglaStyle
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import kotlin.math.absoluteValue

private val ITEM_HEIGHT = 42.dp
private val WHEEL_HEIGHT = ITEM_HEIGHT * 3
private const val LOOP_COUNT = 12_000

/**
 * Circular, smooth-scaling Compose VerticalPager Time Wheel (Hour : Minute) + aligned AM/PM toggle.
 * Uses rememberUpdatedState so Hour, Minute, and AM/PM never overwrite each other with stale state.
 */
@Composable
fun WheelTimePicker(
    hour24: Int,
    minute: Int,
    onTimeChange: (nextHour24: Int, nextMinute: Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val theme = LocalMuqimeTheme.current
    val strings = LocalMuqimeStrings.current
    val palette = theme.palette
    val haptics = LocalHapticFeedback.current
    val formatTwoDigits: (Int) -> String = { v ->
        val raw = v.toString().padStart(2, '0')
        if (strings.lang == AppLanguage.BN) toBanglaDigits(raw) else raw
    }

    val isPm = hour24 >= 12
    val hour12 = if (hour24 % 12 == 0) 12 else hour24 % 12

    val hourItems = remember { (1..12).toList() }
    val minuteItems = remember { (0..59).toList() }

    Surface(
        shape = RoundedCornerShape(MuqimeRadius.row),
        color = palette.surfaceCard,
        border = BorderStroke(1.dp, palette.hairline),
        modifier = modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            // Left/Center: Hour : Minute Wheel Stage with dedicated center selection band
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(WHEEL_HEIGHT),
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.88f)
                        .height(ITEM_HEIGHT)
                        .clip(RoundedCornerShape(12.dp))
                        .background(palette.surfaceRecessed.copy(alpha = 0.72f)),
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                ) {
                    CircularWheelColumn(
                        items = hourItems,
                        selectedItem = hour12,
                        formatItem = formatTwoDigits,
                        onSelected = { newH12 ->
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            val nextH24 = to24Hour(newH12, isPm)
                            if (nextH24 != hour24) onTimeChange(nextH24, minute)
                        },
                        modifier = Modifier.width(68.dp),
                    )

                    Text(
                        text = ":",
                        style = banglaStyle(
                            TextStyle(
                                color = palette.onSurface,
                                fontSize = theme.sp(22f),
                                fontWeight = FontWeight.Bold,
                            )
                        ),
                        modifier = Modifier.padding(horizontal = 4.dp),
                    )

                    CircularWheelColumn(
                        items = minuteItems,
                        selectedItem = minute,
                        formatItem = formatTwoDigits,
                        onSelected = { newMin ->
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            if (newMin != minute) onTimeChange(hour24, newMin)
                        },
                        modifier = Modifier.width(68.dp),
                    )
                }

                // Soft top & bottom gradient fade masks
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(24.dp)
                        .align(Alignment.TopCenter)
                        .background(
                            Brush.verticalGradient(
                                listOf(palette.surfaceCard, palette.surfaceCard.copy(alpha = 0f))
                            )
                        ),
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(24.dp)
                        .align(Alignment.BottomCenter)
                        .background(
                            Brush.verticalGradient(
                                listOf(palette.surfaceCard.copy(alpha = 0f), palette.surfaceCard)
                            )
                        ),
                )
            }

            // Right: Clean, separated AM / PM Toggle Stack
            Column(
                modifier = Modifier.padding(start = 8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                AmPmChip(
                    label = "AM",
                    selected = !isPm,
                    onClick = {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        if (isPm) onTimeChange(to24Hour(hour12, false), minute)
                    },
                )
                AmPmChip(
                    label = "PM",
                    selected = isPm,
                    onClick = {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        if (!isPm) onTimeChange(to24Hour(hour12, true), minute)
                    },
                )
            }
        }
    }
}

@Composable
private fun CircularWheelColumn(
    items: List<Int>,
    selectedItem: Int,
    formatItem: (Int) -> String,
    onSelected: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val theme = LocalMuqimeTheme.current
    val palette = theme.palette
    val scope = rememberCoroutineScope()
    val currentOnSelected by rememberUpdatedState(onSelected)

    val size = items.size
    val midBase = (LOOP_COUNT / 2) - ((LOOP_COUNT / 2) % size)
    val initialIndex = midBase + items.indexOf(selectedItem).coerceAtLeast(0)
    val pagerState = rememberPagerState(initialPage = initialIndex) { LOOP_COUNT }
    var lastEmittedValue by remember { mutableIntStateOf(selectedItem) }

    LaunchedEffect(selectedItem) {
        if (selectedItem != lastEmittedValue) {
            lastEmittedValue = selectedItem
            val curMod = pagerState.currentPage % size
            val targetIdx = items.indexOf(selectedItem).coerceAtLeast(0)
            val delta = targetIdx - curMod
            if (delta != 0) {
                pagerState.animateScrollToPage(pagerState.currentPage + delta)
            }
        }
    }

    LaunchedEffect(pagerState) {
        snapshotFlow { pagerState.currentPage }
            .distinctUntilChanged()
            .collect { page ->
                val value = items[page % size]
                if (value != lastEmittedValue) {
                    lastEmittedValue = value
                    currentOnSelected(value)
                }
            }
    }

    VerticalPager(
        state = pagerState,
        pageSize = PageSize.Fixed(ITEM_HEIGHT),
        contentPadding = PaddingValues(vertical = ITEM_HEIGHT),
        beyondViewportPageCount = 2,
        modifier = modifier.height(WHEEL_HEIGHT),
    ) { page ->
        val pageOffset = ((pagerState.currentPage - page) + pagerState.currentPageOffsetFraction).absoluteValue
        val fraction = (1f - pageOffset.coerceIn(0f, 1f))
        val scale = 0.80f + (0.20f * fraction)
        val alpha = 0.30f + (0.70f * fraction)
        val isCentered = pageOffset < 0.45f

        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .fillMaxWidth()
                .height(ITEM_HEIGHT)
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                    this.alpha = alpha
                }
                .clickable {
                    scope.launch { pagerState.animateScrollToPage(page) }
                },
        ) {
            Text(
                text = formatItem(items[page % size]),
                style = banglaStyle(
                    TextStyle(
                        color = if (isCentered) palette.onSurface else palette.mutedText,
                        fontSize = theme.sp(22f),
                        fontWeight = if (isCentered) FontWeight.Bold else FontWeight.Medium,
                    )
                ),
            )
        }
    }
}

@Composable
private fun AmPmChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val theme = LocalMuqimeTheme.current
    val palette = theme.palette

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .width(56.dp)
            .clip(RoundedCornerShape(11.dp))
            .background(if (selected) palette.brandPine else palette.surfaceRecessed)
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp),
    ) {
        Text(
            text = label,
            style = banglaStyle(
                TextStyle(
                    color = if (selected) palette.onBrandPine else palette.secondaryText,
                    fontSize = theme.sp(14f),
                    fontWeight = FontWeight.Bold,
                )
            ),
        )
    }
}

private fun to24Hour(hour12: Int, isPm: Boolean): Int = when {
    isPm && hour12 == 12 -> 12
    isPm -> hour12 + 12
    !isPm && hour12 == 12 -> 0
    else -> hour12
}
