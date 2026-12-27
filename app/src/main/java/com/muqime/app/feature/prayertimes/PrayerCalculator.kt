package com.muqime.app.feature.prayertimes

import com.batoulapps.adhan.Coordinates
import com.batoulapps.adhan.PrayerTimes
import com.batoulapps.adhan.data.DateComponents
import com.muqime.app.core.model.CityPreset
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZonedDateTime

data class DailyPrayerSchedule(
    val fajr: Instant,
    val sunrise: Instant,
    val dhuhr: Instant,
    val asr: Instant,
    val maghrib: Instant,
    val isha: Instant,
) {
    fun baseInstantFor(key: PrayerKey): Instant = when (key) {
        PrayerKey.FAJR -> fajr
        PrayerKey.DHUHR, PrayerKey.JUMMAH -> dhuhr
        PrayerKey.ASR -> asr
        PrayerKey.MAGHRIB -> maghrib
        PrayerKey.ISHA -> isha
    }
}

data class NextPrayerSnapshot(
    val currentKey: PrayerKey,
    val currentEndsAt: Instant,
    val nextKey: PrayerKey,
    val nextStartsAt: Instant,
    val progress: Float,
)

object PrayerCalculator {
    fun computeDay(
        city: CityPreset,
        date: LocalDate,
        method: CalcMethodId,
        madhab: AsrMadhabId,
    ): DailyPrayerSchedule {
        val coords = Coordinates(city.latitude, city.longitude)
        val dateComponents = DateComponents(date.year, date.monthValue, date.dayOfMonth)
        val params = method.toAdhanMethod().parameters.apply {
            this.madhab = madhab.toAdhanMadhab()
        }
        val pt = PrayerTimes(coords, dateComponents, params)
        return DailyPrayerSchedule(
            fajr = pt.fajr.toInstant(),
            sunrise = pt.sunrise.toInstant(),
            dhuhr = pt.dhuhr.toInstant(),
            asr = pt.asr.toInstant(),
            maghrib = pt.maghrib.toInstant(),
            isha = pt.isha.toInstant(),
        )
    }

    fun resolveConfiguredInstant(
        key: PrayerKey,
        baseInstant: Instant,
        config: PrayerAlarmConfig,
        date: LocalDate,
        zoneId: ZoneId = ZoneId.systemDefault(),
    ): Instant {
        return if (config.timeMode == TimeMode.MANUAL) {
            ZonedDateTime.of(
                date.year,
                date.monthValue,
                date.dayOfMonth,
                config.manualHour24.coerceIn(0, 23),
                config.manualMinute.coerceIn(0, 59),
                0,
                0,
                zoneId,
            ).toInstant()
        } else {
            baseInstant.plusSeconds(config.offsetMinutes * 60L)
        }
    }

    fun resolveNextPrayer(
        city: CityPreset,
        now: Instant,
        method: CalcMethodId,
        madhab: AsrMadhabId,
        configs: Map<PrayerKey, PrayerAlarmConfig>,
        zoneId: ZoneId = ZoneId.systemDefault(),
    ): NextPrayerSnapshot {
        val today = now.atZone(zoneId).toLocalDate()
        val todaySchedule = computeDay(city, today, method, madhab)
        val ordered = listOf(
            PrayerKey.FAJR,
            PrayerKey.DHUHR,
            PrayerKey.ASR,
            PrayerKey.MAGHRIB,
            PrayerKey.ISHA,
        )

        val resolvedToday = ordered.map { key ->
            val cfg = configs[key] ?: PrayerAlarmConfig()
            key to resolveConfiguredInstant(key, todaySchedule.baseInstantFor(key), cfg, today, zoneId)
        }

        for (idx in resolvedToday.indices) {
            val (nextKey, nextTime) = resolvedToday[idx]
            if (nextTime.isAfter(now)) {
                val (prevKey, prevTime) = if (idx > 0) {
                    resolvedToday[idx - 1]
                } else {
                    val yesterday = today.minusDays(1)
                    val ySchedule = computeDay(city, yesterday, method, madhab)
                    val yIshaCfg = configs[PrayerKey.ISHA] ?: PrayerAlarmConfig()
                    PrayerKey.ISHA to resolveConfiguredInstant(
                        PrayerKey.ISHA,
                        ySchedule.isha,
                        yIshaCfg,
                        yesterday,
                        zoneId,
                    )
                }
                val totalMs = Duration.between(prevTime, nextTime).toMillis().coerceAtLeast(1L)
                val elapsedMs = Duration.between(prevTime, now).toMillis().coerceIn(0L, totalMs)
                return NextPrayerSnapshot(
                    currentKey = prevKey,
                    currentEndsAt = nextTime,
                    nextKey = nextKey,
                    nextStartsAt = nextTime,
                    progress = (elapsedMs.toFloat() / totalMs.toFloat()).coerceIn(0f, 1f),
                )
            }
        }

        // After Isha -> next is tomorrow's Fajr
        val tomorrow = today.plusDays(1)
        val tSchedule = computeDay(city, tomorrow, method, madhab)
        val fajrCfg = configs[PrayerKey.FAJR] ?: PrayerAlarmConfig()
        val nextFajr = resolveConfiguredInstant(PrayerKey.FAJR, tSchedule.fajr, fajrCfg, tomorrow, zoneId)
        val ishaToday = resolvedToday.last().second
        val totalMs = Duration.between(ishaToday, nextFajr).toMillis().coerceAtLeast(1L)
        val elapsedMs = Duration.between(ishaToday, now).toMillis().coerceIn(0L, totalMs)
        return NextPrayerSnapshot(
            currentKey = PrayerKey.ISHA,
            currentEndsAt = nextFajr,
            nextKey = PrayerKey.FAJR,
            nextStartsAt = nextFajr,
            progress = (elapsedMs.toFloat() / totalMs.toFloat()).coerceIn(0f, 1f),
        )
    }
}
