# BUILD-STATE — MUQIME

> Hot record: read this first on resume. Update at every phase/chunk transition.

- **Platform:** Native Android (Kotlin + Jetpack Compose + Material 3, `minSdk 26`, `targetSdk 36`)
- **Preserved Prototype:** Expo SDK 58 prototype archived at commit `3dc4444` / tag `sads-checkpoint-expo-v1`
- **Archetype:** `mobile-app` (`sads-nonweb` + `sads-foundations` + `sads-components` + `sads-flows`)
- **Current Phase:** Goal 1 Complete → Starting **Goal 2: Salah Lessons (`feature/learn/`)**
- **Latest Audit Release:** `v0.4.0-audit` (`versionCode = 4`, GitHub Releases)
- **Check Command:** `./gradlew testDebugUnitTest lintDebug assembleDebug`

---

## Completed Milestones (Goal 1)

1. **Native Android Foundation & Design System** — Warm Sanctuary (Light) + Deep Mineral Obsidian (Dark), `shadowElevation = 0.dp` + `1.dp` hairline borders, Bangla default + English dual-language mode, Text Size scaling.
2. **Prayer Times + Exact Adhan Alarms** — Offline `adhan-java` (Karachi / Bangladesh default, Hanafi Asr), Hero Sun/Moon arc card, GPS & manual 64-district selector, Mosque/Jamaat offset, scrollable wheel + system alarm & Islamic ringtone picker, Jummah (`জুমাবার`) card.
3. **Friend-Audit Staging & In-App Updater** — `staging` (`-audit`) build variant checking GitHub Releases `version.json` (`v0.2.0-audit` → `v0.3.0-audit` → `v0.4.0-audit`).
4. **Multi-Calendar Browser** — Tri-date grid (Arabic/Hijri, English, Bangla/বঙ্গাব্দ in harmonized mineral tones), Fri/Sat weekends & Bangladesh national/Islamic holidays, and scrollable Year/Month/Day jump sheet.

---

## Active Milestone (Goal 2 — Salah Lessons `feature/learn/`)

Per `AGENTS.md` §2 & `docs/MVP_SALAH_SCOPE.md`:
- **Curriculum:** 3 Units (Unit 1: Taharah & Wudu, Unit 2: 5 Daily Fard Prayers, Unit 3: Essential Recitations & Audio), Hanafi default + toggleable comparative Ikhtilaf notes.
- **Safety Gate:** Build UI & JSON/asset repository using **explicit `[PLACEHOLDER]` fixtures** (`"scholar_verified": false`, `"content_status": "placeholder"`). Never generate Quran, Arabic, translations, hadiths, or fiqh rulings from model memory.
- **Next Steps:**
  1. Build the **Salah Learning Hub + Lesson Player + Practice Quiz** in `feature/learn/` backed by `assets/content/` placeholder JSON (`scholar_verified: false` banner clearly shown).
  2. Add local progress tracking (DataStore) for completed lessons & quiz checks.
  3. Import scholar-verified datasets & audio before any production Play Store build.
