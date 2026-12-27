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

object PersistentPrayerNotification {
    const val ONGOING_NOTIFICATION_ID = 9001
    internal const val EXTRA_TITLE = "extra_title"
    internal const val EXTRA_SUMMARY = "extra_summary"
    internal const val EXTRA_EXPANDED = "extra_expanded"

    fun buildNotification(
        context: Context,
        title: String,
        summaryLine: String,
        expanded: String,
    ): Notification {
        val openIntent = PendingIntent.getActivity(
            context,
            ONGOING_NOTIFICATION_ID,
            Intent(context, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        return NotificationCompat.Builder(context, MuqimeApp.CHANNEL_ONGOING_PRAYER)
            .setSmallIcon(R.drawable.prayer_hero_clay)
            .setContentTitle(title)
            .setContentText(summaryLine)
            .setStyle(NotificationCompat.BigTextStyle().bigText(expanded))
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

    fun formatContent(
        city: CityPreset,
        method: CalcMethodId,
        madhab: AsrMadhabId,
        configs: Map<PrayerKey, PrayerAlarmConfig>,
        lang: AppLanguage,
        now: Instant = Instant.now(),
    ): Triple<String, String, String> {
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

        val summaryLine = "$countdown · $cityName"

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

        val fajrT = prayerTimeStr(PrayerKey.FAJR)
        val dhuhrT = prayerTimeStr(PrayerKey.DHUHR)
        val asrT = prayerTimeStr(PrayerKey.ASR)
        val maghribT = prayerTimeStr(PrayerKey.MAGHRIB)
        val ishaT = prayerTimeStr(PrayerKey.ISHA)

        val expanded = if (lang == AppLanguage.BN) {
            "$summaryLine\nফজর $fajrT · যোহর $dhuhrT · আসর $asrT\nমাগরিব $maghribT · এশা $ishaT"
        } else {
            "$summaryLine\nFajr $fajrT · Dhuhr $dhuhrT · Asr $asrT\nMaghrib $maghribT · Isha $ishaT"
        }

        return Triple(title, summaryLine, expanded)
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

        val (title, summaryLine, expanded) = formatContent(city, method, madhab, configs, lang, now)
        serviceIntent.putExtra(EXTRA_TITLE, title)
        serviceIntent.putExtra(EXTRA_SUMMARY, summaryLine)
        serviceIntent.putExtra(EXTRA_EXPANDED, expanded)

        runCatching {
            ContextCompat.startForegroundService(context, serviceIntent)
        }.onFailure {
            val fallback = buildNotification(context, title, summaryLine, expanded)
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
        val expanded = intent?.getStringExtra(PersistentPrayerNotification.EXTRA_EXPANDED)

        if (title != null && summary != null && expanded != null) {
            startPinned(title, summary, expanded)
        } else {
            // System restarted sticky service: post fallback immediately then refresh from disk
            startPinned("MUQIME", "নামাজের সময়সূচি", "নামাজের সময়সূচি")
            CoroutineScope(Dispatchers.IO).launch {
                PrayerTimesStore.rescheduleFromDisk(applicationContext)
            }
        }
        return START_STICKY
    }

    private fun startPinned(title: String, summary: String, expanded: String) {
        val notification = PersistentPrayerNotification.buildNotification(
            context = this,
            title = title,
            summaryLine = summary,
            expanded = expanded,
        )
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
