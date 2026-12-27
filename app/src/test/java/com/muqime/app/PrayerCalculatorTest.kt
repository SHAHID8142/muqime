package com.muqime.app

import com.muqime.app.core.model.BangladeshCities
import com.muqime.app.feature.prayertimes.AsrMadhabId
import com.muqime.app.feature.prayertimes.CalcMethodId
import com.muqime.app.feature.prayertimes.PrayerAlarmConfig
import com.muqime.app.feature.prayertimes.PrayerCalculator
import com.muqime.app.feature.prayertimes.PrayerKey
import com.muqime.app.feature.prayertimes.TimeMode
import com.muqime.app.feature.prayertimes.defaultPrayerConfigs
import com.muqime.app.feature.prayertimes.formatBanglaCalendarDate
import com.muqime.app.feature.prayertimes.formatHijriDateBn
import com.muqime.app.feature.prayertimes.toBanglaDigits
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.ZoneId

class PrayerCalculatorTest {
    @Test
    fun dhakaDailySchedule_isStrictlyOrdered() {
        val dhaka = BangladeshCities.findById("dhaka")
        val schedule = PrayerCalculator.computeDay(
            city = dhaka,
            date = LocalDate.of(2026, 12, 27),
            method = CalcMethodId.KARACHI,
            madhab = AsrMadhabId.HANAFI,
        )
        assertTrue(schedule.fajr.isBefore(schedule.sunrise))
        assertTrue(schedule.sunrise.isBefore(schedule.dhuhr))
        assertTrue(schedule.dhuhr.isBefore(schedule.asr))
        assertTrue(schedule.asr.isBefore(schedule.maghrib))
        assertTrue(schedule.maghrib.isBefore(schedule.isha))
    }

    @Test
    fun hanafiAsr_isLaterThanShafiAsr() {
        val dhaka = BangladeshCities.findById("dhaka")
        val date = LocalDate.of(2026, 12, 27)
        val hanafi = PrayerCalculator.computeDay(dhaka, date, CalcMethodId.KARACHI, AsrMadhabId.HANAFI)
        val shafi = PrayerCalculator.computeDay(dhaka, date, CalcMethodId.KARACHI, AsrMadhabId.SHAFI)
        assertTrue(hanafi.asr.isAfter(shafi.asr))
    }

    @Test
    fun manualOverride_takesPrecedenceOverAutoOffset() {
        val dhaka = BangladeshCities.findById("dhaka")
        val date = LocalDate.of(2026, 12, 27)
        val zone = ZoneId.of("Asia/Dhaka")
        val schedule = PrayerCalculator.computeDay(dhaka, date, CalcMethodId.KARACHI, AsrMadhabId.HANAFI)
        val cfg = PrayerAlarmConfig(
            timeMode = TimeMode.MANUAL,
            manualHour24 = 5,
            manualMinute = 15,
            offsetMinutes = 12,
        )
        val resolved = PrayerCalculator.resolveConfiguredInstant(PrayerKey.FAJR, schedule.fajr, cfg, date, zone)
        val zdt = resolved.atZone(zone)
        assertEquals(5, zdt.hour)
        assertEquals(15, zdt.minute)
    }

    @Test
    fun bangladeshCities_hasAll64Districts() {
        assertEquals(64, BangladeshCities.all.size)
        assertEquals("৬৪", toBanglaDigits(BangladeshCities.all.size))
        assertTrue(defaultPrayerConfigs().containsKey(PrayerKey.JUMMAH))
    }

    @Test
    fun banglaAndHijriDates_formatAccurately() {
        assertEquals("১ বৈশাখ ১৪৩৩", formatBanglaCalendarDate(LocalDate.of(2026, 4, 14)))
        assertEquals("১২ পৌষ ১৪৩৩", formatBanglaCalendarDate(LocalDate.of(2026, 12, 27)))
        val hijri = formatHijriDateBn(LocalDate.of(2026, 12, 27))
        assertTrue(hijri.endsWith("হি."))
    }
}
