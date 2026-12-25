# MUQIME — System Architecture Specification

> **Applies to:** Phase 1 (Android + Web PWA) and future expansion (iOS, Desktop)  
> **Primary Constraint:** Maintained by a non-coder founder using AI coding agents. Simplicity, strict typing, automated verification, and strict modular boundaries take priority over clever abstractions.

---

## 1. Architectural Principles

1. **Local-First & Zero-Backend:** The app must run 100% offline with zero cloud servers, zero user accounts, and zero recurring infrastructure cost.
2. **Strict Code/Content Separation:** Application logic (`src/`) and religious content (`content/`) are strictly isolated. UI components consume content exclusively through typed repository interfaces—never hardcoded strings inside components.
3. **Modular Feature-First Design:** Each Islamic domain (`salah`, future `dua`, `quran`, `hifz`, `hadith`) lives in an isolated feature module so adding a new module never destabilizes an existing shipped feature.
4. **Cross-Platform Parity Without Native Complexity:** Every library chosen for Phase 1 must work cleanly on both **Android** and **Expo Web** without requiring custom native C++/Rust bridges or special web server headers.
5. **Automated Guardrails for Non-Coder Maintainability:** Strict TypeScript, runtime schema validation (`Zod`), and automated CI checks act as the primary safety net against AI-introduced regressions.

---

## 2. Locked Technology Stack

*(Exact package versions must be verified against the latest stable Expo SDK at project initialization—never hardcode outdated versions from memory.)*

| Layer | Technology | Rationale |
| :--- | :--- | :--- |
| **Framework** | Expo (React Native + TypeScript, `strict: true`) | Highest AI agent accuracy; supports Android + Web from one codebase; EAS Build removes local Android SDK/Gradle friction. |
| **Navigation** | Expo Router (file-based routing) | Clean deep-linking for Web URLs and predictable screen structure on Android. |
| **Styling** | NativeWind (Tailwind CSS) | Consumes design tokens consistently across Android and Web; minimizes ad-hoc inline styling drift. |
| **State Management** | Zustand (client/UI state) | Minimal boilerplate, easy for AI agents to reason about cleanly. |
| **Schema Validation** | Zod | Enforces strict religious content schemas and `scholar_verified` gates at build/test time. |
| **Persistence (v1.0)** | `AsyncStorage` behind a `StorageAdapter` interface | Works identically on Android (Expo Go & EAS builds) and Web (`localStorage`) with zero WASM/header issues. |
| **Persistence (v2.0+)** | `expo-sqlite` (mobile) + IndexedDB adapter (web) | Plugged into the existing repository layer when full Quran/Hadith search is introduced. |
| **Audio** | Official stable Expo audio library (`expo-audio` — verify current Expo SDK recommendation at init) | Handles offline local playback for Salah recitations on Android and Web. |
| **i18n** | Lightweight typed dictionary (`bn` default, `en` secondary) | Avoids heavy runtime magic; guarantees every UI string has both Bangla and English keys at compile time. |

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
