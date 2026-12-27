package com.muqime.app

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.media.AudioAttributes
import android.media.RingtoneManager
import com.muqime.app.feature.prayertimes.PrayerTimesStore

class MuqimeApp : Application() {
    val prayerTimesStore: PrayerTimesStore by lazy { PrayerTimesStore(applicationContext) }

    override fun onCreate() {
        super.onCreate()
        createPrayerNotificationChannels()
    }

    private fun createPrayerNotificationChannels() {
        val manager = getSystemService(NotificationManager::class.java) ?: return
        val soundUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
        val audioAttrs = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_ALARM)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()

        val prayerChannel = NotificationChannel(
            CHANNEL_PRAYER_ALERTS,
            "নামাজের ওয়াক্ত ও অ্যালার্ম",
            NotificationManager.IMPORTANCE_HIGH,
        ).apply {
            description = "ফজর, যোহর, আসর, মাগরিব, এশা এবং জুমার নামাজের সময় মনে করিয়ে দেয়"
            enableVibration(true)
            setSound(soundUri, audioAttrs)
        }
        manager.createNotificationChannel(prayerChannel)
    }

    companion object {
        const val CHANNEL_PRAYER_ALERTS = "muqime_prayer_alerts"
    }
}
