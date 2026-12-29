package com.muqime.app.core.designsystem

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ResponsiveScaleTest {

    @Test
    fun actionButtonRowPlacesSideBySideWhenBothIntrinsicWidthsFit() {
        val plan = computeActionButtonRowPlan(
            maxWidth = 360,
            gapPx = 10,
            secondaryIntrinsicWidth = 110,
            primaryIntrinsicWidth = 150,
            secondaryWeight = 1f,
            primaryWeight = 1.5f,
        )
        assertFalse("Should fit side by side when 110+10+150 <= 360", plan.stacked)
        assertTrue("Secondary must never receive less than its single-line intrinsic width", plan.secondaryWidth >= 110)
        assertTrue("Primary must never receive less than its single-line intrinsic width", plan.primaryWidth >= 150)
        assertEquals(360, plan.secondaryWidth + 10 + plan.primaryWidth)
    }

    @Test
    fun actionButtonRowGuaranteesIntrinsicMinimumEvenWithSkewedWeights() {
        // Reproduces PrayerEditSheet Reset (145px) + Save (165px) on 320px width:
        // naive 1:2 weighting would crush Reset to 103px (<145px); solver must protect >= 145px.
        val plan = computeActionButtonRowPlan(
            maxWidth = 320,
            gapPx = 10,
            secondaryIntrinsicWidth = 145,
            primaryIntrinsicWidth = 165,
            secondaryWeight = 1f,
            primaryWeight = 2f,
        )
        assertFalse(plan.stacked)
        assertEquals(145, plan.secondaryWidth)
        assertEquals(165, plan.primaryWidth)
    }

    @Test
    fun actionButtonRowAutoStacksFullWidthWhenSideBySideWouldCrush() {
        // Reproduces friend's Settings screenshot: "আপডেট চেক করুন" (230px) + "ইনস্টল করুন" (165px) on 320px width
        val plan = computeActionButtonRowPlan(
            maxWidth = 320,
            gapPx = 10,
            secondaryIntrinsicWidth = 230,
            primaryIntrinsicWidth = 165,
            secondaryWeight = 1.2f,
            primaryWeight = 1f,
        )
        assertTrue("Must stack vertically when combined intrinsic widths exceed maxWidth", plan.stacked)
        assertEquals(320, plan.secondaryWidth)
        assertEquals(320, plan.primaryWidth)
    }

    @Test
    fun chromeSpPreservesFloorAndCapsDoubleScaling() {
        // Normal 1.0x OS + DEFAULT keeps exact 14sp floor
        val normal = scaledChromeSp(14f, TextSizeMode.DEFAULT, osFontScale = 1.0f)
        assertEquals(14f, normal.value, 0.01f)

        // Normal 1.0x OS + LARGEST (1.25x) scales up to 17.5sp
        val largestNormalOs = scaledChromeSp(14f, TextSizeMode.LARGEST, osFontScale = 1.0f)
        assertEquals(17.5f, largestNormalOs.value, 0.01f)

        // Double-scaled 1.3x OS + LARGEST (1.25x = 1.625x raw) caps rendered dp at 14 * 1.35 = 18.9dp
        val doubleScaled = scaledChromeSp(14f, TextSizeMode.LARGEST, osFontScale = 1.3f)
        val renderedDp = doubleScaled.value * 1.3f
        assertEquals(14f * MAX_CHROME_EFFECTIVE_SCALE, renderedDp, 0.05f)
    }

    @Test
    fun localizeDigitsConvertsVersionStringsInBanglaOnly() {
        assertEquals("০.১২.০-audit", localizeDigits("0.12.0-audit", isBn = true))
        assertEquals("0.12.0-audit", localizeDigits("0.12.0-audit", isBn = false))
        assertEquals("v০.১৩.০-dev", localizeDigits("v0.13.0-dev", isBn = true))
    }
}
