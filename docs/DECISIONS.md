# MUQIME — Decisions (SADS)

> Recorded once, with why. Supersede, never delete. Newest first.

## 2026-12-27 — Planned Feature Added: Unified Arabic, English & Bengali Calendar
Owner requested adding an interactive **Multi-Calendar** feature so users can browse dates across **Arabic (Hijri)**, **English (Gregorian)**, and **Bengali (বঙ্গাব্দ)** together offline (and check prayer times for any selected date). Recorded in `docs/PROJECT.md` and `docs/BUILD-STATE.md` to build after Prayer Times & Alarms.

## 2026-12-27 — PIVOT: Native Android (Kotlin + Jetpack Compose + Material 3 Expressive) + Staging APK Updater
Owner approved pivoting MUQIME from Expo/React Native to **100% Pure Native Android (Kotlin + Jetpack Compose + Material 3 Expressive)** for maximum Android native quality, exact `AlarmManager` Adhan reliability, Material You dynamic colors, and future `Glance` home-screen widgets. Web/PWA, iOS, and desktop are out of scope; the Expo SDK 58 prototype is preserved at Git tag `sads-checkpoint-expo-v1`. For pre-Play-Store friend testing, `staging` builds generate shareable `.apk` files with an optional GitHub Releases `version.json` in-app updater (strictly isolated to `staging` and excluded from Play Store `release` builds).

## 2026-12-26 — Styling layer: Typed Tokens + React Native StyleSheet (Step 1.2)
Owner approved Typed Tokens (`src/design-system/tokens.ts` generated from `design/tokens.json`) + React Native `StyleSheet` + `expo-linear-gradient` + `@expo-google-fonts/noto-serif-bengali` + `@react-native-async-storage/async-storage` instead of installing NativeWind/RNR for Step 1.2, to avoid Metro/Tailwind friction and keep Android + Web parity fast and strict.

## 2026-12-26 — Components v4.1 & Vibrant Sanctuary tokens approved (Chunk 1.1)
Owner approved `design/components-v4.html` (v4.1) and locked tokens in `design/tokens.json`. Key locked additions over v3: calm dark-mode mineral unit cards (no night glare), focal Sky Aqua / Deep Pine Next-Prayer Hero surface, natural Bangla time-of-day labels (`ভোর/দুপুর/বিকাল/সন্ধ্যা/রাত` — no mixed `AM/PM`), Sunrise informational hairline row, Feature 1 City Picker & Per-Prayer Edit bottom sheets, and all 12 Photoshop-finished clay WebPs (`524 KB` total, all `< 60 KB`, 0 halo warnings). Previous unapproved Expo UI (`app/`, `src/theme/tokens.ts`, `design/components-v3.html`) removed after rescue tag `sads-rescue-pre-v4-20261226`; `src/prayer/calc.ts` preserved.

## 2026-12-25 — Zero budget: friends-first, no Play Store yet
Owner has no budget now and will not list on Google Play yet. First release is for known friends/family to actually use. Deployment must cost 0: web/PWA on GitHub Pages (public repo, free) and/or Android APK built with Expo EAS Free tier (15 Android builds/month) shared directly. Play Store ($25 one-time) and any paid hosting are later decisions. No paid service may be introduced without owner approval.

## 2026-12-25 — Raw assets in repo; agent BG removal is interim only
Founder: agent background removal has visible halo and is NOT final-production quality; use it only to keep work moving. Final assets will be founder-finished manually in Photoshop from the raw files, which are therefore kept in `assets/staging/raw/` in the repo (gitignore exception) so he can fetch them on PC.

## 2026-12-25 — Prayer Times defaults approved; app initialization started
Owner approved starting app initialization with recommended defaults: Karachi calculation method + Hanafi Asr default (changeable in Settings), manual city selection default with GPS optional in Settings, notification sound first (full azan audio later with licensed file). Expo shell initialized (package/app config, theme tokens with system-default, root layout, placeholder home). No calculation logic yet — next small chunk.

## 2026-12-25 — PIVOT: Prayer Times is Feature/Goal 1
Owner decision: the first feature to build is Prayer Times (editable times, per-prayer on/off, full feature set), ahead of Wudu/Salah lessons. This supersedes the earlier v1.0 scope freeze that excluded prayer times. Lessons and other features follow one by one after. Implications to spec before scaffolding: calculation method/madhab settings, location (manual city vs GPS permission), offline calculation, notifications/azan, timezone/DST handling. Next step after assets: app initialization/scaffold for this feature, in small owner-approved steps.

## 2026-12-25 — 3-tier icon & asset system locked
Tier 1 UI icons: lucide-react-native only (strokeWidth 1.75); no Material Symbols, no AI PNG icons — calm M3 Expressive keeps only native ergonomics. Tier 2 spot artwork: soft matte 3D clay, inanimate objects only, transparent WebP <60 KB, <1.5 MB total, dark-mode white-halo check. Tier 3 posture diagrams: faceless, 3-pose PoC (ruku/sujud/tashahhud) + scholar gate, 2D line-art fallback. Google Flow pipeline is human-in-the-loop via assets/staging/ (raw gitignored); agents never place raw generated images in assets/illustrations/. Full spec: docs/ASSET_AND_ICON_GUIDE.md.

## 2026-12-25 — Minimum font 14; adjustable text size in Settings
Owner rule: no text below 14px anywhere (small text was hard to read). Settings must offer text size in three steps — Default / Larger / Largest — for older users who cannot read small text. The choice persists on device and scales app text (respecting system font scale as the floor where the platform provides it).

## 2026-12-25 — No glow, no exaggeration
Owner rule: no glow anywhere (e.g. coloured shadow under play/CTA buttons) and no exaggerated effects — they read as AI slop. MUQIME design must be simplistic, clean, minimal, modern, premium, pure and humanised, like careful human Figma work. Flat buttons; only soft neutral card shadow.

## 2026-12-25 — Components v2 rejected; Stitch language is the lead
Owner rejected the print/manuscript identity (components v2) outright and directed a re-check of his Stitch prototype zip, which he rates far above v1/v2. The Stitch "Vibrant Sanctuary" language (botanical canvas #F5F7F5, white floating cards, lime #A8EA3B pill CTAs, pine #123524, pastel unit cards, serif Bangla, zero nested cards, obsidian dark) is therefore the lead design language. Still not copied blindly: out-of-scope screens and unverified religious content stay quarantined, and invisible fixes (touch targets, contrast, leading) still apply.

## 2026-12-25 — Component sheet v1 rejected as AI slop
Owner judged components v1 generic: no personality, finishing, feel or depth. Do not proceed to screens from v1. Next small step is an identity direction first (what makes MUQIME recognisably itself), owner approves, then components v2.

## 2026-12-25 — Theme: system default, manual override persists
Theme modes are System / Light / Dark. First launch follows the device system mode automatically; if the user manually changes it, that choice persists. Default preference value is `system`, never a hardcoded light/dark.

## 2026-12-25 — Very small steps, one section at a time
Owner rule: work in very small steps. Each chunk is one small section, shown to the owner before the next begins (components first, then one screen at a time). Never build several sections/screens ahead of approval.

## 2026-12-25 — Neither design source is final; combine both
Owner rule: neither `docs/DESIGN_SYSTEM.md` nor the Google Stitch demo prototype is final. The final design system will be a better, anti-AI-slop combination of both, owner-approved after comps. Prototypes are colour/spacing/theme reference only; their religious content is unverified and never copied into `content/`.

## 2026-12-25 — SADS is the project orchestrator
Owner decision: SADS (`SHAHID8142/shahid-aperio-design-skill`) orchestrates MUQIME work — phase machine, gates, checkpoints, plain-language sign-off. This supersedes the earlier AGENTS.md §6 "no external skill catalog" rule. Lean loading (router + 3–6 skills) still applies; MUQIME guardrails win over generic skill advice.

## 2026-12-25 — Platform scope locked: Android + Web
Android primary, Expo Web/PWA secondary. Native iOS and desktop (including Tauri) out of scope. README/ARCHITECTURE reconciled in Chunk 0. Changing this requires a recorded Pivot.

## Pre-Chunk-0 — Product principles (from README/AGENTS/scope docs)
Free and open source forever (GPL-3.0), no ads/paywall/tracking; offline-first, local-first, no account/backend; scholar authenticity over speed (`scholar_verified` human-only, production hard-fail); Hanafi default with respectful ikhtilaf notes; Bangla-first, Indo-Pak script default; v1.0 scope freeze in `docs/MVP_SALAH_SCOPE.md` (no prayer times/Qibla/Quran reader/accounts/AI chatbot in v1.0).
