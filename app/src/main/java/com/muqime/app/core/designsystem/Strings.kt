package com.muqime.app.core.designsystem

import androidx.compose.runtime.staticCompositionLocalOf
import com.muqime.app.feature.prayertimes.AsrMadhabId
import com.muqime.app.feature.prayertimes.CalcMethodId
import com.muqime.app.feature.prayertimes.PrayerKey
import com.muqime.app.feature.prayertimes.RingtoneMode

enum class AppLanguage(val labelNative: String) {
    BN("বাংলা"),
    EN("English"),
}

data class MuqimeStrings(
    val lang: AppLanguage,
    // Tabs
    val tabHome: String,
    val tabPrayer: String,
    val tabQibla: String,
    val tabCalendar: String,
    val tabLearn: String,
    val tabMore: String,
    val tabSettings: String,
    // Calendar
    val calendarTitle: String,
    val calendarTodayBtn: String,
    val calSystemHijri: String,
    val calSystemGregorian: String,
    val calSystemBangla: String,
    val calLabelHijri: String,
    val calLabelGregorian: String,
    val calLabelBangla: String,
    val calTodayBadge: String,
    val calMoonSightingNote: String,
    val calPrevMonthDesc: String,
    val calNextMonthDesc: String,
    val calMonthMilestonesTitle: String,
    val calWeekendBadge: String,
    val calHolidayLegend: String,
    val calJumpTitle: String,
    val calJumpDayLabel: String,
    val calJumpGoBtn: String,
    // Hero
    val nowPrefix: String,
    val endsPrefix: String,
    val nextPrayerLabel: String,
    val sunriseLabel: String,
    val dhuhrLabel: String,
    val maghribLabel: String,
    val startingNow: String,
    // Rows & Jummah
    val manualTag: String,
    val silentTag: String,
    val minBeforeShort: String,
    val sunriseProhibited: String,
    val jummahTitle: String,
    val todayJummah: String,
    val fridayLabel: String,
    val alertBeforeSuffix: String,
    val footerTapHint: String,
    // City Picker
    val selectDistrictTitle: String,
    val gpsDetectBtn: String,
    val gpsNotFound: String,
    val gpsPermissionDenied: String,
    val searchDistrictPlaceholder: String,
    val closeDesc: String,
    // Edit Sheet
    val alarmAndTimeSuffix: String,
    val manualModeSubtitle: String,
    val autoModeSubtitle: String,
    val manualBadge: String,
    val autoBadge: String,
    val autoTab: String,
    val manualTab: String,
    val mosqueOffsetNone: String,
    val mosqueOffsetPrefix: String,
    val openClockDialog: String,
    val clockDialogTitleSuffix: String,
    val okBtn: String,
    val cancelBtn: String,
    val remindBeforeTitle: String,
    val atExactTime: String,
    val minEarly5: String,
    val minEarly10: String,
    val minEarly15: String,
    val ringtoneTitle: String,
    val previewPlay: String,
    val previewStop: String,
    val pickSystemAlarm: String,
    val selectedAlarmPrefix: String,
    val pickAudioFile: String,
    val vibrationLabel: String,
    val noteLabel: String,
    val resetBtn: String,
    val saveBtn: String,
    // Learn
    val learnTitle: String,
    val learnSubtitle: String,
    val learnStep1Badge: String,
    val learnStep1Title: String,
    val learnStep1Sub: String,
    val learnStep2Badge: String,
    val learnStep2Title: String,
    val learnStep2Sub: String,
    val learnStep3Badge: String,
    val learnStep3Title: String,
    val learnStep3Sub: String,
    // Settings
    val settingsTitle: String,
    val languageTitle: String,
    val themeTitle: String,
    val themeSystem: String,
    val themeLight: String,
    val themeDark: String,
    val textSizeTitle: String,
    val textSizeDefault: String,
    val textSizeLarger: String,
    val textSizeLargest: String,
    val persistentNotifTitle: String,
    val persistentNotifSub: String,
    val asrMadhabTitle: String,
    val calcMethodTitle: String,
    val updateCardTitle: String,
    val currentVersionPrefix: String,
    val checkingUpdate: String,
    val updateAvailableFmt: String,
    val upToDateMsg: String,
    val checkUpdateBtn: String,
    val downloadingBtn: String,
    val installBtn: String,
    val privacyTitle: String,
    val privacyBody: String,
    val resetAllBtn: String,
    val resetDialogTitle: String,
    val resetDialogBody: String,
    val resetConfirmBtn: String,
) {
    fun prayerName(key: PrayerKey): String = when (lang) {
        AppLanguage.BN -> key.titleBn
        AppLanguage.EN -> when (key) {
            PrayerKey.FAJR -> "Fajr"
            PrayerKey.DHUHR -> "Dhuhr"
            PrayerKey.ASR -> "Asr"
            PrayerKey.MAGHRIB -> "Maghrib"
            PrayerKey.ISHA -> "Isha"
            PrayerKey.JUMMAH -> "Jummah"
        }
    }

    fun ringtoneLabel(mode: RingtoneMode): String = when (lang) {
        AppLanguage.BN -> mode.labelBn
        AppLanguage.EN -> when (mode) {
            RingtoneMode.DEFAULT_ALARM -> "Phone Alarm"
            RingtoneMode.GENTLE_CHIME -> "Calm Chime"
            RingtoneMode.FAJR_DAWN -> "Fajr Dawn"
            RingtoneMode.MASJID_BELL -> "Masjid Bell"
            RingtoneMode.VIBRATE_ONLY -> "Vibrate Only"
            RingtoneMode.SILENT -> "Silent"
            RingtoneMode.CUSTOM_URI -> "Custom Tone"
        }
    }

    fun madhabTitle(m: AsrMadhabId): String = when (lang) {
        AppLanguage.BN -> m.labelBn
        AppLanguage.EN -> when (m) {
            AsrMadhabId.HANAFI -> "Hanafi"
            AsrMadhabId.SHAFI -> "Shafi'i / Hanbali / Maliki"
        }
    }

    fun madhabSub(m: AsrMadhabId): String = when (lang) {
        AppLanguage.BN -> m.subBn
        AppLanguage.EN -> when (m) {
            AsrMadhabId.HANAFI -> "Standard Asr time followed across Bangladesh"
            AsrMadhabId.SHAFI -> "Asr begins at 1x shadow length"
        }
    }

    fun methodTitle(m: CalcMethodId): String = when (lang) {
        AppLanguage.BN -> m.labelBn
        AppLanguage.EN -> when (m) {
            CalcMethodId.KARACHI -> "Karachi (Bangladesh & South Asia)"
            CalcMethodId.MWL -> "Muslim World League (MWL)"
            CalcMethodId.EGYPTIAN -> "Egyptian General Authority"
            CalcMethodId.UMM_AL_QURA -> "Umm al-Qura (Makkah)"
            CalcMethodId.ISNA -> "North America (ISNA)"
        }
    }

    fun methodSub(m: CalcMethodId): String = when (lang) {
        AppLanguage.BN -> m.subBn
        AppLanguage.EN -> when (m) {
            CalcMethodId.KARACHI -> "Fajr 18° · Isha 18° — Standard in Bangladesh"
            CalcMethodId.MWL -> "Fajr 18° · Isha 17°"
            CalcMethodId.EGYPTIAN -> "Fajr 19.5° · Isha 17.5°"
            CalcMethodId.UMM_AL_QURA -> "Fajr 18.5° · Isha +90 min"
            CalcMethodId.ISNA -> "Fajr 15° · Isha 15°"
        }
    }
}

val BnStrings = MuqimeStrings(
    lang = AppLanguage.BN,
    tabHome = "হোম",
    tabPrayer = "নামাজ",
    tabQibla = "কিবলা",
    tabCalendar = "ক্যালেন্ডার",
    tabLearn = "শিখুন",
    tabMore = "আরও",
    tabSettings = "সেটিংস",
    calendarTitle = "ক্যালেন্ডার",
    calendarTodayBtn = "আজ",
    calSystemHijri = "আরবি",
    calSystemGregorian = "ইংরেজি",
    calSystemBangla = "বাংলা",
    calLabelHijri = "আরবি (হিজরি)",
    calLabelGregorian = "ইংরেজি",
    calLabelBangla = "বাংলা (বঙ্গাব্দ)",
    calTodayBadge = "আজ",
    calMoonSightingNote = "চাঁদ দেখার ওপর ভিত্তি করে বাংলাদেশে হিজরি তারিখ ±১ দিন ভিন্ন হতে পারে।",
    calPrevMonthDesc = "আগের মাস",
    calNextMonthDesc = "পরের মাস",
    calMonthMilestonesTitle = "এই মাসের ছুটি ও উল্লেখযোগ্য দিন",
    calWeekendBadge = "সাপ্তাহিক ছুটি",
    calHolidayLegend = "ছুটি",
    calJumpTitle = "মাস, বছর ও তারিখ বাছুন",
    calJumpDayLabel = "তারিখ (১–৩০)",
    calJumpGoBtn = "দেখুন",
    nowPrefix = "এখন",
    endsPrefix = "শেষ",
    nextPrayerLabel = "পরবর্তী নামাজ",
    sunriseLabel = "সূর্যোদয়",
    dhuhrLabel = "যোহর",
    maghribLabel = "মাগরিব",
    startingNow = "এখন ওয়াক্ত শুরু হচ্ছে",
    manualTag = "ম্যানুয়াল",
    silentTag = "নীরব",
    minBeforeShort = "মি আগে",
    sunriseProhibited = "নামাজ নিষিদ্ধ",
    jummahTitle = "জুমার নামাজ",
    todayJummah = "আজ জুমাবার",
    fridayLabel = "জুমাবার",
    alertBeforeSuffix = "মি আগে অ্যালার্ট",
    footerTapHint = "সময় বা অ্যালার্ম বদলাতে যেকোনো ওয়াক্তে ট্যাপ করুন",
    selectDistrictTitle = "জেলা নির্বাচন করুন",
    gpsDetectBtn = "ফোনের GPS দিয়ে বর্তমান জেলা খুঁজুন",
    gpsNotFound = "ফোনের GPS অবস্থান পাওয়া যায়নি। ফোনের Location চালু করে আবার চেষ্টা করুন।",
    gpsPermissionDenied = "GPS ব্যবহার করতে লোকেশন অনুমতি দিন, অথবা নিচ থেকে জেলা বেছে নিন।",
    searchDistrictPlaceholder = "জেলার নাম খুঁজুন (যেমন: ঢাকা, Sylhet)",
    closeDesc = "বন্ধ করুন",
    alarmAndTimeSuffix = "অ্যালার্ম ও সময়",
    manualModeSubtitle = "ম্যানুয়াল সময় সেট করা",
    autoModeSubtitle = "অটো হিসাব চালু",
    manualBadge = "ম্যানুয়াল",
    autoBadge = "অটো",
    autoTab = "অটো হিসাব",
    manualTab = "ম্যানুয়াল সময়",
    mosqueOffsetNone = "মসজিদ অনুযায়ী সমন্বয়: ০ মিনিট",
    mosqueOffsetPrefix = "মসজিদ অনুযায়ী সমন্বয়:",
    openClockDialog = "অথবা ঘড়ির ডায়াল খুলুন",
    clockDialogTitleSuffix = "এর সময় ঠিক করুন",
    okBtn = "ঠিক আছে",
    cancelBtn = "বাতিল",
    remindBeforeTitle = "কখন মনে করিয়ে দেবে",
    atExactTime = "ঠিক সময়ে",
    minEarly5 = "৫ মি আগে",
    minEarly10 = "১০ মি আগে",
    minEarly15 = "১৫ মি আগে",
    ringtoneTitle = "রিংটোন ও শব্দ",
    previewPlay = "শুনুন",
    previewStop = "থামান",
    pickSystemAlarm = "ফোনের অ্যালার্ম অ্যাপের রিংটোন বাছুন",
    selectedAlarmPrefix = "অ্যালার্ম অ্যাপ:",
    pickAudioFile = "ফোনের অডিও ফাইল (MP3 / M4A) থেকে বাছুন",
    vibrationLabel = "ভাইব্রেশন",
    noteLabel = "নোট / লেবেল (ঐচ্ছিক)",
    resetBtn = "রিসেট",
    saveBtn = "সংরক্ষণ করুন",
    learnTitle = "নামাজ ও অজু শিক্ষা",
    learnSubtitle = "আলেম ও হাফেজদের যাচাই করা সহজ বাংলা পাঠ — পরবর্তী ধাপে যুক্ত হচ্ছে",
    learnStep1Badge = "ধাপ ১ · শীঘ্রই আসছে",
    learnStep1Title = "অজু ও পবিত্রতা",
    learnStep1Sub = "ধাপে ধাপে অজুর ফরজ, সুন্নত ও সহজ অনুশীলন",
    learnStep2Badge = "ধাপ ২ · শীঘ্রই আসছে",
    learnStep2Title = "পাঁচ ওয়াক্ত ফরজ নামাজ",
    learnStep2Sub = "২, ৩ ও ৪ রাকাত নামাজের ধারাবাহিক নিয়ম ও রুকন",
    learnStep3Badge = "ধাপ ৩ · শীঘ্রই আসছে",
    learnStep3Title = "প্রয়োজনীয় তিলাওয়াত ও দোয়া",
    learnStep3Sub = "অফলাইন অডিও, আরবি উচ্চারণ ও বাংলা অর্থসহ",
    settingsTitle = "সেটিংস",
    languageTitle = "অ্যাপের ভাষা",
    themeTitle = "অ্যাপের রং",
    themeSystem = "সিস্টেম",
    themeLight = "আলো",
    themeDark = "অন্ধকার",
    textSizeTitle = "লেখার আকার",
    textSizeDefault = "সাধারণ",
    textSizeLarger = "বড়",
    textSizeLargest = "সবচেয়ে বড়",
    persistentNotifTitle = "লক স্ক্রিনে চলমান নামাজের সময়",
    persistentNotifSub = "নোটিফিকেশন বার ও লক স্ক্রিনে সবসময় বর্তমান ও পরবর্তী ওয়াক্ত দেখাবে",
    asrMadhabTitle = "আসরের নামাজের সময়",
    calcMethodTitle = "ফজর ও এশার সময় নির্ধারণ",
    updateCardTitle = "অ্যাপ আপডেট (অডিট ও টেস্টিং সংস্করণ)",
    currentVersionPrefix = "বর্তমান সংস্করণ:",
    checkingUpdate = "নতুন আপডেট খোঁজা হচ্ছে...",
    updateAvailableFmt = "নতুন ভার্সন পাওয়া গেছে:",
    upToDateMsg = "আপনার ফোনে সর্বশেষ ভার্সনটিই আছে।",
    checkUpdateBtn = "আপডেট চেক করুন",
    downloadingBtn = "ডাউনলোড হচ্ছে...",
    installBtn = "ইনস্টল করুন",
    privacyTitle = "গোপনীয়তা ও অফলাইন নিশ্চয়তা",
    privacyBody = "আপনার নামাজের সময়, জেলা ও অ্যালার্ম শুধু আপনার ফোনেই সংরক্ষিত থাকে। কোনো অ্যাকাউন্ট বা বিজ্ঞাপন নেই।",
    resetAllBtn = "সব সেটিংস আগের অবস্থায় ফিরিয়ে নিন",
    resetDialogTitle = "সব সেটিংস রিসেট করবেন?",
    resetDialogBody = "আপনার পরিবর্তিত নামাজের সময় ও জেলা ডিফল্ট অবস্থায় ফিরে যাবে।",
    resetConfirmBtn = "রিসেট করুন",
)

val EnStrings = MuqimeStrings(
    lang = AppLanguage.EN,
    tabHome = "Home",
    tabPrayer = "Prayers",
    tabQibla = "Qibla",
    tabCalendar = "Calendar",
    tabLearn = "Learn",
    tabMore = "More",
    tabSettings = "Settings",
    calendarTitle = "Calendar",
    calendarTodayBtn = "Today",
    calSystemHijri = "Arabic",
    calSystemGregorian = "English",
    calSystemBangla = "Bengali",
    calLabelHijri = "Arabic (Hijri)",
    calLabelGregorian = "English",
    calLabelBangla = "Bengali (Bangla)",
    calTodayBadge = "Today",
    calMoonSightingNote = "Hijri dates use Umm al-Qura; local moon-sighting may differ by ±1 day.",
    calPrevMonthDesc = "Previous month",
    calNextMonthDesc = "Next month",
    calMonthMilestonesTitle = "Holidays & Notable Dates",
    calWeekendBadge = "Weekend",
    calHolidayLegend = "Holiday",
    calJumpTitle = "Jump to Month, Year & Date",
    calJumpDayLabel = "Day (1–31)",
    calJumpGoBtn = "Go",
    nowPrefix = "Now",
    endsPrefix = "ends",
    nextPrayerLabel = "Next Prayer",
    sunriseLabel = "Sunrise",
    dhuhrLabel = "Dhuhr",
    maghribLabel = "Maghrib",
    startingNow = "Starting now",
    manualTag = "Manual",
    silentTag = "Silent",
    minBeforeShort = "m early",
    sunriseProhibited = "No prayer",
    jummahTitle = "Jummah Prayer",
    todayJummah = "Today · Friday",
    fridayLabel = "Friday",
    alertBeforeSuffix = "min early alert",
    footerTapHint = "Tap any prayer to adjust time or alarm",
    selectDistrictTitle = "Select District",
    gpsDetectBtn = "Detect district using Phone GPS",
    gpsNotFound = "Could not read GPS location. Turn on Location and try again.",
    gpsPermissionDenied = "Allow Location access for GPS, or pick your district below.",
    searchDistrictPlaceholder = "Search district (e.g. Dhaka, Sylhet)",
    closeDesc = "Close",
    alarmAndTimeSuffix = "Alarm & Time",
    manualModeSubtitle = "Manual time set",
    autoModeSubtitle = "Auto calculation active",
    manualBadge = "Manual",
    autoBadge = "Auto",
    autoTab = "Auto Calc",
    manualTab = "Manual Time",
    mosqueOffsetNone = "Mosque offset: 0 min",
    mosqueOffsetPrefix = "Mosque offset:",
    openClockDialog = "Or open clock dial",
    clockDialogTitleSuffix = "Time",
    okBtn = "OK",
    cancelBtn = "Cancel",
    remindBeforeTitle = "Remind before",
    atExactTime = "On time",
    minEarly5 = "5m early",
    minEarly10 = "10m early",
    minEarly15 = "15m early",
    ringtoneTitle = "Ringtone & Sound",
    previewPlay = "Play",
    previewStop = "Stop",
    pickSystemAlarm = "Choose from Phone Alarm Ringtones",
    selectedAlarmPrefix = "Alarm tone:",
    pickAudioFile = "Choose Audio File (MP3 / M4A)",
    vibrationLabel = "Vibration",
    noteLabel = "Note / Label (optional)",
    resetBtn = "Reset",
    saveBtn = "Save",
    learnTitle = "Learn Wudu & Salah",
    learnSubtitle = "Scholar-verified step-by-step lessons — coming in the next milestone",
    learnStep1Badge = "Step 1 · Coming Soon",
    learnStep1Title = "Wudu & Purity",
    learnStep1Sub = "Step-by-step obligatory & sunnah acts of Wudu",
    learnStep2Badge = "Step 2 · Coming Soon",
    learnStep2Title = "Five Daily Fard Prayers",
    learnStep2Sub = "2, 3, and 4 rak'ah guided prayer structure",
    learnStep3Badge = "Step 3 · Coming Soon",
    learnStep3Title = "Essential Recitations & Duas",
    learnStep3Sub = "Offline audio, Arabic script, and clear translation",
    settingsTitle = "Settings",
    languageTitle = "App Language",
    themeTitle = "Appearance",
    themeSystem = "System",
    themeLight = "Light",
    themeDark = "Dark",
    textSizeTitle = "Text Size",
    textSizeDefault = "Default",
    textSizeLarger = "Larger",
    textSizeLargest = "Largest",
    persistentNotifTitle = "Lock Screen Prayer Card",
    persistentNotifSub = "Always show current & next prayer on lock screen and notification shade",
    asrMadhabTitle = "Asr Prayer Time",
    calcMethodTitle = "Fajr & Isha Calculation",
    updateCardTitle = "App Update (Audit & Testing Build)",
    currentVersionPrefix = "Current version:",
    checkingUpdate = "Checking for updates...",
    updateAvailableFmt = "New version available:",
    upToDateMsg = "You already have the latest version.",
    checkUpdateBtn = "Check for Update",
    downloadingBtn = "Downloading...",
    installBtn = "Install",
    privacyTitle = "Privacy & Offline First",
    privacyBody = "Your prayer times, city, and alarms stay strictly on your device. No account, no ads, no tracking.",
    resetAllBtn = "Reset All Settings",
    resetDialogTitle = "Reset all settings?",
    resetDialogBody = "Your custom prayer times and city will return to defaults.",
    resetConfirmBtn = "Reset",
)

val LocalMuqimeStrings = staticCompositionLocalOf { BnStrings }
