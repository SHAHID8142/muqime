package com.muqime.app.core.calendar

import com.muqime.app.core.designsystem.AppLanguage
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.Year
import java.time.YearMonth
import java.time.chrono.HijrahChronology
import java.time.chrono.HijrahDate
import java.time.temporal.ChronoField
import java.time.temporal.ChronoUnit

enum class CalendarSystem {
    HIJRI,
    GREGORIAN,
    BANGLA,
}

data class BanglaDate(
    val day: Int,
    val month: Int, // 1..12
    val year: Int,
)

data class HijriDateParts(
    val day: Int,
    val month: Int, // 1..12
    val year: Int,
)

data class TriDateInfo(
    val gregorian: LocalDate,
    val hijri: HijriDateParts,
    val bangla: BanglaDate,
)

data class CalendarHoliday(
    val title: String,
    val isPublicHoliday: Boolean = true,
)

object TriCalendar {
    private val banglaDigits = charArrayOf('০', '১', '২', '৩', '৪', '৫', '৬', '৭', '৮', '৯')

    private val weekdaysBn = arrayOf(
        "",
        "সোমবার",
        "মঙ্গলবার",
        "বুধবার",
        "বৃহস্পতিবার",
        "জুমাবার",
        "শনিবার",
        "রবিবার",
    )

    private val weekdaysEn = arrayOf(
        "",
        "Monday",
        "Tuesday",
        "Wednesday",
        "Thursday",
        "Friday",
        "Saturday",
        "Sunday",
    )

    private val gregorianMonthsBn = arrayOf(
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

    private val gregorianMonthsEn = arrayOf(
        "",
        "January",
        "February",
        "March",
        "April",
        "May",
        "June",
        "July",
        "August",
        "September",
        "October",
        "November",
        "December",
    )

    private val banglaMonthsBn = arrayOf(
        "",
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

    private val banglaMonthsEn = arrayOf(
        "",
        "Boishakh",
        "Joishtho",
        "Asharh",
        "Shrabon",
        "Bhadro",
        "Ashwin",
        "Kartik",
        "Ogrohayon",
        "Poush",
        "Magh",
        "Falgun",
        "Choitro",
    )

    private val hijriMonthsBn = arrayOf(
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

    private val hijriMonthsEn = arrayOf(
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

    fun toLocalizedDigits(value: Int, lang: AppLanguage): String {
        val raw = value.toString()
        if (lang != AppLanguage.BN) return raw
        val sb = StringBuilder(raw.length)
        for (ch in raw) {
            if (ch in '0'..'9') sb.append(banglaDigits[ch - '0']) else sb.append(ch)
        }
        return sb.toString()
    }

    fun fromGregorian(date: LocalDate): TriDateInfo = TriDateInfo(
        gregorian = date,
        hijri = toHijri(date),
        bangla = toBangla(date),
    )

    fun toHijri(date: LocalDate): HijriDateParts {
        val hijrah = HijrahDate.from(date)
        return HijriDateParts(
            day = hijrah.get(ChronoField.DAY_OF_MONTH),
            month = hijrah.get(ChronoField.MONTH_OF_YEAR),
            year = hijrah.get(ChronoField.YEAR),
        )
    }

    /**
     * Revised Bangla Academy (2019) solar calendar for Bangladesh.
     * Pohela Boishakh = April 14; Falgun has 30 days in Gregorian leap years.
     */
    fun toBangla(date: LocalDate): BanglaDate {
        val boishakhStartThisYear = LocalDate.of(date.year, 4, 14)
        val (banglaYear, startDate, gregorianFebYear) = if (!date.isBefore(boishakhStartThisYear)) {
            Triple(date.year - 593, boishakhStartThisYear, date.year + 1)
        } else {
            Triple(date.year - 594, LocalDate.of(date.year - 1, 4, 14), date.year)
        }

        val falgunDays = if (Year.isLeap(gregorianFebYear.toLong())) 30 else 29
        val monthLengths = intArrayOf(31, 31, 31, 31, 31, 31, 30, 30, 30, 30, falgunDays, 30)

        var remaining = ChronoUnit.DAYS.between(startDate, date).toInt()
        var monthIdx = 0
        while (monthIdx < 11 && remaining >= monthLengths[monthIdx]) {
            remaining -= monthLengths[monthIdx]
            monthIdx++
        }
        return BanglaDate(
            day = remaining + 1,
            month = monthIdx + 1,
            year = banglaYear,
        )
    }

    fun hijriMonthDays(year: Int, month: Int): List<LocalDate> {
        val firstHijri = HijrahChronology.INSTANCE.date(year, month, 1)
        val len = firstHijri.lengthOfMonth()
        val firstGreg = LocalDate.from(firstHijri)
        return (0 until len).map { firstGreg.plusDays(it.toLong()) }
    }

    fun monthMilestones(days: List<LocalDate>, lang: AppLanguage): List<Pair<LocalDate, String>> {
        return days.mapNotNull { d ->
            val h = toHijri(d)
            val label = hijriMilestone(h, lang)
            if (label != null) d to label else null
        }
    }

    fun shiftHijriMonth(year: Int, month: Int, deltaMonths: Int): Pair<Int, Int> {
        var total = year * 12 + (month - 1) + deltaMonths
        val newYear = total / 12
        val newMonth = (total % 12) + 1
        return newYear to newMonth
    }

    fun banglaMonthDays(banglaYear: Int, banglaMonth: Int): List<LocalDate> {
        val boishakhGregYear = banglaYear + 593
        val startOfYear = LocalDate.of(boishakhGregYear, 4, 14)
        val falgunDays = if (Year.isLeap((boishakhGregYear + 1).toLong())) 30 else 29
        val monthLengths = intArrayOf(31, 31, 31, 31, 31, 31, 30, 30, 30, 30, falgunDays, 30)
        var offsetDays = 0
        for (i in 0 until (banglaMonth - 1)) {
            offsetDays += monthLengths[i]
        }
        val firstDay = startOfYear.plusDays(offsetDays.toLong())
        val len = monthLengths[banglaMonth - 1]
        return (0 until len).map { firstDay.plusDays(it.toLong()) }
    }

    fun shiftBanglaMonth(year: Int, month: Int, deltaMonths: Int): Pair<Int, Int> {
        val total = year * 12 + (month - 1) + deltaMonths
        val newYear = total / 12
        val newMonth = (total % 12) + 1
        return newYear to newMonth
    }

    fun gregorianMonthDays(yearMonth: YearMonth): List<LocalDate> {
        val first = yearMonth.atDay(1)
        return (0 until yearMonth.lengthOfMonth()).map { first.plusDays(it.toLong()) }
    }

    /** Sunday = 0 .. Saturday = 6 for standard 7-column calendar grids. */
    fun sundayFirstIndex(dayOfWeek: DayOfWeek): Int = dayOfWeek.value % 7

    fun weekdayName(dayOfWeek: DayOfWeek, lang: AppLanguage): String =
        if (lang == AppLanguage.BN) weekdaysBn[dayOfWeek.value] else weekdaysEn[dayOfWeek.value]

    fun weekdayShortLabels(lang: AppLanguage): List<String> =
        if (lang == AppLanguage.BN) {
            listOf("রবি", "সোম", "মঙ্গল", "বুধ", "বৃহঃ", "শুক্র", "শনি")
        } else {
            listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat")
        }

    fun hijriMonthName(month: Int, lang: AppLanguage): String =
        if (lang == AppLanguage.BN) hijriMonthsBn[month] else hijriMonthsEn[month]

    fun gregorianMonthName(month: Int, lang: AppLanguage): String =
        if (lang == AppLanguage.BN) gregorianMonthsBn[month] else gregorianMonthsEn[month]

    fun banglaMonthName(month: Int, lang: AppLanguage): String =
        if (lang == AppLanguage.BN) banglaMonthsBn[month] else banglaMonthsEn[month]

    fun monthName(system: CalendarSystem, month: Int, lang: AppLanguage): String = when (system) {
        CalendarSystem.HIJRI -> hijriMonthName(month, lang)
        CalendarSystem.GREGORIAN -> gregorianMonthName(month, lang)
        CalendarSystem.BANGLA -> banglaMonthName(month, lang)
    }

    fun resolveDateInCalendar(system: CalendarSystem, year: Int, month: Int, day: Int): LocalDate? {
        val days = runCatching {
            when (system) {
                CalendarSystem.HIJRI -> hijriMonthDays(year, month)
                CalendarSystem.GREGORIAN -> gregorianMonthDays(YearMonth.of(year, month))
                CalendarSystem.BANGLA -> banglaMonthDays(year, month)
            }
        }.getOrNull() ?: return null
        if (days.isEmpty()) return null
        val clampedIdx = (day - 1).coerceIn(0, days.lastIndex)
        return days[clampedIdx]
    }

    fun formatHijriMonthYear(year: Int, month: Int, lang: AppLanguage): String {
        return if (lang == AppLanguage.BN) {
            "${hijriMonthsBn[month]} ${toLocalizedDigits(year, lang)} হি."
        } else {
            "${hijriMonthsEn[month]} $year AH"
        }
    }

    fun formatBanglaMonthYear(year: Int, month: Int, lang: AppLanguage): String {
        return if (lang == AppLanguage.BN) {
            "${banglaMonthsBn[month]} ${toLocalizedDigits(year, lang)}"
        } else {
            "${banglaMonthsEn[month]} $year"
        }
    }

    fun formatGregorianMonthYear(yearMonth: YearMonth, lang: AppLanguage): String {
        return if (lang == AppLanguage.BN) {
            "${gregorianMonthsBn[yearMonth.monthValue]} ${toLocalizedDigits(yearMonth.year, lang)}"
        } else {
            "${gregorianMonthsEn[yearMonth.monthValue]} ${yearMonth.year}"
        }
    }

    fun formatHijriFull(h: HijriDateParts, lang: AppLanguage): String {
        return if (lang == AppLanguage.BN) {
            "${toLocalizedDigits(h.day, lang)} ${hijriMonthsBn[h.month]} ${toLocalizedDigits(h.year, lang)} হিজরি"
        } else {
            "${h.day} ${hijriMonthsEn[h.month]} ${h.year} AH"
        }
    }

    fun formatBanglaFull(b: BanglaDate, lang: AppLanguage): String {
        return if (lang == AppLanguage.BN) {
            "${toLocalizedDigits(b.day, lang)} ${banglaMonthsBn[b.month]} ${toLocalizedDigits(b.year, lang)} বঙ্গাব্দ"
        } else {
            "${b.day} ${banglaMonthsEn[b.month]} ${b.year} BS"
        }
    }

    fun formatGregorianFull(d: LocalDate, lang: AppLanguage): String {
        return if (lang == AppLanguage.BN) {
            "${toLocalizedDigits(d.dayOfMonth, lang)} ${gregorianMonthsBn[d.monthValue]} ${toLocalizedDigits(d.year, lang)}"
        } else {
            "${d.dayOfMonth} ${gregorianMonthsEn[d.monthValue]} ${d.year}"
        }
    }

    fun hijriMilestone(h: HijriDateParts, lang: AppLanguage): String? {
        return when (h.month to h.day) {
            1 to 1 -> if (lang == AppLanguage.BN) "হিজরি নববর্ষ" else "Islamic New Year"
            1 to 10 -> if (lang == AppLanguage.BN) "আশুরা (১০ মুহররম)" else "Day of Ashura"
            3 to 12 -> if (lang == AppLanguage.BN) "১২ রবিউল আউয়াল" else "12 Rabi al-Awwal"
            7 to 27 -> if (lang == AppLanguage.BN) "২৭ রজব" else "27 Rajab"
            8 to 15 -> if (lang == AppLanguage.BN) "১৫ শাবান" else "15 Sha'ban"
            9 to 1 -> if (lang == AppLanguage.BN) "রমজান শুরু" else "Ramadan Begins"
            10 to 1 -> if (lang == AppLanguage.BN) "ঈদুল ফিতর" else "Eid al-Fitr"
            12 to 9 -> if (lang == AppLanguage.BN) "আরাফার দিন" else "Day of Arafah"
            12 to 10 -> if (lang == AppLanguage.BN) "ঈদুল আযহা" else "Eid al-Adha"
            else -> null
        }
    }

    fun nationalHoliday(date: LocalDate, lang: AppLanguage): String? {
        return when (date.monthValue to date.dayOfMonth) {
            2 to 21 -> if (lang == AppLanguage.BN) "শহীদ দিবস ও আন্তর্জাতিক মাতৃভাষা দিবস" else "Shaheed Day & Mother Language Day"
            3 to 26 -> if (lang == AppLanguage.BN) "স্বাধীনতা ও জাতীয় দিবস" else "Independence Day"
            4 to 14 -> if (lang == AppLanguage.BN) "পহেলা বৈশাখ" else "Pohela Boishakh"
            5 to 1 -> if (lang == AppLanguage.BN) "মে দিবস" else "May Day"
            12 to 16 -> if (lang == AppLanguage.BN) "বিজয় দিবস" else "Victory Day"
            12 to 25 -> if (lang == AppLanguage.BN) "বড়দিন" else "Christmas Day"
            else -> null
        }
    }

    fun holidayForDate(date: LocalDate, lang: AppLanguage): CalendarHoliday? {
        val national = nationalHoliday(date, lang)
        if (national != null) return CalendarHoliday(title = national, isPublicHoliday = true)
        val hijri = toHijri(date)
        val islamic = hijriMilestone(hijri, lang) ?: return null
        return CalendarHoliday(title = islamic, isPublicHoliday = true)
    }

    fun monthHolidays(days: List<LocalDate>, lang: AppLanguage): List<Pair<LocalDate, CalendarHoliday>> {
        return days.mapNotNull { d ->
            holidayForDate(d, lang)?.let { d to it }
        }
    }
}
