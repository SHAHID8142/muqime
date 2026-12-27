package com.muqime.app.core.calendar

import com.muqime.app.core.designsystem.AppLanguage
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.DayOfWeek
import java.time.LocalDate

class TriCalendarTest {

    @Test
    fun pohelaBoishakhBoundaryTransitionsCleanly() {
        val before = TriCalendar.toBangla(LocalDate.of(2026, 4, 13))
        assertEquals(1432, before.year)
        assertEquals(12, before.month)
        assertEquals(30, before.day)

        val pohela = TriCalendar.toBangla(LocalDate.of(2026, 4, 14))
        assertEquals(1433, pohela.year)
        assertEquals(1, pohela.month)
        assertEquals(1, pohela.day)
    }

    @Test
    fun falgunHas30DaysInGregorianLeapYearAnd29Otherwise() {
        val nonLeapFalgun = TriCalendar.banglaMonthDays(1433, 11) // Feb 2027
        assertEquals(29, nonLeapFalgun.size)

        val leapFalgun = TriCalendar.banglaMonthDays(1434, 11) // Feb 2028
        assertEquals(30, leapFalgun.size)
    }

    @Test
    fun hijriMonthDaysAreContiguousAndMatchRequestedMonth() {
        val days = TriCalendar.hijriMonthDays(1448, 7) // Rajab 1448 AH
        assertTrue(days.size in 29..30)
        days.forEachIndexed { index, date ->
            val h = TriCalendar.toHijri(date)
            assertEquals(1448, h.year)
            assertEquals(7, h.month)
            assertEquals(index + 1, h.day)
        }
    }

    @Test
    fun banglaMonthDaysMapBackToSameBanglaMonth() {
        val days = TriCalendar.banglaMonthDays(1433, 1) // Boishakh 1433
        assertEquals(31, days.size)
        days.forEachIndexed { index, date ->
            val b = TriCalendar.toBangla(date)
            assertEquals(1433, b.year)
            assertEquals(1, b.month)
            assertEquals(index + 1, b.day)
        }
    }

    @Test
    fun fridayUsesJumabahInBangla() {
        assertEquals("জুমাবার", TriCalendar.weekdayName(DayOfWeek.FRIDAY, AppLanguage.BN))
        assertEquals("Friday", TriCalendar.weekdayName(DayOfWeek.FRIDAY, AppLanguage.EN))
    }

    @Test
    fun nationalAndIslamicHolidaysAreDetected() {
        val victoryDay = TriCalendar.holidayForDate(LocalDate.of(2026, 12, 16), AppLanguage.BN)
        assertEquals("বিজয় দিবস", victoryDay?.title)

        val pohela = TriCalendar.holidayForDate(LocalDate.of(2026, 4, 14), AppLanguage.EN)
        assertEquals("Pohela Boishakh", pohela?.title)
    }
}
