package com.muqime.app.feature.qibla

import com.muqime.app.core.designsystem.AppLanguage
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class QiblaCalculatorTest {

    @Test
    fun dhakaBearingAndDistanceMatchExpectedGreatCircle() {
        val bearing = QiblaCalculator.bearingDegrees(23.8103, 90.4125)
        assertTrue("Expected Dhaka Qibla ~277.6°, got $bearing", bearing in 277.0..278.5)

        val distance = QiblaCalculator.distanceKm(23.8103, 90.4125)
        assertTrue("Expected Dhaka distance ~5158 km, got $distance", distance in 5140.0..5180.0)
    }

    @Test
    fun shortestAngleDeltaWrapsCleanlyAcrossZero() {
        assertEquals(20f, QiblaCalculator.shortestAngleDelta(350f, 10f), 0.01f)
        assertEquals(-20f, QiblaCalculator.shortestAngleDelta(10f, 350f), 0.01f)
    }

    @Test
    fun localizedNumbersUseBengaliDigitsInBnMode() {
        assertEquals("৫,১৫৮", QiblaCalculator.toLocalizedNumber(5158, AppLanguage.BN))
        assertEquals("২৭৭.৬", QiblaCalculator.toLocalizedDecimal(277.64, AppLanguage.BN))
        assertTrue(QiblaCalculator.formatDms(23.8103, true, AppLanguage.BN).endsWith("উ"))
        assertTrue(QiblaCalculator.formatDms(90.4125, false, AppLanguage.EN).endsWith("E"))
    }
}
