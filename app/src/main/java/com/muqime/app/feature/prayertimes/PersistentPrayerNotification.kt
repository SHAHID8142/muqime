package com.muqime.app.feature.prayertimes

import android.Manifest
import android.app.Notification
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import android.os.SystemClock
import android.widget.RemoteViews
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import androidx.core.content.ContextCompat
import com.muqime.app.MainActivity
import com.muqime.app.MuqimeApp
import com.muqime.app.R
import com.muqime.app.core.designsystem.AppLanguage
import com.muqime.app.core.model.CityPreset
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.ZoneId
import java.time.chrono.HijrahDate
import java.time.temporal.ChronoField

data class OngoingNotifPayload(
    val title: String,
    val eyebrow: String,
    val summaryLine: String,
    val cityName: String,
    val nextKeyName: String,
    val nextTriggerEpochMs: Long,
    val progressPercent: Int,
    val passedMask: Int,
    val fajrLabel: String,
    val fajrTime: String,
    val dhuhrLabel: String,
    val dhuhrTime: String,
    val asrLabel: String,
    val asrTime: String,
    val maghribLabel: String,
    val maghribTime: String,
    val ishaLabel: String,
    val ishaTime: String,
)

object PersistentPrayerNotification {
    const val ONGOING_NOTIFICATION_ID = 9001
    internal const val EXTRA_TITLE = "extra_title"
    internal const val EXTRA_EYEBROW = "extra_eyebrow"
    internal const val EXTRA_SUMMARY = "extra_summary"
    internal const val EXTRA_CITY = "extra_city"
    internal const val EXTRA_NEXT_KEY = "extra_next_key"
    internal const val EXTRA_NEXT_EPOCH_MS = "extra_next_epoch_ms"
    internal const val EXTRA_PROGRESS = "extra_progress"
    internal const val EXTRA_PASSED_MASK = "extra_passed_mask"
    internal const val EXTRA_FAJR_L = "extra_fajr_l"
    internal const val EXTRA_FAJR_T = "extra_fajr_t"
    internal const val EXTRA_DHUHR_L = "extra_dhuhr_l"
    internal const val EXTRA_DHUHR_T = "extra_dhuhr_t"
    internal const val EXTRA_ASR_L = "extra_asr_l"
    internal const val EXTRA_ASR_T = "extra_asr_t"
    internal const val EXTRA_MAGHRIB_L = "extra_maghrib_l"
    internal const val EXTRA_MAGHRIB_T = "extra_maghrib_t"
    internal const val EXTRA_ISHA_L = "extra_isha_l"
    internal const val EXTRA_ISHA_T = "extra_isha_t"

    fun buildNotification(
        context: Context,
        payload: OngoingNotifPayload,
    ): Notification {
        val openIntent = PendingIntent.getActivity(
            context,
            ONGOING_NOTIFICATION_ID,
            Intent(context, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val remainingMs = (payload.nextTriggerEpochMs - System.currentTimeMillis()).coerceAtLeast(0L)
        val chronoBase = SystemClock.elapsedRealtime() + remainingMs
        val waqtIconRes = iconForPrayerKeyName(payload.nextKeyName)
        val progress = payload.progressPercent.coerceIn(2, 100)

        val collapsedView = RemoteViews(context.packageName, R.layout.notif_prayer_collapsed).apply {
            setImageViewResource(R.id.notif_collapsed_icon, waqtIconRes)
            setTextViewText(R.id.notif_collapsed_title, payload.title)
            setTextViewText(R.id.notif_collapsed_sub, payload.summaryLine)
            setChronometerCountDown(R.id.notif_collapsed_chrono, true)
            setChronometer(R.id.notif_collapsed_chrono, chronoBase, null, true)
            setProgressBar(R.id.notif_collapsed_progress, 100, progress, false)
        }

        val dimColor = ContextCompat.getColor(context, R.color.notif_text_dim)
        val activeLabelColor = ContextCompat.getColor(context, R.color.notif_slot_active_label)
        val activeTimeColor = ContextCompat.getColor(context, R.color.notif_slot_active_time)

        val expandedView = RemoteViews(context.packageName, R.layout.notif_prayer_expanded).apply {
            setImageViewResource(R.id.notif_exp_icon, waqtIconRes)
            setTextViewText(R.id.notif_exp_eyebrow, payload.eyebrow)
            setTextViewText(R.id.notif_exp_title, payload.title)
            setChronometerCountDown(R.id.notif_exp_chrono, true)
            setChronometer(R.id.notif_exp_chrono, chronoBase, null, true)
            setProgressBar(R.id.notif_exp_progress, 100, progress, false)

            setTextViewText(R.id.notif_fajr_label, payload.fajrLabel)
            setTextViewText(R.id.notif_fajr_time, payload.fajrTime)
            setTextViewText(R.id.notif_dhuhr_label, payload.dhuhrLabel)
            setTextViewText(R.id.notif_dhuhr_time, payload.dhuhrTime)
            setTextViewText(R.id.notif_asr_label, payload.asrLabel)
            setTextViewText(R.id.notif_asr_time, payload.asrTime)
            setTextViewText(R.id.notif_maghrib_label, payload.maghribLabel)
            setTextViewText(R.id.notif_maghrib_time, payload.maghribTime)
            setTextViewText(R.id.notif_isha_label, payload.ishaLabel)
            setTextViewText(R.id.notif_isha_time, payload.ishaTime)

            data class SlotIds(
                val bit: Int,
                val keys: Set<String>,
                val containerId: Int,
                val labelId: Int,
                val timeId: Int,
            )

            val slots = listOf(
                SlotIds(0, setOf(PrayerKey.FAJR.name), R.id.notif_slot_fajr, R.id.notif_fajr_label, R.id.notif_fajr_time),
                SlotIds(1, setOf(PrayerKey.DHUHR.name, PrayerKey.JUMMAH.name), R.id.notif_slot_dhuhr, R.id.notif_dhuhr_label, R.id.notif_dhuhr_time),
                SlotIds(2, setOf(PrayerKey.ASR.name), R.id.notif_slot_asr, R.id.notif_asr_label, R.id.notif_asr_time),
                SlotIds(3, setOf(PrayerKey.MAGHRIB.name), R.id.notif_slot_maghrib, R.id.notif_maghrib_label, R.id.notif_maghrib_time),
                SlotIds(4, setOf(PrayerKey.ISHA.name), R.id.notif_slot_isha, R.id.notif_isha_label, R.id.notif_isha_time),
            )

            slots.forEach { slot ->
                val isNext = payload.nextKeyName in slot.keys
                val isPassed = (payload.passedMask and (1 shl slot.bit)) != 0
                if (isNext) {
                    setInt(slot.containerId, "setBackgroundResource", R.drawable.bg_notif_slot_active)
                    setTextColor(slot.labelId, activeLabelColor)
                    setTextColor(slot.timeId, activeTimeColor)
                } else if (isPassed) {
                    setTextColor(slot.labelId, dimColor)
                    setTextColor(slot.timeId, dimColor)
                }
            }
        }

        return NotificationCompat.Builder(context, MuqimeApp.CHANNEL_ONGOING_PRAYER)
            .setSmallIcon(R.drawable.ic_notif_muqime)
            .setColor(0xFF123524.toInt())
            .setSubText(payload.cityName)
            .setShowWhen(false)
            .setStyle(NotificationCompat.DecoratedCustomViewStyle())
            .setCustomContentView(collapsedView)
            .setCustomBigContentView(expandedView)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setSilent(true)
            .setForegroundServiceBehavior(NotificationCompat.FOREGROUND_SERVICE_IMMEDIATE)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setCategory(NotificationCompat.CATEGORY_STATUS)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setContentIntent(openIntent)
            .build()
    }

    fun formatPayload(
        city: CityPreset,
        method: CalcMethodId,
        madhab: AsrMadhabId,
        configs: Map<PrayerKey, PrayerAlarmConfig>,
        lang: AppLanguage,
        now: Instant = Instant.now(),
    ): OngoingNotifPayload {
        val zone = ZoneId.systemDefault()
        val today = now.atZone(zone).toLocalDate()
        val schedule = PrayerCalculator.computeDay(city, today, method, madhab)
        val snapshot = PrayerCalculator.resolveNextPrayer(city, now, method, madhab, configs)

        val nextName = prayerDisplayName(snapshot.nextKey, lang)
        val nextTime = formatLocalizedClockOnly(snapshot.nextStartsAt, lang, zone)
        val cityName = if (lang == AppLanguage.BN) city.nameBn else city.id.replaceFirstChar { it.uppercase() }
        val currentName = prayerDisplayName(snapshot.currentKey, lang)
        val hijriShort = formatHijriShort(today, lang)

        val title = if (lang == AppLanguage.BN) {
            "পরবর্তী $nextName · $nextTime"
        } else {
            "Next $nextName · $nextTime"
        }
        val eyebrow = if (lang == AppLanguage.BN) {
            "এখন $currentName · $hijriShort · $cityName"
        } else {
            "Now $currentName · $hijriShort · $cityName"
        }
        val summaryLine = if (lang == AppLanguage.BN) {
            "এখন $currentName · $hijriShort"
        } else {
            "Now $currentName · $hijriShort"
        }

        val orderedKeys = listOf(PrayerKey.FAJR, PrayerKey.DHUHR, PrayerKey.ASR, PrayerKey.MAGHRIB, PrayerKey.ISHA)
        var passedMask = 0
        val resolvedTimes = orderedKeys.mapIndexed { idx, key ->
            val inst = PrayerCalculator.resolveConfiguredInstant(
                key = key,
                baseInstant = schedule.baseInstantFor(key),
                config = configs[key] ?: PrayerAlarmConfig(),
                date = today,
                zoneId = zone,
            )
            if (inst.isBefore(now) && snapshot.nextKey != key) {
                passedMask = passedMask or (1 shl idx)
            }
            formatLocalizedClockOnly(inst, lang, zone)
        }

        return OngoingNotifPayload(
            title = title,
            eyebrow = eyebrow,
            summaryLine = summaryLine,
            cityName = cityName,
            nextKeyName = snapshot.nextKey.name,
            nextTriggerEpochMs = snapshot.nextStartsAt.toEpochMilli(),
            progressPercent = (snapshot.progress * 100f).toInt().coerceIn(2, 100),
            passedMask = passedMask,
            fajrLabel = prayerDisplayName(PrayerKey.FAJR, lang),
            fajrTime = resolvedTimes[0],
            dhuhrLabel = prayerDisplayName(PrayerKey.DHUHR, lang),
            dhuhrTime = resolvedTimes[1],
            asrLabel = prayerDisplayName(PrayerKey.ASR, lang),
            asrTime = resolvedTimes[2],
            maghribLabel = prayerDisplayName(PrayerKey.MAGHRIB, lang),
            maghribTime = resolvedTimes[3],
            ishaLabel = prayerDisplayName(PrayerKey.ISHA, lang),
            ishaTime = resolvedTimes[4],
        )
    }

    fun updateOrCancel(
        context: Context,
        enabled: Boolean,
        city: CityPreset,
        method: CalcMethodId,
        madhab: AsrMadhabId,
        configs: Map<PrayerKey, PrayerAlarmConfig>,
        lang: AppLanguage,
        now: Instant = Instant.now(),
    ) {
        val nm = context.getSystemService(NotificationManager::class.java) ?: return
        val serviceIntent = Intent(context, OngoingPrayerService::class.java)
        if (!enabled) {
            try {
                context.stopService(serviceIntent)
            } catch (_: Throwable) {
                // Ignore if service was not running.
            }
            nm.cancel(ONGOING_NOTIFICATION_ID)
            return
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS,
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) return
        }

        val payload = formatPayload(city, method, madhab, configs, lang, now)
        serviceIntent.apply {
            putExtra(EXTRA_TITLE, payload.title)
            putExtra(EXTRA_EYEBROW, payload.eyebrow)
            putExtra(EXTRA_SUMMARY, payload.summaryLine)
            putExtra(EXTRA_CITY, payload.cityName)
            putExtra(EXTRA_NEXT_KEY, payload.nextKeyName)
            putExtra(EXTRA_NEXT_EPOCH_MS, payload.nextTriggerEpochMs)
            putExtra(EXTRA_PROGRESS, payload.progressPercent)
            putExtra(EXTRA_PASSED_MASK, payload.passedMask)
            putExtra(EXTRA_FAJR_L, payload.fajrLabel)
            putExtra(EXTRA_FAJR_T, payload.fajrTime)
            putExtra(EXTRA_DHUHR_L, payload.dhuhrLabel)
            putExtra(EXTRA_DHUHR_T, payload.dhuhrTime)
            putExtra(EXTRA_ASR_L, payload.asrLabel)
            putExtra(EXTRA_ASR_T, payload.asrTime)
            putExtra(EXTRA_MAGHRIB_L, payload.maghribLabel)
            putExtra(EXTRA_MAGHRIB_T, payload.maghribTime)
            putExtra(EXTRA_ISHA_L, payload.ishaLabel)
            putExtra(EXTRA_ISHA_T, payload.ishaTime)
        }

        try {
            ContextCompat.startForegroundService(context, serviceIntent)
        } catch (_: Throwable) {
            val fallback = buildNotification(context, payload)
            nm.notify(ONGOING_NOTIFICATION_ID, fallback)
        }
    }

    private fun iconForPrayerKeyName(keyName: String): Int = when (keyName) {
        PrayerKey.FAJR.name -> R.drawable.fajr_dawn_clay
        PrayerKey.DHUHR.name, PrayerKey.JUMMAH.name -> R.drawable.dhuhr_sun_clay
        PrayerKey.ASR.name -> R.drawable.asr_afternoon_clay
        PrayerKey.MAGHRIB.name -> R.drawable.maghrib_sunset_clay
        PrayerKey.ISHA.name -> R.drawable.isha_night_clay
        else -> R.drawable.prayer_hero_clay
    }

    private fun prayerDisplayName(key: PrayerKey, lang: AppLanguage): String = when (key) {
        PrayerKey.FAJR -> if (lang == AppLanguage.BN) "ফজর" else "Fajr"
        PrayerKey.DHUHR -> if (lang == AppLanguage.BN) "যোহর" else "Dhuhr"
        PrayerKey.ASR -> if (lang == AppLanguage.BN) "আসর" else "Asr"
        PrayerKey.MAGHRIB -> if (lang == AppLanguage.BN) "মাগরিব" else "Maghrib"
        PrayerKey.ISHA -> if (lang == AppLanguage.BN) "এশা" else "Isha"
        PrayerKey.JUMMAH -> if (lang == AppLanguage.BN) "জুমা" else "Jummah"
    }

    private val hijriMonthsBn = listOf(
        "মুহররম", "সফর", "রবিউল আউয়াল", "রবিউস সানি", "জুমাদাল উলা", "জুমাদাস সানি",
        "রজব", "শাবান", "রমজান", "শাওয়াল", "জিলকদ", "জিলহজ",
    )
    private val hijriMonthsEn = listOf(
        "Muharram", "Safar", "Rabi' I", "Rabi' II", "Jumada I", "Jumada II",
        "Rajab", "Sha'ban", "Ramadan", "Shawwal", "Dhu al-Qi'dah", "Dhu al-Hijjah",
    )
    private val bnDigits = charArrayOf('০', '১', '২', '৩', '৪', '৫', '৬', '৭', '৮', '৯')

    private fun formatHijriShort(localDate: java.time.LocalDate, lang: AppLanguage): String {
        val hijri = HijrahDate.from(localDate)
        val day = hijri.get(ChronoField.DAY_OF_MONTH)
        val monthIdx = (hijri.get(ChronoField.MONTH_OF_YEAR) - 1).coerceIn(0, 11)
        return if (lang == AppLanguage.BN) {
            val dBn = day.toString().map { ch -> if (ch in '0'..'9') bnDigits[ch - '0'] else ch }.joinToString("")
            "$dBn ${hijriMonthsBn[monthIdx]}"
        } else {
            "$day ${hijriMonthsEn[monthIdx]}"
        }
    }
}

class OngoingPrayerService : Service() {
    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val title = intent?.getStringExtra(PersistentPrayerNotification.EXTRA_TITLE)
        val summary = intent?.getStringExtra(PersistentPrayerNotification.EXTRA_SUMMARY)
        if (title != null && summary != null) {
            val payload = OngoingNotifPayload(
                title = title,
                eyebrow = intent.getStringExtra(PersistentPrayerNotification.EXTRA_EYEBROW).orEmpty(),
                summaryLine = summary,
                cityName = intent.getStringExtra(PersistentPrayerNotification.EXTRA_CITY).orEmpty(),
                nextKeyName = intent.getStringExtra(PersistentPrayerNotification.EXTRA_NEXT_KEY).orEmpty(),
                nextTriggerEpochMs = intent.getLongExtra(
                    PersistentPrayerNotification.EXTRA_NEXT_EPOCH_MS,
                    System.currentTimeMillis(),
                ),
                progressPercent = intent.getIntExtra(PersistentPrayerNotification.EXTRA_PROGRESS, 30),
                passedMask = intent.getIntExtra(PersistentPrayerNotification.EXTRA_PASSED_MASK, 0),
                fajrLabel = intent.getStringExtra(PersistentPrayerNotification.EXTRA_FAJR_L).orEmpty(),
                fajrTime = intent.getStringExtra(PersistentPrayerNotification.EXTRA_FAJR_T).orEmpty(),
                dhuhrLabel = intent.getStringExtra(PersistentPrayerNotification.EXTRA_DHUHR_L).orEmpty(),
                dhuhrTime = intent.getStringExtra(PersistentPrayerNotification.EXTRA_DHUHR_T).orEmpty(),
                asrLabel = intent.getStringExtra(PersistentPrayerNotification.EXTRA_ASR_L).orEmpty(),
                asrTime = intent.getStringExtra(PersistentPrayerNotification.EXTRA_ASR_T).orEmpty(),
                maghribLabel = intent.getStringExtra(PersistentPrayerNotification.EXTRA_MAGHRIB_L).orEmpty(),
                maghribTime = intent.getStringExtra(PersistentPrayerNotification.EXTRA_MAGHRIB_T).orEmpty(),
                ishaLabel = intent.getStringExtra(PersistentPrayerNotification.EXTRA_ISHA_L).orEmpty(),
                ishaTime = intent.getStringExtra(PersistentPrayerNotification.EXTRA_ISHA_T).orEmpty(),
            )
            startPinned(payload)
        } else {
            val fallback = OngoingNotifPayload(
                title = "MUQIME",
                eyebrow = "নামাজের সময়সূচি",
                summaryLine = "নামাজের সময়সূচি",
                cityName = "",
                nextKeyName = "",
                nextTriggerEpochMs = System.currentTimeMillis(),
                progressPercent = 25,
                passedMask = 0,
                fajrLabel = "ফজর", fajrTime = "--:--",
                dhuhrLabel = "যোহর", dhuhrTime = "--:--",
                asrLabel = "আসর", asrTime = "--:--",
                maghribLabel = "মাগরিব", maghribTime = "--:--",
                ishaLabel = "এশা", ishaTime = "--:--",
            )
            startPinned(fallback)
            CoroutineScope(Dispatchers.IO).launch {
                PrayerTimesStore.rescheduleFromDisk(applicationContext)
            }
        }
        return START_NOT_STICKY
    }

    override fun onDestroy() {
        ServiceCompat.stopForeground(this, ServiceCompat.STOP_FOREGROUND_REMOVE)
        getSystemService(NotificationManager::class.java)?.cancel(
            PersistentPrayerNotification.ONGOING_NOTIFICATION_ID,
        )
        super.onDestroy()
    }

    private fun startPinned(payload: OngoingNotifPayload) {
        val notification = PersistentPrayerNotification.buildNotification(this, payload)
        val type = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
        } else {
            0
        }
        ServiceCompat.startForeground(
            this,
            PersistentPrayerNotification.ONGOING_NOTIFICATION_ID,
            notification,
            type,
        )
    }
}
