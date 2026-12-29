package com.muqime.app

import android.app.Application
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.media.AudioAttributes
import android.media.RingtoneManager
import com.muqime.app.core.audio.OfflineAudioManager
import com.muqime.app.feature.prayertimes.PrayerTimesStore

class MuqimeApp : Application() {
    val prayerTimesStore: PrayerTimesStore by lazy { PrayerTimesStore(applicationContext) }

    override fun onCreate() {
        super.onCreate()
        createPrayerNotificationChannels()
        OfflineAudioManager.initializeObserver(applicationContext)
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

        val ongoingChannel = NotificationChannel(
            CHANNEL_ONGOING_PRAYER,
            "লক স্ক্রিন ও চলমান নামাজের সময়",
            NotificationManager.IMPORTANCE_LOW,
        ).apply {
            description = "লক স্ক্রিন ও নোটিফিকেশন বারে চলমান ও পরবর্তী নামাজের সময় দেখায়"
            lockscreenVisibility = Notification.VISIBILITY_PUBLIC
            setShowBadge(false)
            enableVibration(false)
            setSound(null, null)
        }
        manager.createNotificationChannel(ongoingChannel)

        val audioDownloadChannel = NotificationChannel(
            CHANNEL_OFFLINE_AUDIO_DOWNLOAD,
            "অফলাইন অডিও ডাউনলোড",
            NotificationManager.IMPORTANCE_LOW,
        ).apply {
            description = "অফলাইন কুরআন ও দোয়ার অডিও ডাউনলোডের অগ্রগতি দেখায়"
            setShowBadge(false)
            enableVibration(false)
            setSound(null, null)
        }
        manager.createNotificationChannel(audioDownloadChannel)
    }

    companion object {
        const val CHANNEL_PRAYER_ALERTS = "muqime_prayer_alerts"
        const val CHANNEL_ONGOING_PRAYER = "muqime_ongoing_prayer"
        const val CHANNEL_OFFLINE_AUDIO_DOWNLOAD = "muqime_offline_audio_download"
    }
}
