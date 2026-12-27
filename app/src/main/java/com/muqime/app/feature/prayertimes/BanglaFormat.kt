package com.muqime.app.feature.prayertimes

import com.muqime.app.core.designsystem.AppLanguage
import java.time.Instant
import java.time.LocalDate
import java.time.Year
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.chrono.HijrahDate
import java.time.temporal.ChronoField
import java.time.temporal.ChronoUnit
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.roundToInt

private val BN_DIGITS = charArrayOf('০', '১', '২', '৩', '৪', '৫', '৬', '৭', '৮', '৯')

fun toBanglaDigits(input: String): String = buildString(input.length) {
    for (ch in input) {
        if (ch in '0'..'9') append(BN_DIGITS[ch - '0']) else append(ch)
    }
}

fun toBanglaDigits(number: Int): String = toBanglaDigits(number.toString())

/**
 * Natural Bangla time-of-day label — matches MUQIME Promito Bangla rules.
 */
fun banglaPeriod(hours24: Int): String = when {
    hours24 < 4 -> "রাত"
    hours24 < 7 -> "ভোর"
    hours24 < 11 -> "সকাল"
    hours24 < 15 -> "দুপুর"
    hours24 < 17 -> "বিকাল"
    hours24 < 19 -> "সন্ধ্যা"
    else -> "রাত"
}

fun formatBanglaTime(instant: Instant, zoneId: ZoneId = ZoneId.systemDefault()): String {
    val zdt = instant.atZone(zoneId)
    return formatBanglaTime(zdt.hour, zdt.minute)
}

fun formatBanglaTime(hour24: Int, minute: Int): String {
    val h12 = if (hour24 % 12 == 0) 12 else hour24 % 12
    val mins = minute.toString().padStart(2, '0')
    return "${banglaPeriod(hour24)} ${toBanglaDigits(h12)}:${toBanglaDigits(mins)}"
}

fun formatBanglaClockOnly(instant: Instant, zoneId: ZoneId = ZoneId.systemDefault()): String {
    val zdt = instant.atZone(zoneId)
    val h12 = if (zdt.hour % 12 == 0) 12 else zdt.hour % 12
    val mins = zdt.minute.toString().padStart(2, '0')
    return "${toBanglaDigits(h12)}:${toBanglaDigits(mins)}"
}

fun formatOffsetBadge(offsetMinutes: Int): String? {
    if (offsetMinutes == 0) return null
    val sign = if (offsetMinutes > 0) "+" else "−"
    return "$sign${toBanglaDigits(abs(offsetMinutes))} মি"
}

fun formatCountdownBn(target: Instant, now: Instant): String {
    val totalMins = max(0, ((target.toEpochMilli() - now.toEpochMilli()) / 60_000.0).roundToInt())
    if (totalMins == 0) return "এখন ওয়াক্ত শুরু হচ্ছে"
    val hours = totalMins / 60
    val mins = totalMins % 60
    return when {
        hours > 0 && mins > 0 -> "আরও ${toBanglaDigits(hours)} ঘণ্টা ${toBanglaDigits(mins)} মিনিট বাকি"
        hours > 0 -> "আরও ${toBanglaDigits(hours)} ঘণ্টা বাকি"
        else -> "আরও ${toBanglaDigits(mins)} মিনিট বাকি"
    }
}

fun formatBanglaDateHeader(zdt: ZonedDateTime): String {
    val weekdays = arrayOf(
        "",
        "সোমবার",
        "মঙ্গলবার",
        "বুধবার",
        "বৃহস্পতিবার",
        "জুমাবার",
        "শনিবার",
        "রবিবার",
    )
    val months = arrayOf(
        "",
        "জানুয়ারি",
        "ফেব্রুয়ারি",
        "মার্চ",
        "এপ্রিল",
        "মে",
        "জুন",
        "জুলাই",
        "আগস্ট",
        "সেপ্টেম্বর",
        "অক্টোবর",
        "নভেম্বর",
        "ডিসেম্বর",
    )
    val dayName = weekdays[zdt.dayOfWeek.value]
    val monthName = months[zdt.monthValue]
    return "$dayName, ${toBanglaDigits(zdt.dayOfMonth)} $monthName"
}

/**
 * Revised Bangla Academy (2019) solar calendar date for Bangladesh.
 * Pohela Boishakh = April 14; Falgun has 30 days in Gregorian leap years.
 */
fun formatBanglaCalendarDate(date: LocalDate): String {
    val boishakhStartThisYear = LocalDate.of(date.year, 4, 14)
    val (banglaYear, startDate, gregorianFebYear) = if (!date.isBefore(boishakhStartThisYear)) {
        Triple(date.year - 593, boishakhStartThisYear, date.year + 1)
    } else {
        Triple(date.year - 594, LocalDate.of(date.year - 1, 4, 14), date.year)
    }

    val falgunDays = if (Year.isLeap(gregorianFebYear.toLong())) 30 else 29
    val monthLengths = intArrayOf(31, 31, 31, 31, 31, 31, 30, 30, 30, 30, falgunDays, 30)
    val monthNames = arrayOf(
        "বৈশাখ",
        "জ্যৈষ্ঠ",
        "আষাঢ়",
        "শ্রাবণ",
        "ভাদ্র",
        "আশ্বিন",
        "কার্তিক",
        "অগ্রহায়ণ",
        "পৌষ",
        "মাঘ",
        "ফাল্গুন",
        "চৈত্র",
    )

    var remaining = ChronoUnit.DAYS.between(startDate, date).toInt()
    var monthIdx = 0
    while (monthIdx < 11 && remaining >= monthLengths[monthIdx]) {
        remaining -= monthLengths[monthIdx]
        monthIdx++
    }
    val banglaDay = remaining + 1
    return "${toBanglaDigits(banglaDay)} ${monthNames[monthIdx]} ${toBanglaDigits(banglaYear)}"
}

/**
 * Offline Umm al-Qura Hijri date formatted in Bangla.
 * Note: local moon-sighting in Bangladesh can differ by ±1 day.
 */
fun formatHijriDateBn(date: LocalDate): String {
    val hijrah = HijrahDate.from(date)
    val day = hijrah.get(ChronoField.DAY_OF_MONTH)
    val month = hijrah.get(ChronoField.MONTH_OF_YEAR)
    val year = hijrah.get(ChronoField.YEAR)
    val hijriMonths = arrayOf(
        "",
        "মুহররম",
        "সফর",
        "রবিউল আউয়াল",
        "রবিউস সানি",
        "জুমাদাল উলা",
        "জুমাদাস সানি",
        "রজব",
        "শাবান",
        "রমজান",
        "শাওয়াল",
        "জিলকদ",
        "জিলহজ",
    )
    return "${toBanglaDigits(day)} ${hijriMonths[month]} ${toBanglaDigits(year)} হি."
}

fun formatLocalizedTime(
    instant: Instant,
    lang: AppLanguage,
    zoneId: ZoneId = ZoneId.systemDefault(),
): String {
    if (lang == AppLanguage.BN) return formatBanglaTime(instant, zoneId)
    val zdt = instant.atZone(zoneId)
    val h12 = if (zdt.hour % 12 == 0) 12 else zdt.hour % 12
    val mins = zdt.minute.toString().padStart(2, '0')
    val period = if (zdt.hour >= 12) "PM" else "AM"
    return "$h12:$mins $period"
}

fun formatLocalizedTime(hour24: Int, minute: Int, lang: AppLanguage): String {
    if (lang == AppLanguage.BN) return formatBanglaTime(hour24, minute)
    val h12 = if (hour24 % 12 == 0) 12 else hour24 % 12
    val mins = minute.toString().padStart(2, '0')
    val period = if (hour24 >= 12) "PM" else "AM"
    return "$h12:$mins $period"
}

fun formatLocalizedClockOnly(
    instant: Instant,
    lang: AppLanguage,
    zoneId: ZoneId = ZoneId.systemDefault(),
): String {
    if (lang == AppLanguage.BN) return formatBanglaClockOnly(instant, zoneId)
    val zdt = instant.atZone(zoneId)
    val h12 = if (zdt.hour % 12 == 0) 12 else zdt.hour % 12
    val mins = zdt.minute.toString().padStart(2, '0')
    val period = if (zdt.hour >= 12) "PM" else "AM"
    return "$h12:$mins $period"
}

fun formatLocalizedCountdown(target: Instant, now: Instant, lang: AppLanguage): String {
    if (lang == AppLanguage.BN) return formatCountdownBn(target, now)
    val totalMins = max(0, ((target.toEpochMilli() - now.toEpochMilli()) / 60_000.0).roundToInt())
    if (totalMins == 0) return "Starting now"
    val hours = totalMins / 60
    val mins = totalMins % 60
    return when {
        hours > 0 && mins > 0 -> "In ${hours}h ${mins}m"
        hours > 0 -> "In ${hours}h"
        else -> "In ${mins}m"
    }
}

fun formatLocalizedHijriDate(date: LocalDate, lang: AppLanguage): String {
    if (lang == AppLanguage.BN) return formatHijriDateBn(date)
    val hijrah = HijrahDate.from(date)
    val day = hijrah.get(ChronoField.DAY_OF_MONTH)
    val month = hijrah.get(ChronoField.MONTH_OF_YEAR)
    val year = hijrah.get(ChronoField.YEAR)
    val hijriMonthsEn = arrayOf(
        "",
        "Muharram",
        "Safar",
        "Rabi al-Awwal",
        "Rabi al-Thani",
        "Jumada al-Ula",
        "Jumada al-Thani",
        "Rajab",
        "Sha'ban",
        "Ramadan",
        "Shawwal",
        "Dhu al-Qi'dah",
        "Dhu al-Hijjah",
    )
    return "$day ${hijriMonthsEn[month]} $year AH"
}

fun formatLocalizedSecondaryDates(zdt: ZonedDateTime, lang: AppLanguage): String {
    if (lang == AppLanguage.BN) {
        return "${formatBanglaDateHeader(zdt)} · ${formatBanglaCalendarDate(zdt.toLocalDate())}"
    }
    val dayEn = zdt.dayOfWeek.name.lowercase().replaceFirstChar { it.uppercase() }.take(3)
    val monthEn = zdt.month.name.lowercase().replaceFirstChar { it.uppercase() }.take(3)
    return "$dayEn, ${zdt.dayOfMonth} $monthEn · ${formatBanglaCalendarDateEn(zdt.toLocalDate())}"
}

private fun formatBanglaCalendarDateEn(date: LocalDate): String {
    val boishakhStartThisYear = LocalDate.of(date.year, 4, 14)
    val (banglaYear, startDate, gregorianFebYear) = if (!date.isBefore(boishakhStartThisYear)) {
        Triple(date.year - 593, boishakhStartThisYear, date.year + 1)
    } else {
        Triple(date.year - 594, LocalDate.of(date.year - 1, 4, 14), date.year)
    }
    val falgunDays = if (Year.isLeap(gregorianFebYear.toLong())) 30 else 29
    val monthLengths = intArrayOf(31, 31, 31, 31, 31, 31, 30, 30, 30, 30, falgunDays, 30)
    val monthNamesEn = arrayOf(
        "Boishakh", "Jyoishtho", "Asharh", "Shrabon", "Bhadro", "Ashwin",
        "Kartik", "Ogrohayon", "Poush", "Magh", "Falgun", "Choitro",
    )
    var remaining = ChronoUnit.DAYS.between(startDate, date).toInt()
    var monthIdx = 0
    while (monthIdx < 11 && remaining >= monthLengths[monthIdx]) {
        remaining -= monthLengths[monthIdx]
        monthIdx++
    }
    return "${remaining + 1} ${monthNamesEn[monthIdx]} $banglaYear"
}

fun formatLocalizedOffsetBadge(offsetMinutes: Int, lang: AppLanguage): String? {
    if (offsetMinutes == 0) return null
    if (lang == AppLanguage.BN) return formatOffsetBadge(offsetMinutes)
    val sign = if (offsetMinutes > 0) "+" else "−"
    return "$sign${abs(offsetMinutes)}m"
}
