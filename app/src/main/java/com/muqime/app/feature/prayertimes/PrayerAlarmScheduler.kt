package com.muqime.app.feature.prayertimes

import android.app.AlarmManager
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import android.widget.RemoteViews
import androidx.annotation.DrawableRes
import androidx.core.app.NotificationCompat
import com.muqime.app.MainActivity
import com.muqime.app.MuqimeApp
import com.muqime.app.R
import com.muqime.app.core.designsystem.AppLanguage
import com.muqime.app.core.model.CityPreset
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

internal data class AlarmNotificationContent(
    @DrawableRes val iconRes: Int,
    val eyebrow: String,
    val heroTitle: String,
    val heroSubtitle: String,
    val collapsedSubtitle: String,
    val statusBadge: String,
    val stopLabel: String,
    val snoozeLabel: String,
    val accessibilityTitle: String,
    val accessibilityBody: String,
)

object PrayerAlarmScheduler {
    internal const val EXTRA_PRAYER_KEY = "extra_prayer_key"
    internal const val EXTRA_PRAYER_NAME = "extra_prayer_name"
    internal const val EXTRA_PRAYER_TIME = "extra_prayer_time"
    internal const val EXTRA_REMINDER_MINS = "extra_reminder_mins"
    internal const val EXTRA_RINGTONE_MODE = "extra_ringtone_mode"
    internal const val EXTRA_CUSTOM_URI = "extra_custom_uri"
    internal const val EXTRA_LANG = "extra_lang"
    internal const val EXTRA_IS_SNOOZED = "extra_is_snoozed"

    fun rescheduleAll(
        context: Context,
        city: CityPreset,
        method: CalcMethodId,
        madhab: AsrMadhabId,
        configs: Map<PrayerKey, PrayerAlarmConfig>,
        lang: AppLanguage = AppLanguage.BN,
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
                prayerKey = key,
                prayerName = localizedPrayerTitle(key, lang),
                formattedTime = "",
                reminderBeforeMinutes = cfg.reminderBeforeMinutes,
                lang = lang,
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
                prayerKey = key,
                prayerName = localizedPrayerTitle(key, lang),
                formattedTime = formatLocalizedTime(prayerInstant, lang, zoneId),
                reminderBeforeMinutes = cfg.reminderBeforeMinutes,
                ringtoneMode = cfg.ringtoneMode,
                customUri = cfg.customRingtoneUri,
                lang = lang,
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
        prayerKey: PrayerKey,
        prayerName: String,
        formattedTime: String,
        reminderBeforeMinutes: Int,
        ringtoneMode: RingtoneMode = RingtoneMode.DEFAULT_ALARM,
        customUri: String? = null,
        lang: AppLanguage = AppLanguage.BN,
        isSnoozed: Boolean = false,
        flags: Int,
    ): PendingIntent? {
        val intent = Intent(context, PrayerAlarmReceiver::class.java).apply {
            putExtra(EXTRA_PRAYER_KEY, prayerKey.name)
            putExtra(EXTRA_PRAYER_NAME, prayerName)
            putExtra(EXTRA_PRAYER_TIME, formattedTime)
            putExtra(EXTRA_REMINDER_MINS, reminderBeforeMinutes)
            putExtra(EXTRA_RINGTONE_MODE, ringtoneMode.name)
            putExtra(EXTRA_CUSTOM_URI, customUri)
            putExtra(EXTRA_LANG, lang.name)
            putExtra(EXTRA_IS_SNOOZED, isSnoozed)
        }
        return PendingIntent.getBroadcast(context, requestCode, intent, flags)
    }

    internal fun formatAlarmNotificationContent(
        prayerKey: PrayerKey?,
        prayerName: String,
        prayerTime: String,
        reminderMins: Int,
        isSnoozed: Boolean,
        lang: AppLanguage,
    ): AlarmNotificationContent {
        val resolvedKey = prayerKey ?: inferPrayerKey(prayerName)
        val iconRes = iconForPrayerKey(resolvedKey)
        val isBn = lang == AppLanguage.BN
        val cleanName = prayerName.ifBlank {
            resolvedKey?.let { localizedPrayerTitle(it, lang) } ?: if (isBn) "নামাজ" else "Prayer"
        }
        val heroTitle = if (prayerTime.isNotBlank()) "$cleanName · $prayerTime" else cleanName

        val eyebrow = when {
            isSnoozed -> if (isBn) "স্নুজ রিমাইন্ডার · নামাজের ওয়াক্ত" else "Snooze Reminder · Prayer Time"
            reminderMins > 0 -> if (isBn) {
                "নামাজের প্রস্তুতি · আর ${toBanglaDigits(reminderMins)} মিনিট বাকি"
            } else {
                "Get Ready · $reminderMins min remaining"
            }
            else -> if (isBn) "$cleanName-এর ওয়াক্ত শুরু হয়েছে" else "$cleanName Time Has Begun"
        }

        val heroSubtitle = when {
            reminderMins > 0 -> if (isBn) "ওযু ও নামাজের প্রস্তুতি নিন" else "Prepare for Wudu and Salah"
            else -> if (isBn) "নামাজের প্রস্তুতি নিন · অ্যালার্ম চলছে" else "Time to pray · Alarm ringing"
        }

        val collapsedSubtitle = when {
            isSnoozed -> if (isBn) "স্নুজ অ্যালার্ম · নামাজের ওয়াক্ত" else "Snoozed alarm · Prayer time"
            reminderMins > 0 -> if (isBn) {
                "আর ${toBanglaDigits(reminderMins)} মিনিট বাকি"
            } else {
                "$reminderMins min left"
            }
            else -> if (isBn) "ওয়াক্ত শুরু হয়েছে" else "Prayer time started"
        }

        val statusBadge = when {
            isSnoozed -> if (isBn) "স্নুজ" else "Snooze"
            reminderMins > 0 -> if (isBn) "${toBanglaDigits(reminderMins)} মি" else "${reminderMins}m"
            else -> if (isBn) "ওয়াক্ত" else "Now"
        }

        val stopLabel = if (isBn) "বন্ধ করুন" else "Stop"
        val snoozeLabel = if (isBn) "৫ মি পর" else "Snooze 5m"

        return AlarmNotificationContent(
            iconRes = iconRes,
            eyebrow = eyebrow,
            heroTitle = heroTitle,
            heroSubtitle = heroSubtitle,
            collapsedSubtitle = collapsedSubtitle,
            statusBadge = statusBadge,
            stopLabel = stopLabel,
            snoozeLabel = snoozeLabel,
            accessibilityTitle = eyebrow,
            accessibilityBody = if (prayerTime.isNotBlank()) {
                if (isBn) "সময়: $prayerTime" else "Time: $prayerTime"
            } else {
                heroSubtitle
            },
        )
    }

    internal fun showNotification(context: Context, intent: Intent) {
        val prayerKeyRaw = intent.getStringExtra(EXTRA_PRAYER_KEY)
        val prayerKey = prayerKeyRaw?.let { runCatching { PrayerKey.valueOf(it) }.getOrNull() }
        val prayerName = intent.getStringExtra(EXTRA_PRAYER_NAME) ?: "নামাজের ওয়াক্ত"
        val prayerTime = intent.getStringExtra(EXTRA_PRAYER_TIME) ?: ""
        val reminderMins = intent.getIntExtra(EXTRA_REMINDER_MINS, 0)
        val isSnoozed = intent.getBooleanExtra(EXTRA_IS_SNOOZED, false)
        val langRaw = intent.getStringExtra(EXTRA_LANG)
        val lang = langRaw?.let { runCatching { AppLanguage.valueOf(it) }.getOrNull() } ?: AppLanguage.BN

        val ringtoneModeName = intent.getStringExtra(EXTRA_RINGTONE_MODE) ?: RingtoneMode.DEFAULT_ALARM.name
        val ringtoneMode = runCatching { RingtoneMode.valueOf(ringtoneModeName) }.getOrDefault(RingtoneMode.DEFAULT_ALARM)
        val customUri = intent.getStringExtra(EXTRA_CUSTOM_URI)
        if (ringtoneMode != RingtoneMode.SILENT) {
            RingtoneHelper.startPreview(context, ringtoneMode, customUri) {}
        }

        val content = formatAlarmNotificationContent(
            prayerKey = prayerKey,
            prayerName = prayerName,
            prayerTime = prayerTime,
            reminderMins = reminderMins,
            isSnoozed = isSnoozed,
            lang = lang,
        )

        val notificationId = ((prayerKey?.name ?: prayerName).hashCode() and 0x7FFF) + 1000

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
            putExtra(EXTRA_PRAYER_KEY, (prayerKey ?: inferPrayerKey(prayerName))?.name)
            putExtra(EXTRA_PRAYER_NAME, prayerName)
            putExtra(EXTRA_PRAYER_TIME, prayerTime)
            putExtra(EXTRA_RINGTONE_MODE, ringtoneModeName)
            putExtra(EXTRA_CUSTOM_URI, customUri)
            putExtra(EXTRA_LANG, lang.name)
        }
        val snoozePendingIntent = PendingIntent.getBroadcast(
            context,
            notificationId * 10 + 2,
            snoozeIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val collapsedView = RemoteViews(context.packageName, R.layout.notif_alarm_collapsed).apply {
            setImageViewResource(R.id.notif_alarm_col_icon, content.iconRes)
            setTextViewText(R.id.notif_alarm_col_title, content.heroTitle)
            setTextViewText(R.id.notif_alarm_col_sub, content.collapsedSubtitle)
            setTextViewText(R.id.txt_alarm_col_stop, content.stopLabel)
            setContentDescription(R.id.btn_alarm_col_stop, content.stopLabel)
            setOnClickPendingIntent(R.id.btn_alarm_col_stop, stopPendingIntent)
        }

        val headsUpView = RemoteViews(context.packageName, R.layout.notif_alarm_heads_up).apply {
            setImageViewResource(R.id.notif_alarm_hu_icon, content.iconRes)
            setTextViewText(R.id.notif_alarm_hu_title, content.heroTitle)
            setTextViewText(R.id.notif_alarm_hu_sub, content.eyebrow)
            setTextViewText(R.id.txt_alarm_hu_snooze, content.snoozeLabel)
            setTextViewText(R.id.txt_alarm_hu_stop, content.stopLabel)
            setContentDescription(R.id.btn_alarm_hu_snooze, content.snoozeLabel)
            setContentDescription(R.id.btn_alarm_hu_stop, content.stopLabel)
            setOnClickPendingIntent(R.id.btn_alarm_hu_snooze, snoozePendingIntent)
            setOnClickPendingIntent(R.id.btn_alarm_hu_stop, stopPendingIntent)
        }

        val expandedView = RemoteViews(context.packageName, R.layout.notif_alarm_expanded).apply {
            setImageViewResource(R.id.notif_alarm_exp_icon, content.iconRes)
            setTextViewText(R.id.notif_alarm_exp_eyebrow, content.eyebrow)
            setTextViewText(R.id.notif_alarm_exp_title, content.heroTitle)
            setTextViewText(R.id.txt_alarm_snooze, content.snoozeLabel)
            setTextViewText(R.id.txt_alarm_stop, content.stopLabel)
            setContentDescription(R.id.btn_alarm_snooze, content.snoozeLabel)
            setContentDescription(R.id.btn_alarm_stop, content.stopLabel)
            setOnClickPendingIntent(R.id.btn_alarm_snooze, snoozePendingIntent)
            setOnClickPendingIntent(R.id.btn_alarm_stop, stopPendingIntent)
        }

        val notification = NotificationCompat.Builder(context, MuqimeApp.CHANNEL_PRAYER_ALERTS)
            .setSmallIcon(R.drawable.ic_notif_muqime)
            .setColor(0xFF123524.toInt())
            .setContentTitle(content.accessibilityTitle)
            .setContentText(content.accessibilityBody)
            .setStyle(NotificationCompat.DecoratedCustomViewStyle())
            .setCustomContentView(collapsedView)
            .setCustomBigContentView(expandedView)
            .setCustomHeadsUpContentView(headsUpView)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setAutoCancel(true)
            .setContentIntent(openAppIntent)
            .setDeleteIntent(stopPendingIntent)
            .build()

        val nm = context.getSystemService(NotificationManager::class.java) ?: return
        nm.notify(notificationId, notification)
    }

    internal fun scheduleSnooze(context: Context, intent: Intent) {
        val alarmManager = context.getSystemService(AlarmManager::class.java) ?: return
        val snoozeAtMillis = System.currentTimeMillis() + 5 * 60_000L
        val fireIntent = Intent(context, PrayerAlarmReceiver::class.java).apply {
            putExtra(EXTRA_PRAYER_KEY, intent.getStringExtra(EXTRA_PRAYER_KEY))
            putExtra(EXTRA_PRAYER_NAME, intent.getStringExtra(EXTRA_PRAYER_NAME) ?: "নামাজ")
            putExtra(EXTRA_PRAYER_TIME, intent.getStringExtra(EXTRA_PRAYER_TIME) ?: "")
            putExtra(EXTRA_REMINDER_MINS, 0)
            putExtra(EXTRA_RINGTONE_MODE, intent.getStringExtra(EXTRA_RINGTONE_MODE) ?: RingtoneMode.DEFAULT_ALARM.name)
            putExtra(EXTRA_CUSTOM_URI, intent.getStringExtra(EXTRA_CUSTOM_URI))
            putExtra(EXTRA_LANG, intent.getStringExtra(EXTRA_LANG) ?: AppLanguage.BN.name)
            putExtra(EXTRA_IS_SNOOZED, true)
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

    private fun localizedPrayerTitle(key: PrayerKey, lang: AppLanguage): String = when (lang) {
        AppLanguage.BN -> if (key == PrayerKey.JUMMAH) "জুমার নামাজ" else key.titleBn
        AppLanguage.EN -> when (key) {
            PrayerKey.FAJR -> "Fajr"
            PrayerKey.DHUHR -> "Dhuhr"
            PrayerKey.ASR -> "Asr"
            PrayerKey.MAGHRIB -> "Maghrib"
            PrayerKey.ISHA -> "Isha"
            PrayerKey.JUMMAH -> "Jummah"
        }
    }

    internal fun inferPrayerKey(prayerName: String): PrayerKey? {
        val n = prayerName.lowercase()
        return when {
            "ফজর" in n || "fajr" in n -> PrayerKey.FAJR
            "জুম" in n || "jummah" in n || "jumu" in n -> PrayerKey.JUMMAH
            "যোহর" in n || "dhuhr" in n -> PrayerKey.DHUHR
            "আসর" in n || "asr" in n -> PrayerKey.ASR
            "মাগরিব" in n || "maghrib" in n -> PrayerKey.MAGHRIB
            "এশা" in n || "isha" in n -> PrayerKey.ISHA
            else -> null
        }
    }

    @DrawableRes
    internal fun iconForPrayerKey(key: PrayerKey?): Int = when (key) {
        PrayerKey.FAJR -> R.drawable.fajr_dawn_clay
        PrayerKey.DHUHR -> R.drawable.dhuhr_sun_clay
        PrayerKey.ASR -> R.drawable.asr_afternoon_clay
        PrayerKey.MAGHRIB -> R.drawable.maghrib_sunset_clay
        PrayerKey.ISHA -> R.drawable.isha_night_clay
        PrayerKey.JUMMAH -> R.drawable.jummah_minbar_clay
        null -> R.drawable.prayer_hero_clay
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
