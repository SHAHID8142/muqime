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

data class OngoingNotifPayload(
    val title: String,
    val summaryLine: String,
    val cityName: String,
    val countdownShort: String,
    val nextKeyName: String,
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
    internal const val EXTRA_SUMMARY = "extra_summary"
    internal const val EXTRA_CITY = "extra_city"
    internal const val EXTRA_COUNTDOWN = "extra_countdown"
    internal const val EXTRA_NEXT_KEY = "extra_next_key"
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

        val collapsedView = RemoteViews(context.packageName, R.layout.notif_prayer_collapsed).apply {
            setTextViewText(R.id.notif_collapsed_title, payload.title)
            setTextViewText(R.id.notif_collapsed_sub, payload.summaryLine)
        }

        val accentColor = ContextCompat.getColor(context, R.color.notif_accent)
        val expandedView = RemoteViews(context.packageName, R.layout.notif_prayer_expanded).apply {
            setTextViewText(R.id.notif_exp_title, payload.title)
            setTextViewText(R.id.notif_exp_countdown, payload.countdownShort)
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

            when (payload.nextKeyName) {
                PrayerKey.FAJR.name -> {
                    setTextColor(R.id.notif_fajr_label, accentColor)
                    setTextColor(R.id.notif_fajr_time, accentColor)
                }
                PrayerKey.DHUHR.name, PrayerKey.JUMMAH.name -> {
                    setTextColor(R.id.notif_dhuhr_label, accentColor)
                    setTextColor(R.id.notif_dhuhr_time, accentColor)
                }
                PrayerKey.ASR.name -> {
                    setTextColor(R.id.notif_asr_label, accentColor)
                    setTextColor(R.id.notif_asr_time, accentColor)
                }
                PrayerKey.MAGHRIB.name -> {
                    setTextColor(R.id.notif_maghrib_label, accentColor)
                    setTextColor(R.id.notif_maghrib_time, accentColor)
                }
                PrayerKey.ISHA.name -> {
                    setTextColor(R.id.notif_isha_label, accentColor)
                    setTextColor(R.id.notif_isha_time, accentColor)
                }
            }
        }

        return NotificationCompat.Builder(context, MuqimeApp.CHANNEL_ONGOING_PRAYER)
            .setSmallIcon(R.drawable.ic_notif_mosque)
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
        val countdown = formatLocalizedCountdown(snapshot.nextStartsAt, now, lang)
        val cityName = if (lang == AppLanguage.BN) city.nameBn else city.id.replaceFirstChar { it.uppercase() }

        val currentName = prayerDisplayName(snapshot.currentKey, lang)
        val title = if (lang == AppLanguage.BN) {
            "এখন $currentName · $nextName $nextTime"
        } else {
            "Now $currentName · $nextName $nextTime"
        }

        fun prayerTimeStr(key: PrayerKey): String {
            val inst = PrayerCalculator.resolveConfiguredInstant(
                key = key,
                baseInstant = schedule.baseInstantFor(key),
                config = configs[key] ?: PrayerAlarmConfig(),
                date = today,
                zoneId = zone,
            )
            return formatLocalizedClockOnly(inst, lang, zone)
        }

        return OngoingNotifPayload(
            title = title,
            summaryLine = "$countdown · $cityName",
            cityName = cityName,
            countdownShort = countdown,
            nextKeyName = snapshot.nextKey.name,
            fajrLabel = prayerDisplayName(PrayerKey.FAJR, lang),
            fajrTime = prayerTimeStr(PrayerKey.FAJR),
            dhuhrLabel = prayerDisplayName(PrayerKey.DHUHR, lang),
            dhuhrTime = prayerTimeStr(PrayerKey.DHUHR),
            asrLabel = prayerDisplayName(PrayerKey.ASR, lang),
            asrTime = prayerTimeStr(PrayerKey.ASR),
            maghribLabel = prayerDisplayName(PrayerKey.MAGHRIB, lang),
            maghribTime = prayerTimeStr(PrayerKey.MAGHRIB),
            ishaLabel = prayerDisplayName(PrayerKey.ISHA, lang),
            ishaTime = prayerTimeStr(PrayerKey.ISHA),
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
            runCatching { context.stopService(serviceIntent) }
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
            putExtra(EXTRA_SUMMARY, payload.summaryLine)
            putExtra(EXTRA_CITY, payload.cityName)
            putExtra(EXTRA_COUNTDOWN, payload.countdownShort)
            putExtra(EXTRA_NEXT_KEY, payload.nextKeyName)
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

        runCatching {
            ContextCompat.startForegroundService(context, serviceIntent)
        }.onFailure {
            val fallback = buildNotification(context, payload)
            nm.notify(ONGOING_NOTIFICATION_ID, fallback)
        }
    }

    private fun prayerDisplayName(key: PrayerKey, lang: AppLanguage): String = when (key) {
        PrayerKey.FAJR -> if (lang == AppLanguage.BN) "ফজর" else "Fajr"
        PrayerKey.DHUHR -> if (lang == AppLanguage.BN) "যোহর" else "Dhuhr"
        PrayerKey.ASR -> if (lang == AppLanguage.BN) "আসর" else "Asr"
        PrayerKey.MAGHRIB -> if (lang == AppLanguage.BN) "মাগরিব" else "Maghrib"
        PrayerKey.ISHA -> if (lang == AppLanguage.BN) "এশা" else "Isha"
        PrayerKey.JUMMAH -> if (lang == AppLanguage.BN) "জুমা" else "Jummah"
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
                summaryLine = summary,
                cityName = intent.getStringExtra(PersistentPrayerNotification.EXTRA_CITY).orEmpty(),
                countdownShort = intent.getStringExtra(PersistentPrayerNotification.EXTRA_COUNTDOWN).orEmpty(),
                nextKeyName = intent.getStringExtra(PersistentPrayerNotification.EXTRA_NEXT_KEY).orEmpty(),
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
                summaryLine = "নামাজের সময়সূচি",
                cityName = "",
                countdownShort = "",
                nextKeyName = "",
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
        return START_STICKY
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
