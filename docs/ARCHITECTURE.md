# MUQIME — System Architecture Specification

> **Applies to:** Native Android only (`minSdk 26`, `targetSdk 36`). Web/PWA, iOS, and desktop are out of scope (owner pivot 2026-12-27; earlier Expo SDK 58 prototype preserved at Git tag `sads-checkpoint-expo-v1`).  
> **Primary Constraint:** Maintained by a non-coder founder using AI coding agents. Simplicity, strict typing, automated verification, and strict modular boundaries take priority over clever abstractions.

---

## 1. Architectural Principles

1. **Local-First & Zero-Backend:** The app must run 100% offline with zero cloud servers, zero user accounts, and zero recurring infrastructure cost.
2. **Strict Code/Content Separation:** Application logic (`src/`) and religious content (`content/`) are strictly isolated. UI components consume content exclusively through typed repository interfaces—never hardcoded strings inside components.
3. **Modular Feature-First Design:** Each Islamic domain (`salah`, future `dua`, `quran`, `hifz`, `hadith`) lives in an isolated feature module so adding a new module never destabilizes an existing shipped feature.
4. **Native Android Reliability First:** Use first-party Android APIs (`AlarmManager`, `WorkManager`, foreground Adhan audio service, Room/DataStore, `Glance` widgets) without cross-platform wrapper friction.
5. **Automated Guardrails for Non-Coder Maintainability:** Strict Kotlin compiler checks, Android Lint (`lintDebug`), unit tests (`testDebugUnitTest`), and JSON schema/`scholar_verified` gates act as the primary safety net against AI-introduced regressions.

---

## 2. Locked Technology Stack

*(Exact dependency versions must be verified from Google Maven / Maven Central at project initialization—never hardcode outdated versions from memory.)*

| Layer | Technology | Rationale |
| :--- | :--- | :--- |
| **Language & UI** | Kotlin + Jetpack Compose + Material 3 Expressive (`androidx.compose.material3`) | First-party Android 15/16 UI, Material You dynamic colors, smooth 120Hz motion, native sheets/clocks/widgets. |
| **Navigation** | Navigation Compose (`androidx.navigation:navigation-compose`) | Type-safe single-activity bottom-bar & sheet navigation with predictive back support. |
| **Prayer Math** | `com.batoulapps.adhan:adhan` (`adhan-java`) | Official Batoul Apps offline astronomical prayer-time engine matching Islamic calculation methods & Hanafi/Shafi Asr. |
| **Alarms & Background** | `AlarmManager` (`setAlarmClock` / exact alarms) + `WorkManager` + Foreground Service | Reliable Fajr–Isha & Jummah Adhan/notification delivery across Doze and OEM battery savers. |
| **Persistence** | Jetpack DataStore (preferences/alarms) + Room (v2.0+ Salah/Quran/Hadith content) | Official offline-first Android storage with zero cloud dependency. |
| **Friend-Audit Distribution (`staging`)** | Signed `staging` APK (`assembleStaging`) + GitHub Releases `version.json` In-App Updater | Lets friends install & test APKs directly and get 1-tap dev updates; completely stripped from `playStore` (`release`) builds per Google Play policy. |
| **Content Safety** | Bundled `assets/content/` JSON + Kotlin unit-test `scholar_verified` guard | Enforces strict religious content schemas and blocks unverified content in production builds. |

---

## 3. Repository & Folder Structure

When the Expo project is initialized, the codebase must follow this exact structure:

```text
muqime/
├── AGENTS.md                     # Master AI agent operating rules & guardrails
├── README.md                     # Public overview & roadmap
├── LICENSE                       # GPL-3.0
├── docs/                         # Architecture, scope, schemas, design system
│   ├── ARCHITECTURE.md
│   ├── MVP_SALAH_SCOPE.md
│   ├── CONTENT_SCHEMA.md
│   └── DESIGN_SYSTEM.md
├── content/                      # ISOLATED religious content (JSON + verified media)
│   ├── schemas/                  # Zod validators for all content files
│   ├── salah/                    # v1.0 Salah curriculum, steps, quizzes, recitations
│   │   ├── wudu.json
│   │   ├── fard-prayers.json
│   │   └── recitations.json
│   └── audio/                    # Compressed offline M4A/MP3 recitations (v1.0 bundled)
├── assets/                       # App icons, fonts (Bangla, Indo-Pak, Uthmani), illustrations
├── app/                          # Expo Router screens ONLY (thin wrappers, no business logic)
│   ├── _layout.tsx               # Root layout, font loading, theme & preferences provider
│   ├── index.tsx                 # Home / Learning Path entry
│   ├── learn/                    # Interactive lesson & quiz screens
│   └── settings.tsx              # Language (BN/EN), Script (Indo-Pak/Uthmani), Fiqh toggle
└── src/
    ├── design-system/            # Theme tokens, typography primitives, reusable UI components
    ├── core/
    │   ├── i18n/                 # Typed BN/EN UI strings
    │   ├── storage/              # StorageAdapter interface + AsyncStorage implementation
    │   ├── audio/                # Cross-platform AudioPlayer service
    │   ├── preferences/          # User settings store (language, script, fiqh school, theme)
    │   └── content-guard/        # Build/runtime filter blocking unverified content in production
    └── features/                 # Strictly isolated domain modules
        └── salah/                # v1.0 feature module
            ├── components/       # Salah-specific UI (StepCard, QuizCard, IkhtilafDrawer)
            ├── hooks/            # Lesson state, progress hooks
            ├── repository/       # ContentRepository & ProgressRepository for Salah
            └── types/            # Domain TypeScript types

---

## 4. Content Guard & Validation

- Religious content lives only in `content/` as JSON, consumed through typed repositories; components never hardcode Arabic text, duas, or fiqh explanations.
- Zod schemas (`content/schemas/`) validate every content file in CI via `npm run validate:content`; strict mode rejects unknown keys.
- Production builds hard-fail if any shippable item has `"scholar_verified": false` or `"content_status": "placeholder"` (`validate-content --production`). Agents never flip verification flags or invent reviewer/source values — human-only (see `AGENTS.md` §2 and `docs/CONTENT_SCHEMA.md`).
- Referential integrity (every `recitation_id` and audio `asset_key` resolves) and the 8 MB offline-audio budget are enforced by the same validation script.

## 5. Storage, Progress & Migration

- v1.0 persistence is `AsyncStorage` behind a `StorageAdapter` interface (Android + Web `localStorage`), storing preferences and Salah progress only — no account, no server, no telemetry.
- Stored data is versioned (`schemaVersion`); every schema change ships a tested migration from the previous version, and content IDs are stable so progress never orphans silently.
- Local data is lost on uninstall; the app must say so plainly in Settings. Optional JSON backup/export is a v1.1+ decision, not v1.0 scope.
- `expo-sqlite`/IndexedDB is introduced only when a later module (full Quran/Hadith search) needs it, behind the same repository layer.

## 6. CI & Verification Gates

Before any task is reported done (see `AGENTS.md` §7): `npx tsc --noEmit`, `npm run lint`, `npm run validate:content` (plus `--production` before release), `npm test`, `npx expo export --platform web`, and an Android bundle check. A check that cannot run is reported as skipped with the reason — never as passed. SADS gate evidence and owner approval are recorded in `docs/BUILD-STATE.md`; the builder never self-approves a gate.

## 7. Release Notes (decisions still open)

Store listing, privacy policy/Data Safety declarations, support URL, crash-reporting choice (zero-telemetry principle vs. crash visibility), signing/EAS pipeline, and distribution costs are Ship-phase decisions recorded in `docs/DECISIONS.md` before any public release. "Zero-cost" describes the app for users (no ads/paywall/tracking); distribution itself has real costs that must be named plainly before launch.
