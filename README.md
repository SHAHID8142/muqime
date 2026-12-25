# MUQIME

An open-source, offline-first, zero-cost Islamic learning and daily companion application.

> **Status:** Pre-development — SADS Chunk 0 (docs reconciled, orchestrator records in `docs/PROJECT.md` + `docs/BUILD-STATE.md`). No app code yet.  
> **Codename:** `MUQIME` *(final public display name/spelling subject to pre-release verification)*  
> **License:** GNU General Public License v3.0 (GPL-3.0)

---

## Vision & Core Principles

Most modern Islamic apps suffer from aggressive paywalls, intrusive ads, user tracking, bloated interfaces, or unverified religious content. **MUQIME** is built as a permanent public-good alternative governed by strict engineering and scholarly standards:

1. **100% Free & Open Source Forever:** No subscriptions, no ads, no paywalls, and no user-tracking telemetry. Licensed under GPL-3.0 so derivative works remain open.
2. **Offline-First & Local-First:** Core learning modules, texts, progress tracking, and downloaded audio work without an internet connection and without requiring an account or cloud backend.
3. **Scholarly Authenticity Over Speed:** Religious text (Quranic verses, duas, hadith references, and fiqh rulings) is **never** generated from AI memory. All content must come from verified primary datasets or curated sources and pass human scholar/hafiz verification (`scholar_verified: true`) before public release.
4. **High-Craft, Minimal UX:** Structured, bite-sized micro-learning flows designed for clarity and daily consistency—never cluttered super-app bloat.
5. **Bangla-First, Globally Accessible:** Built with Bangladesh as the primary launch audience (Bangla default UI + English toggle; Indo-Pak/Noorani Arabic script default + Uthmani/Madani script toggle).

---

## Locked Tech Stack

- **Framework:** Expo (React Native + TypeScript)
- **Routing:** Expo Router
- **Styling:** NativeWind (Tailwind CSS)
- **UI Foundation:** React Native Reusables (RNR, `@rn-primitives/*`) styled with NativeWind, `lucide-react-native` icons — single UI kit, no competing libraries (see `docs/DESIGN_SYSTEM.md`)
- **Data Layer:** Local-first structured storage (JSON content + `AsyncStorage` behind a `StorageAdapter` in v1.0; SQLite/IndexedDB only if a later module needs it)
- **Platform Scope (locked):** **Android (primary) + Expo Web / PWA (secondary)**. Native iOS and desktop (Windows/macOS/Tauri) are **out of scope** unless the owner records a Pivot decision in `docs/DECISIONS.md`.

---

## Phased Feature Roadmap

Features are built strictly one complete module at a time to preserve quality and avoid scope bloat.

- **v1.0 (MVP) — Salah Learning (নামাজ শিক্ষা):**
  - Level 1: Wudu & Purity (step-by-step interactive guide + quizzes)
  - Level 2: 5 Daily Fard Prayers (2, 3, and 4 rak'ah guided interactive learning curve)
  - Level 3: Essential Salah Recitations (Surah Al-Fatihah, short surahs, Tashahhud, Durood, Dua Masurah with offline audio, Arabic text, and Bangla/English meaning)
  - **Fiqh Transparency:** Hanafi school as default for Bangladesh, with clear toggleable notes for authentic scholarly differences (*Ikhtilaf*) backed by citations.
- **v1.1 — Extended Salah:** Witr, Sunnah, Janazah, Eid, Tahajjud, Qasr, and Sajdah Sahw.
- **v2.0+ — Future Modules (Sequential Rollout):**
  - Daily Duas & Adhkar (verified sources)
  - Offline Quran Reader & Audio Player (Indo-Pak & Uthmani scripts)
  - Quran Hifz System (FSRS spaced repetition + word masking + ayah looping)
  - Verified Hadith Collections

---

## Project Documentation

All architectural, content, design, and AI agent rules live in this repository:

- [`docs/INDEX.md`](docs/INDEX.md) — Reading map: what to read first, hot/warm/cold records
- [`docs/PROJECT.md`](docs/PROJECT.md) — Plain-language project record (SADS): what, why, who, defaults, open questions
- [`docs/BUILD-STATE.md`](docs/BUILD-STATE.md) — Current phase/chunk, gate state, next step (SADS)
- [`docs/DECISIONS.md`](docs/DECISIONS.md) — Recorded decisions with reasons (SADS)
- [`docs/LOG.md`](docs/LOG.md) — Append-only work log (SADS)
- [`docs/ARCHITECTURE.md`](docs/ARCHITECTURE.md) — System design, folder structure, and offline data architecture
- [`docs/MVP_SALAH_SCOPE.md`](docs/MVP_SALAH_SCOPE.md) — Exact v1.0 curriculum boundaries and fiqh policy
- [`docs/CONTENT_SCHEMA.md`](docs/CONTENT_SCHEMA.md) — Strict JSON schemas, citation rules, and verification gates
- [`docs/DESIGN_SYSTEM.md`](docs/DESIGN_SYSTEM.md) — Color tokens, Bangla/Arabic typography, and micro-learning UX rules *(draft direction, not final — see status note in file)*
- [`AGENTS.md`](AGENTS.md) — Strict operating rules, critical-review modes, and anti-hallucination guardrails for AI coding agents

> **Design status:** Neither `docs/DESIGN_SYSTEM.md` nor any external prototype (e.g. Google Stitch demo) is final. The final design system will be a better, anti-AI-slop combination of both, approved by the owner after comps (owner rule, 2026-12-25). Prototypes are colour/spacing/theme reference only; their religious content is unverified and must never be copied into `content/`.

---

## Religious Content Safety Notice

No Islamic text, translation, transliteration, or fiqh ruling in this repository should be treated as production-approved unless explicitly marked with `"scholar_verified": true` along with reviewer attribution and primary source references.

---

## License

This project is licensed under the **GNU General Public License v3.0** — see the [LICENSE](LICENSE) file for details.
