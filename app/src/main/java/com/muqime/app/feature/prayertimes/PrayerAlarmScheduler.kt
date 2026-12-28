package com.muqime.app.feature.prayertimes

import android.app.AlarmManager
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.muqime.app.MainActivity
import com.muqime.app.MuqimeApp
import com.muqime.app.R
import com.muqime.app.core.model.CityPreset
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

object PrayerAlarmScheduler {
    private const val EXTRA_PRAYER_NAME = "extra_prayer_name"
    private const val EXTRA_PRAYER_TIME = "extra_prayer_time"
    private const val EXTRA_REMINDER_MINS = "extra_reminder_mins"
    private const val EXTRA_RINGTONE_MODE = "extra_ringtone_mode"
    private const val EXTRA_CUSTOM_URI = "extra_custom_uri"

    fun rescheduleAll(
        context: Context,
        city: CityPreset,
        method: CalcMethodId,
        madhab: AsrMadhabId,
        configs: Map<PrayerKey, PrayerAlarmConfig>,
    ) {
        val alarmManager = context.getSystemService(AlarmManager::class.java) ?: return
        val zoneId = ZoneId.systemDefault()
        val now = Instant.now()
        val today = now.atZone(zoneId).toLocalDate()

        for (key in PrayerKey.entries) {
            val cfg = configs[key] ?: PrayerAlarmConfig()
            val pendingIntent = buildPendingIntent(
                context = context,
                requestCode = key.requestCodeBase,
                prayerName = key.titleBn,
                formattedTime = "",
                reminderBeforeMinutes = cfg.reminderBeforeMinutes,
                flags = PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE,
            )
            if (pendingIntent != null) {
                alarmManager.cancel(pendingIntent)
            }
            if (!cfg.enabled || cfg.ringtoneMode == RingtoneMode.SILENT) continue

            val targetDate = findNextDateForKey(key, today, now, city, method, madhab, cfg, zoneId)
            val schedule = PrayerCalculator.computeDay(city, targetDate, method, madhab)
            val prayerInstant = PrayerCalculator.resolveConfiguredInstant(
                key = key,
                baseInstant = schedule.baseInstantFor(key),
                config = cfg,
                date = targetDate,
                zoneId = zoneId,
            )
            val triggerAtMillis = prayerInstant.minusSeconds(cfg.reminderBeforeMinutes * 60L).toEpochMilli()
            if (triggerAtMillis <= now.toEpochMilli()) continue

            val pi = buildPendingIntent(
                context = context,
                requestCode = key.requestCodeBase,
                prayerName = if (key == PrayerKey.JUMMAH) "জুমার নামাজ" else key.titleBn,
                formattedTime = formatBanglaTime(prayerInstant, zoneId),
                reminderBeforeMinutes = cfg.reminderBeforeMinutes,
                ringtoneMode = cfg.ringtoneMode,
                customUri = cfg.customRingtoneUri,
                flags = PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            ) ?: continue

            val canExact = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                alarmManager.canScheduleExactAlarms()
            } else {
                true
            }
            if (canExact) {
                val showIntent = PendingIntent.getActivity(
                    context,
                    key.requestCodeBase + 1,
                    Intent(context, MainActivity::class.java),
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
                )
                alarmManager.setAlarmClock(AlarmManager.AlarmClockInfo(triggerAtMillis, showIntent), pi)
            } else {
                alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pi)
            }
        }
    }

    private fun findNextDateForKey(
        key: PrayerKey,
        today: LocalDate,
        now: Instant,
        city: CityPreset,
        method: CalcMethodId,
        madhab: AsrMadhabId,
        cfg: PrayerAlarmConfig,
        zoneId: ZoneId,
    ): LocalDate {
        for (offsetDays in 0L..7L) {
            val candidate = today.plusDays(offsetDays)
            if (key == PrayerKey.JUMMAH && candidate.dayOfWeek != DayOfWeek.FRIDAY) continue
            val schedule = PrayerCalculator.computeDay(city, candidate, method, madhab)
            val prayerInstant = PrayerCalculator.resolveConfiguredInstant(
                key = key,
                baseInstant = schedule.baseInstantFor(key),
                config = cfg,
                date = candidate,
                zoneId = zoneId,
            )
            val triggerInstant = prayerInstant.minusSeconds(cfg.reminderBeforeMinutes * 60L)
            if (triggerInstant.isAfter(now)) return candidate
        }
        return today.plusDays(1)
    }

    private fun buildPendingIntent(
        context: Context,
        requestCode: Int,
        prayerName: String,
        formattedTime: String,
        reminderBeforeMinutes: Int,
        ringtoneMode: RingtoneMode = RingtoneMode.DEFAULT_ALARM,
        customUri: String? = null,
        flags: Int,
    ): PendingIntent? {
        val intent = Intent(context, PrayerAlarmReceiver::class.java).apply {
            putExtra(EXTRA_PRAYER_NAME, prayerName)
            putExtra(EXTRA_PRAYER_TIME, formattedTime)
            putExtra(EXTRA_REMINDER_MINS, reminderBeforeMinutes)
            putExtra(EXTRA_RINGTONE_MODE, ringtoneMode.name)
            putExtra(EXTRA_CUSTOM_URI, customUri)
        }
        return PendingIntent.getBroadcast(context, requestCode, intent, flags)
    }

    internal fun showNotification(context: Context, intent: Intent) {
        val prayerName = intent.getStringExtra(EXTRA_PRAYER_NAME) ?: "নামাজের ওয়াক্ত"
        val prayerTime = intent.getStringExtra(EXTRA_PRAYER_TIME) ?: ""
        val reminderMins = intent.getIntExtra(EXTRA_REMINDER_MINS, 0)
        val ringtoneModeName = intent.getStringExtra(EXTRA_RINGTONE_MODE) ?: RingtoneMode.DEFAULT_ALARM.name
        val ringtoneMode = runCatching { RingtoneMode.valueOf(ringtoneModeName) }.getOrDefault(RingtoneMode.DEFAULT_ALARM)
        val customUri = intent.getStringExtra(EXTRA_CUSTOM_URI)
        RingtoneHelper.startPreview(context, ringtoneMode, customUri) {}

        val title = if (reminderMins > 0) {
            "$prayerName — আর ${toBanglaDigits(reminderMins)} মিনিট বাকি"
        } else {
            "$prayerName-এর ওয়াক্ত শুরু হয়েছে"
        }
        val body = if (prayerTime.isNotBlank()) "সময়: $prayerTime" else "নামাজের প্রস্তুতি নিন"

        val notificationId = (prayerName.hashCode() and 0x7FFF) + 1000

        val openAppIntent = PendingIntent.getActivity(
            context,
            notificationId,
            Intent(context, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val stopIntent = Intent(context, PrayerActionReceiver::class.java).apply {
            action = ACTION_STOP_ALARM
            putExtra(EXTRA_NOTIF_ID, notificationId)
        }
        val stopPendingIntent = PendingIntent.getBroadcast(
            context,
            notificationId * 10 + 1,
            stopIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val snoozeIntent = Intent(context, PrayerActionReceiver::class.java).apply {
            action = ACTION_SNOOZE_ALARM
            putExtra(EXTRA_NOTIF_ID, notificationId)
            putExtra(EXTRA_PRAYER_NAME, prayerName)
            putExtra(EXTRA_PRAYER_TIME, prayerTime)
            putExtra(EXTRA_RINGTONE_MODE, ringtoneModeName)
            putExtra(EXTRA_CUSTOM_URI, customUri)
        }
        val snoozePendingIntent = PendingIntent.getBroadcast(
            context,
            notificationId * 10 + 2,
            snoozeIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val notification = NotificationCompat.Builder(context, MuqimeApp.CHANNEL_PRAYER_ALERTS)
            .setSmallIcon(R.drawable.ic_notif_muqime)
            .setColor(0xFF123524.toInt())
            .setContentTitle(title)
            .setContentText(body)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setAutoCancel(true)
            .setContentIntent(openAppIntent)
            .setDeleteIntent(stopPendingIntent)
            .addAction(0, "বন্ধ করুন / Stop", stopPendingIntent)
            .addAction(0, "৫ মি পর / Snooze 5m", snoozePendingIntent)
            .build()

        val nm = context.getSystemService(NotificationManager::class.java) ?: return
        nm.notify(notificationId, notification)
    }

    internal fun scheduleSnooze(context: Context, intent: Intent) {
        val alarmManager = context.getSystemService(AlarmManager::class.java) ?: return
        val snoozeAtMillis = System.currentTimeMillis() + 5 * 60_000L
        val fireIntent = Intent(context, PrayerAlarmReceiver::class.java).apply {
            putExtra(EXTRA_PRAYER_NAME, intent.getStringExtra(EXTRA_PRAYER_NAME) ?: "নামাজ")
            putExtra(EXTRA_PRAYER_TIME, intent.getStringExtra(EXTRA_PRAYER_TIME) ?: "")
            putExtra(EXTRA_REMINDER_MINS, 0)
            putExtra(EXTRA_RINGTONE_MODE, intent.getStringExtra(EXTRA_RINGTONE_MODE) ?: RingtoneMode.DEFAULT_ALARM.name)
            putExtra(EXTRA_CUSTOM_URI, intent.getStringExtra(EXTRA_CUSTOM_URI))
        }
        val pending = PendingIntent.getBroadcast(
            context,
            9500 + ((intent.getIntExtra(EXTRA_NOTIF_ID, 0)) % 100),
            fireIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val canExact = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            alarmManager.canScheduleExactAlarms()
        } else {
            true
        }
        if (canExact) {
            alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, snoozeAtMillis, pending)
        } else {
            alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, snoozeAtMillis, pending)
        }
    }

    private const val ACTION_STOP_ALARM = "com.muqime.app.ACTION_STOP_ALARM"
    private const val ACTION_SNOOZE_ALARM = "com.muqime.app.ACTION_SNOOZE_ALARM"
    private const val EXTRA_NOTIF_ID = "extra_notif_id"
}

class PrayerActionReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        RingtoneHelper.stopPreview()
        val notifId = intent.getIntExtra("extra_notif_id", -1)
        if (notifId != -1) {
            context.getSystemService(NotificationManager::class.java)?.cancel(notifId)
        }
        if (intent.action == "com.muqime.app.ACTION_SNOOZE_ALARM") {
            PrayerAlarmScheduler.scheduleSnooze(context, intent)
        }
    }
}

class PrayerAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        PrayerAlarmScheduler.showNotification(context, intent)
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                PrayerTimesStore.rescheduleFromDisk(context.applicationContext)
            } finally {
                pendingResult.finish()
            }
        }
    }
}

class BootRescheduleReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                PrayerTimesStore.rescheduleFromDisk(context.applicationContext)
            } finally {
                pendingResult.finish()
            }
        }
    }
}
