# BUILD-STATE — MUQIME

> Hot record: read this first on resume. Update at every phase/chunk transition.

- **Platform:** Native Android (Kotlin + Jetpack Compose + Material 3, `minSdk 26`, `targetSdk 36`)
- **Preserved Prototype:** Expo SDK 58 prototype archived at commit `3dc4444` / tag `sads-checkpoint-expo-v1`
- **Archetype:** `mobile-app` (`sads-nonweb` + `sads-foundations` + `sads-components` + `sads-flows`)
- **Current Phase:** Goal 2 Complete (Chunks 1–5) — **Phase 1–3 Full Offline Salah Curriculum (`Wudu`, `Fard + Masbuq`, `Sunnah`, `Witr + Qunoot`, `Nafl + Istikhara`, `Eid & Janazah`, `Surah & Dua Audio`)**
- **Last Verified Checkpoint:** `sads-checkpoint-chunk5-witr-nafl-janazah-20261228` (`./gradlew testDebugUnitTest lintDebug assembleDebug assembleStaging` + `Lint total=31, errors=0` + live `emulator-5554` QA across Units 1–5 verified)
- **Latest Audit Release:** `v0.12.0-audit` (`versionCode = 12`, GitHub Releases — `SHAHID8142/muqime`)
- **Check Command:** `./gradlew testDebugUnitTest lintDebug assembleDebug`

---

## Completed Milestones (Goal 1 + Qibla + Persistent Notifications)

1. **Native Android Foundation, Brand Identity & Design System** — Warm Sanctuary (Light) + Deep Mineral Obsidian (Dark), `shadowElevation = 0.dp` + `1.dp` hairline borders, Bangla default + English dual-language mode, 100% Bengali digits in BN mode, Text Size scaling, official `مقيم` brand SVG kit (`brand/` + `BRAND_GUIDELINES.md`), Adaptive Launcher Icon (+ Android 13+ monochrome), custom `م` notification glyph (`ic_notif_muqime.xml`), and native Android 12+ Light/Dark SplashScreen (`androidx.core:core-splashscreen:1.2.0`).
2. **Prayer Times + Exact Adhan Alarms + Cinematic Locked Notification** — Offline `adhan-java` (Karachi / Bangladesh default, Hanafi Asr), Hero Sun/Moon arc card, GPS & manual 64-district selector, Mosque/Jamaat offset, scrollable wheel + system alarm & Islamic ringtone picker, Jummah (`জুমাবার`) card, Stop/Snooze alarm notification actions, and redesigned foreground `OngoingPrayerService` persistent notification (Sanctuary emerald hero banner, dynamic waqt clay icon, live-ticking `<Chronometer>`, waqt progress bar, 5-prayer sculpted glass pill strip with passed-prayer dimming).
3. **Friend-Audit Staging & In-App Updater** — `staging` (`-audit`) build variant checking GitHub Releases `version.json` (`v0.2.0-audit` → `v0.6.0-audit`).
4. **Multi-Calendar Browser** — Tri-date grid (Arabic/Hijri, English, Bangla/বঙ্গাব্দ in harmonized mineral tones), Fri/Sat weekends & Bangladesh national/Islamic holidays, and scrollable Year/Month/Day jump sheet.
5. **Qibla Compass (`feature/qibla/`)** — Hardware-inspired Islamic compass dial with real 3D Kaaba icon (`kaaba_qibla_clay.webp`), `GeomagneticField` declination, 2-axis tilt level crosshair, and haptic Qibla lock.
6. **Home, More, Navigation & Learn Canvas Polish (`sads-checkpoint-ui-polish-20261228`)** — Restored Home `PrayerHeroCard` (Luminous Edge Glow), bespoke radial Qibla & full-month Bangla Tri-Date cards, authentic Light & Dark `ic_brand_logo` vectors, opaque Shared-Axis navigation transitions, standalone Home/More push routes with active-tab reselection reset on `শিখুন`, open canvas `More` & `LearnHub` lists, and 9 unique Unit 1–2 illustrations integrated into `lessons.json`.

---

## Active Milestone (Goal 2 — Home Hub, 4-Tab Nav & Complete Salah Academy)

Per `AGENTS.md` §2 & `docs/MVP_SALAH_SCOPE.md`:
- **Navigation & Home Architecture (`feature/home/`, `feature/more/`, `MainActivity.kt`):** Dedicated **হোম (Home)** Sanctuary Dashboard (live next-prayer hero, 1-tap Qibla & Calendar tools, Continue Learning + Surah/Dua shortcuts) + 4-tab Material 3 bottom bar (**হোম · নামাজ · শিখুন · আরও**) + real `NavHost` child routes (`qibla`, `calendar`, `settings`, `learn_lesson/{id}/{step}`, `learn_quiz/{unitId}`) with Shared-Axis X slide transitions and hoisted per-category `LazyListState` scroll preservation on Back.
- **Sanctuary Academy Learn Hub (`feature/learn/`):** Organized sticky category tabs (**সব কোর্স · ওযু ও পবিত্রতা · নামাজের নিয়ম · সূরা লাইব্রেরি · দোয়া ও তাসবিহ**), 1-tap direct Surah & Dua library access, 3 complete Units (14 lessons, 58 steps, 15 quiz questions — zero `[PLACEHOLDER]` text in app UI), 7 faceless 2D Salah posture diagrams (`pose_takbir`..`pose_salam`), and celebratory completion cards (`lesson_complete_trophy_clay`).
- **Surah & Dua Study, Indo-Pak Mushaf & Offline Audio UX (`SurahStudyView.kt`, `DuaStudyView.kt`, `SurahAudioPlayer.kt`):** Authentic Bangladesh **Indo-Pak / Hafezi Mushaf** (`DigitalKhattIndoPak.otf`, SIL OFL 1.1) as default with live 1-tap toggle to **Uthmani / Madani** (`amiri_quran.ttf`, SIL OFL 1.1), native `۝١` / `﴿١﴾` ayah marks, paired Ayah & Dua cards, **উচ্চারণ** toggle, 3 active-recall modes (`পড়ুন / মুখস্থ / অর্থ পরীক্ষা`), live `অ− / অ+` font sizing, 3-repeat Hifz counter (`পড়া ০/৩`), and native `MediaPlayer` Ayah & Full-Surah audio player (**Sheikh Al-Husary**, `ar.husary`) with `০.৭৫× / ১×` speed, `১× / ৩× / ∞` Hifz repeat, and 1-tap permanent offline Surah caching (`filesDir/quran_audio/`).
- **Safety Gate:** `content_status: "draft_curated"`, `scholar_verified: false` (hard-locked until human Alim sign-off via `docs/SCHOLAR_REVIEW_PACK.md`). Unit 1–2 rulings sourced from Quran 5:6, *Nur al-Idah* / SeekersGuidance / Darul Ifta with respectful comparative Ikhtilaf notes across all 6 mandatory points; Unit 3 holds 11 Surahs + Ayatul Kursi (56 ayahs) + 19 Hisnul Muslim duas verified 100% against bundled font OpenType `cmap` tables.
