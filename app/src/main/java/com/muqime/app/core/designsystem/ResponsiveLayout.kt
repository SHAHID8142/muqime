package com.muqime.app.core.designsystem

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.max
import kotlin.math.roundToInt

/**
 * Balanced button content padding reclaiming 16dp horizontal room vs Material3's 24dp default
 * so Bangla labels never crush prematurely on 360dp phones or large font scales.
 */
val MuqimeButtonContentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp)

/**
 * Pure layout solver for [MuqimeActionButtonRow], exposed internally for deterministic unit tests.
 */
internal data class ActionButtonRowPlan(
    val stacked: Boolean,
    val secondaryWidth: Int,
    val primaryWidth: Int,
)

internal fun computeActionButtonRowPlan(
    maxWidth: Int,
    gapPx: Int,
    secondaryIntrinsicWidth: Int,
    primaryIntrinsicWidth: Int,
    secondaryWeight: Float,
    primaryWeight: Float,
): ActionButtonRowPlan {
    val safeMax = max(1, maxWidth)
    val safeSec = secondaryIntrinsicWidth.coerceAtLeast(0)
    val safePri = primaryIntrinsicWidth.coerceAtLeast(0)
    val needed = safeSec + gapPx + safePri
    if (needed <= safeMax) {
        val extra = (safeMax - needed).coerceAtLeast(0)
        val totalWeight = (secondaryWeight + primaryWeight).coerceAtLeast(0.001f)
        val secW = safeSec + (extra * (secondaryWeight / totalWeight)).roundToInt()
        val priW = (safeMax - gapPx - secW).coerceAtLeast(safePri)
        return ActionButtonRowPlan(
            stacked = false,
            secondaryWidth = secW,
            primaryWidth = priW,
        )
    }
    return ActionButtonRowPlan(
        stacked = true,
        secondaryWidth = safeMax,
        primaryWidth = safeMax,
    )
}

/**
 * Responsive dual-button container that prevents Bangla/English buttons from ever crushing
 * vertically into single-letter columns on compact (360dp) phones or large system font scales.
 *
 * - Measures single-line intrinsic widths of both buttons without double-composing state.
 * - If both fit side-by-side cleanly (`secIntrinsic + gap + priIntrinsic <= maxWidth`), lays them
 *   side-by-side at matched height, guaranteeing neither button receives less than its intrinsic width.
 * - Otherwise stacks them full-width vertically (Primary CTA on top by default).
 */
@Composable
fun MuqimeActionButtonRow(
    primary: @Composable () -> Unit,
    secondary: (@Composable () -> Unit)? = null,
    modifier: Modifier = Modifier,
    horizontalSpacing: Dp = 10.dp,
    verticalSpacing: Dp = 10.dp,
    primaryWeight: Float = 1.4f,
    secondaryWeight: Float = 1f,
    primaryFirstWhenStacked: Boolean = true,
) {
    if (secondary == null) {
        Box(modifier = modifier.fillMaxWidth()) {
            primary()
        }
        return
    }

    Layout(
        content = {
            secondary()
            primary()
        },
        modifier = modifier.fillMaxWidth(),
    ) { measurables, constraints ->
        val secMeasurable = measurables[0]
        val priMeasurable = measurables[1]
        val maxW = if (constraints.hasBoundedWidth) constraints.maxWidth else 1080
        val hGap = horizontalSpacing.roundToPx()
        val vGap = verticalSpacing.roundToPx()

        val secIntrinsic = secMeasurable.maxIntrinsicWidth(Constraints.Infinity)
        val priIntrinsic = priMeasurable.maxIntrinsicWidth(Constraints.Infinity)

        val plan = computeActionButtonRowPlan(
            maxWidth = maxW,
            gapPx = hGap,
            secondaryIntrinsicWidth = secIntrinsic,
            primaryIntrinsicWidth = priIntrinsic,
            secondaryWeight = secondaryWeight,
            primaryWeight = primaryWeight,
        )

        if (!plan.stacked) {
            val secPlaceable = secMeasurable.measure(
                Constraints(
                    minWidth = plan.secondaryWidth,
                    maxWidth = plan.secondaryWidth,
                    minHeight = constraints.minHeight,
                    maxHeight = constraints.maxHeight,
                ),
            )
            val priPlaceable = priMeasurable.measure(
                Constraints(
                    minWidth = plan.primaryWidth,
                    maxWidth = plan.primaryWidth,
                    minHeight = constraints.minHeight,
                    maxHeight = constraints.maxHeight,
                ),
            )
            val rowH = max(secPlaceable.height, priPlaceable.height)
            layout(maxW, rowH) {
                secPlaceable.placeRelative(
                    x = 0,
                    y = (rowH - secPlaceable.height) / 2,
                )
                priPlaceable.placeRelative(
                    x = plan.secondaryWidth + hGap,
                    y = (rowH - priPlaceable.height) / 2,
                )
            }
        } else {
            val fullConstraints = Constraints(
                minWidth = maxW,
                maxWidth = maxW,
                minHeight = 0,
                maxHeight = constraints.maxHeight,
            )
            val secPlaceable = secMeasurable.measure(fullConstraints)
            val priPlaceable = priMeasurable.measure(fullConstraints)
            val totalH = secPlaceable.height + vGap + priPlaceable.height
            layout(maxW, totalH) {
                if (primaryFirstWhenStacked) {
                    priPlaceable.placeRelative(x = 0, y = 0)
                    secPlaceable.placeRelative(x = 0, y = priPlaceable.height + vGap)
                } else {
                    secPlaceable.placeRelative(x = 0, y = 0)
                    priPlaceable.placeRelative(x = 0, y = secPlaceable.height + vGap)
                }
            }
        }
    }
}

/**
 * Unbreakable compact pill badge (`maxLines = 1, softWrap = false`) designed to pair with
 * `FlowRow` headers so badges like "জুমাবার", "v0.13.0-dev", or "অটো" never split mid-word.
 */
@Composable
fun MuqimePillBadge(
    text: String,
    backgroundColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier,
    baseSp: Float = 14f,
    cornerRadius: Dp = MuqimeRadius.pill,
    horizontalPadding: Dp = 10.dp,
    verticalPadding: Dp = 3.dp,
    tabular: Boolean = false,
) {
    val theme = LocalMuqimeTheme.current
    val baseStyle = TextStyle(
        color = contentColor,
        fontSize = theme.chromeSp(baseSp),
        fontWeight = FontWeight.SemiBold,
    )
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(cornerRadius))
            .background(backgroundColor)
            .padding(horizontal = horizontalPadding, vertical = verticalPadding),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis,
            style = if (tabular) banglaTabularStyle(baseStyle) else banglaStyle(baseStyle),
        )
    }
}
