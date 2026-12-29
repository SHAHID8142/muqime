package com.muqime.app.feature.prayertimes

import com.muqime.app.R
import com.muqime.app.core.designsystem.AppLanguage
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PrayerAlarmNotificationTest {

    @Test
    fun banglaAlarmNotificationUsesCleanBanglaButtonsAndExactPrayerIcon() {
        val content = PrayerAlarmScheduler.formatAlarmNotificationContent(
            prayerKey = PrayerKey.ASR,
            prayerName = "আসর",
            prayerTime = "বিকাল ৩:৪৫",
            reminderMins = 0,
            isSnoozed = false,
            lang = AppLanguage.BN,
        )
        assertEquals(R.drawable.asr_afternoon_clay, content.iconRes)
        assertEquals("আসর · বিকাল ৩:৪৫", content.heroTitle)
        assertEquals("আসর-এর ওয়াক্ত শুরু হয়েছে", content.eyebrow)
        assertEquals("বন্ধ করুন", content.stopLabel)
        assertEquals("৫ মি পর", content.snoozeLabel)
        assertEquals("ওয়াক্ত", content.statusBadge)
        assertTrue("No mixed slash English/Bangla button text", !content.stopLabel.contains("/"))
    }

    @Test
    fun englishReminderNotificationLocalizesButtonsAndRemainingMinutes() {
        val content = PrayerAlarmScheduler.formatAlarmNotificationContent(
            prayerKey = PrayerKey.FAJR,
            prayerName = "Fajr",
            prayerTime = "5:19 AM",
            reminderMins = 10,
            isSnoozed = false,
            lang = AppLanguage.EN,
        )
        assertEquals(R.drawable.fajr_dawn_clay, content.iconRes)
        assertEquals("Fajr · 5:19 AM", content.heroTitle)
        assertEquals("Get Ready · 10 min remaining", content.eyebrow)
        assertEquals("Stop", content.stopLabel)
        assertEquals("Snooze 5m", content.snoozeLabel)
        assertEquals("10m", content.statusBadge)
    }

    @Test
    fun legacyUpgradeAlarmWithoutKeyInfersCorrectIconAndSnoozeBadge() {
        val content = PrayerAlarmScheduler.formatAlarmNotificationContent(
            prayerKey = null,
            prayerName = "জুমার নামাজ",
            prayerTime = "দুপুর ১:১৫",
            reminderMins = 0,
            isSnoozed = true,
            lang = AppLanguage.BN,
        )
        assertEquals(R.drawable.jummah_minbar_clay, content.iconRes)
        assertEquals("স্নুজ", content.statusBadge)
        assertEquals("বন্ধ করুন", content.stopLabel)
        assertEquals("৫ মি পর", content.snoozeLabel)
    }
}
