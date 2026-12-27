package com.muqime.app.feature.prayertimes

import com.batoulapps.adhan.CalculationMethod
import com.batoulapps.adhan.Madhab
import kotlinx.serialization.Serializable

@Serializable
enum class PrayerKey(
    val titleBn: String,
    val requestCodeBase: Int,
) {
    FAJR("ফজর", 100),
    DHUHR("যোহর", 200),
    ASR("আসর", 300),
    MAGHRIB("মাগরিব", 400),
    ISHA("এশা", 500),
    JUMMAH("জুমা", 600),
}

@Serializable
enum class CalcMethodId(
    val labelBn: String,
    val subBn: String,
) {
    KARACHI("করাচি (বাংলাদেশ ও উপমহাদেশ)", "ফজর ১৮° · এশা ১৮° — ইসলামিক ফাউন্ডেশন অনুযায়ী প্রচলিত"),
    MWL("মুসলিম ওয়ার্ল্ড লিগ (MWL)", "ফজর ১৮° · এশা ১৭°"),
    EGYPTIAN("মিশরীয় জরিপ (Egyptian)", "ফজর ১৯.৫° · এশা ১৭.৫°"),
    UMM_AL_QURA("উম্মুল কুরা (মক্কা)", "ফজর ১৮.৫° · এশা +৯০ মি"),
    ISNA("উত্তর আমেরিকা (ISNA)", "ফজর ১৫° · এশা ১৫°");

    fun toAdhanMethod(): CalculationMethod = when (this) {
        KARACHI -> CalculationMethod.KARACHI
        MWL -> CalculationMethod.MUSLIM_WORLD_LEAGUE
        EGYPTIAN -> CalculationMethod.EGYPTIAN
        UMM_AL_QURA -> CalculationMethod.UMM_AL_QURA
        ISNA -> CalculationMethod.NORTH_AMERICA
    }
}

@Serializable
enum class AsrMadhabId(
    val labelBn: String,
    val subBn: String,
) {
    HANAFI("হানাফি", "বাংলাদেশের অধিকাংশ মসজিদ অনুযায়ী আসরের সময়"),
    SHAFI("শাফেয়ি / হাম্বলি / মালিকি", "ছায়া ১ গুণ হলে আসর শুরু"),
    ;

    fun toAdhanMadhab(): Madhab = when (this) {
        HANAFI -> Madhab.HANAFI
        SHAFI -> Madhab.SHAFI
    }
}

@Serializable
enum class TimeMode { AUTO, MANUAL }

@Serializable
enum class RingtoneMode(val labelBn: String) {
    DEFAULT_ALARM("ফোনের অ্যালার্ম"),
    GENTLE_CHIME("শান্ত সুর"),
    FAJR_DAWN("ভোরের ধ্বনি"),
    MASJID_BELL("মসজিদ বেল"),
    VIBRATE_ONLY("শুধু ভাইব্রেশন"),
    SILENT("নীরব"),
    CUSTOM_URI("কাস্টম রিংটোন"),
}

@Serializable
data class PrayerAlarmConfig(
    val enabled: Boolean = true,
    val timeMode: TimeMode = TimeMode.AUTO,
    val manualHour24: Int = 5,
    val manualMinute: Int = 0,
    val offsetMinutes: Int = 0,
    val reminderBeforeMinutes: Int = 0,
    val ringtoneMode: RingtoneMode = RingtoneMode.DEFAULT_ALARM,
    val customRingtoneUri: String? = null,
    val customRingtoneName: String? = null,
    val vibrate: Boolean = true,
    val snoozeMinutes: Int = 5,
    val label: String = "",
)

fun defaultPrayerConfigs(): Map<PrayerKey, PrayerAlarmConfig> = mapOf(
    PrayerKey.FAJR to PrayerAlarmConfig(enabled = true, reminderBeforeMinutes = 10),
    PrayerKey.DHUHR to PrayerAlarmConfig(enabled = true),
    PrayerKey.ASR to PrayerAlarmConfig(enabled = true),
    PrayerKey.MAGHRIB to PrayerAlarmConfig(enabled = true),
    PrayerKey.ISHA to PrayerAlarmConfig(enabled = true),
    PrayerKey.JUMMAH to PrayerAlarmConfig(
        enabled = true,
        timeMode = TimeMode.MANUAL,
        manualHour24 = 13,
        manualMinute = 15,
        reminderBeforeMinutes = 15,
    ),
)
