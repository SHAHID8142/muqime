# MUQIME — Project Record (SADS)

> Plain-language record. Every agent reads this before planning; the owner approves this summary, never a raw diff.

**You will see/do:** a 100% native Android app (**Kotlin + Jetpack Compose + Material 3 Expressive**) starting with Prayer Times & exact Adhan alarms, followed by step-by-step Bangla Wudu/Salah lessons, essential recitations with offline audio, and short quizzes. No account, no ads, no paywall, works fully offline.
**Data saved:** only on the user's phone — prayer alarm preferences, city/calculation settings, lesson progress, and quiz scores. Nothing leaves the device; uninstall deletes it. (Note: `dev`/`staging` friend-audit APKs can optionally check a public `version.json` on GitHub Releases for 1-tap APK updates; this is stripped from Play Store builds.)
**Why this way:** existing Islamic apps charge, track, and bloat; MUQIME is a free, open-source (GPL-3.0), scholar-verified public good for Bangla-speaking learners first.
**What could break:** religious content accuracy is the whole product. Without a qualified reviewer, verified source datasets, licensed audio/fonts/illustrations, the production gate blocks release no matter how good the code is.

## Classification

- **Archetype:** `mobile-app` · **Track:** Full · **Project Type:** SaaS App (mobile)
- **Phase:** Roadmap (Chunk 0 complete; Contract Lock and Preview not yet done — see `docs/BUILD-STATE.md`)
- **Orchestrator:** SADS (`SHAHID8142/shahid-aperio-design-skill`), owner decision 2026-12-25

## What / why / who

- **What:** Feature/Goal 1 = Prayer Times & Exact Adhan Alarms + **Multi-Calendar (Arabic/Hijri · English/Gregorian · Bengali/বঙ্গাব্দ date browser & date-wise prayer times)**; followed by v1.0 Salah Learning = 3 units, 11 lessons, 3 quizzes (exact boundary: `docs/MVP_SALAH_SCOPE.md`). Anything not listed is out of scope.
- **Why:** a beginner or returning learner reaches confident, accurate Fard prayer without paywalls, ads, tracking, or unverified content.
- **Who:** Bangla-speaking learners in Bangladesh first (Bangla default UI, English toggle; Indo-Pak/Noorani Arabic default, Uthmani toggle; Hanafi default with respectful ikhtilaf notes).
- **Where it lives:** Native Android only (`minSdk 26`, `targetSdk 36`). Web/PWA, iOS, and desktop are out of scope (owner pivot 2026-12-27; earlier Expo SDK 58 prototype preserved at tag `sads-checkpoint-expo-v1`).
- **Stack:** Kotlin 2.x, Jetpack Compose + Material 3 Expressive, Navigation Compose, Room / DataStore, `adhan-java` (Batoul Apps), `AlarmManager` / WorkManager for exact Adhan alarms, and a `staging`-only GitHub Releases APK updater for friend-audit builds. Exact dependency versions verified from Google Maven / Maven Central at setup.
- **Content state:** no verified content yet. UI is built with labelled placeholders only; `scholar_verified` flips are human-only.
- **Design taste:** editorial, calm, premium, anti-AI-slop. Neither `docs/DESIGN_SYSTEM.md` nor any prototype (e.g. Google Stitch demo) is final; the final system is a better combination of both, owner-approved after comps.
- **Backend/CMS:** none. No server, no account, no cloud sync, no AI chatbot — permanently, unless a Pivot is recorded.

## Defaults taken (owner can change)

- Budget/time: not yet stated by owner — default taken: build in gated chunks, no fixed deadline, distribution costs named before Ship.
- Crash reporting vs zero-telemetry: undecided — default taken: no telemetry SDK in v1.0; revisit at Ship with privacy declarations.
- Final public name/spelling `MUQIME`: unverified — default taken: codename until pre-release name/trademark/store check.

## Open questions (owner / scholar pipeline)

1. Who is the qualified reviewer (Alim/Hafiz), and what exactly will they review and sign?
2. Which verified source datasets for Arabic text (Indo-Pak + Uthmani), translations, and citations?
3. Audio reciter + licence; Indo-Pak font licence; posture illustration source/style (including women's posture representation)?
4. Combined design direction approval after 3-screen comps (Home, Lesson, Recitation).
5. Distribution: Play developer account, hosting, support/privacy URLs, and their real costs.
