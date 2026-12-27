# BUILD-STATE — MUQIME

> Hot record: read this first on resume. Update at every phase/chunk transition.

- **Platform:** Native Android (Kotlin + Jetpack Compose + Material 3, `minSdk 26`, `targetSdk 36`)
- **Preserved Prototype:** Expo SDK 58 prototype archived at commit `3dc4444` / tag `sads-checkpoint-expo-v1`
- **Archetype:** `mobile-app` (`sads-nonweb` + `sads-foundations` + `sads-components` + `sads-flows`)
- **Current Phase:** Goal 2 In Progress — **Salah Lessons & Surah Hifz UX (`feature/learn/`)**
- **Latest Audit Release:** `v0.6.0-audit` (`versionCode = 6`, GitHub Releases)
- **Check Command:** `./gradlew testDebugUnitTest lintDebug assembleDebug`

---

## Completed Milestones (Goal 1 + Qibla + Persistent Notifications)

1. **Native Android Foundation & Design System** — Warm Sanctuary (Light) + Deep Mineral Obsidian (Dark), `shadowElevation = 0.dp` + `1.dp` hairline borders, Bangla default + English dual-language mode, 100% Bengali digits in BN mode, Text Size scaling.
2. **Prayer Times + Exact Adhan Alarms + Locked Notification** — Offline `adhan-java` (Karachi / Bangladesh default, Hanafi Asr), Hero Sun/Moon arc card, GPS & manual 64-district selector, Mosque/Jamaat offset, scrollable wheel + system alarm & Islamic ringtone picker, Jummah (`জুমাবার`) card, Stop/Snooze alarm notification actions, and foreground `OngoingPrayerService` persistent 5-prayer status bar.
3. **Friend-Audit Staging & In-App Updater** — `staging` (`-audit`) build variant checking GitHub Releases `version.json` (`v0.2.0-audit` → `v0.6.0-audit`).
4. **Multi-Calendar Browser** — Tri-date grid (Arabic/Hijri, English, Bangla/বঙ্গাব্দ in harmonized mineral tones), Fri/Sat weekends & Bangladesh national/Islamic holidays, and scrollable Year/Month/Day jump sheet.
5. **Qibla Compass (`feature/qibla/`)** — Hardware-inspired Islamic compass dial with real 3D Kaaba icon (`kaaba_qibla_clay.webp`), `GeomagneticField` declination, 2-axis tilt level crosshair, and haptic Qibla lock.

---

## Active Milestone (Goal 2 — Salah Lessons `feature/learn/`)

Per `AGENTS.md` §2 & `docs/MVP_SALAH_SCOPE.md`:
- **Curriculum Hub + Player + Quizzes:** 3 Units, 12 lessons, `HorizontalPager` swipeable lesson flow with `BackHandler`, 3 Unit Mastery Quizzes, and persisted local progress (`LearnProgressStore`).
- **Surah Study, Indo-Pak Mushaf & Offline Audio UX (`SurahStudyView.kt`, `SurahAudioPlayer.kt`):** Authentic Bangladesh **Indo-Pak / Hafezi Mushaf** (`DigitalKhattIndoPak.otf`, SIL OFL 1.1) as default with live 1-tap toggle to **Uthmani / Madani** (`amiri_quran.ttf`, SIL OFL 1.1), native `۝١` / `﴿١﴾` ayah marks, paired Ayah-by-Ayah cards, **উচ্চারণ** (Pronunciation) toggle + mandatory *"অডিও শুনে শেখা উত্তম"* notice, 3 active-recall modes (`পড়ুন / মুখস্থ / অর্থ পরীক্ষা`), live `অ− / অ+` font sizing, 3-repeat Hifz counter (`পড়া ০/৩`), and native `MediaPlayer` Ayah & Full-Surah audio player (**Sheikh Al-Husary**, `ar.husary`) with `০.৭৫× / ১×` speed, `১× / ৩× / ∞` Hifz repeat, and 1-tap permanent offline Surah caching (`filesDir/quran_audio/`).
- **Safety Gate:** 5 Surahs (`1, 108, 112, 113, 114`) imported verbatim from `quran.com` (`indopak`) + `api.alquran.cloud` (`quran-uthmani, bn.bengali, en.sahih, en.transliteration, ar.husary`) with `"scholar_verified": false`; all 25 ayahs' Bangla pronunciation (`বাংলা উচ্চারণ`) slots added to `docs/SCHOLAR_REVIEW_PACK.md` alongside remaining `[PLACEHOLDER]` lessons for human scholar review.
