# MUQIME — Brand Identity & Asset Guidelines

> **Status:** Locked Official Brand System (Approved 2026-12-28)  
> **Master Artwork Rule:** The original Arabic calligraphy geometry in `brand/source/muqime-logo-original.svg` (`مقيم`) and `brand/source/muqime-notification-original.svg` (`م`) is founder-authored artwork and **MUST NEVER be redrawn, traced over with a font, stretched, skewed, or altered without explicit owner approval.**

---

## 1. Brand Identity Overview

**MUQIME (مقيم)** is a distraction-free, offline-first Islamic companion and Salah learning app for Android. Its visual identity pairs timeless architectural Arabic calligraphy (**مقيم** framed beneath a pointed Mihrab dome arch) with a calm **Warm Sanctuary (Light)** and **Deep Mineral Obsidian (Dark)** color language.

- **Master Files (Read-Only Source of Truth):**
  - `brand/source/muqime-logo-original.svg` — Full Arabic wordmark + Mihrab arch (`viewBox="0 0 401.07 367.65"`).
  - `brand/source/muqime-notification-original.svg` — Custom simplified Arabic `م` (Meem) mark for status bars and micro-scale UI (`viewBox="0 0 319 347.35"`).
- **SVG Path Anatomy (Main Logo):**
  - `arch` — Pointed Mihrab dome arch
  - `dots-top` — Two diamond diacritical dots above `ق` (Qaf)
  - `wordmark` — Flowing `مقيم` calligraphy (contains counter-holes on `ق` and `م`; always preserve `nonZero` fill winding)
  - `dots-bottom` — Two diamond diacritical dots below `ي` (Ya)

---

## 2. Official Brand Color System

Synchronized 1:1 with MUQIME's live Compose design tokens (`app/src/main/java/com/muqime/app/core/designsystem/Tokens.kt`) so Launcher → Splash Screen → Home Screen → Notification Panel transition with zero shade mismatch.

| Token Name | Hex | Role |
| :--- | :--- | :--- |
| **Deep Pine** | `#123524` | Primary calligraphy on light surfaces, Adaptive Launcher background, Light primary accents |
| **Deep Sanctuary** | `#0D281B` | Dark hero card depth, deep emerald surfaces |
| **Emerald Arch** | `#1B5E3A` | Mihrab arch on light & soft-tint backgrounds (distinguishes the arch from `#123524` calligraphy) |
| **Signature Lime** | `#A8EA3B` | Arch & diacritical dot accents on dark surfaces (`#123524` / `#0E1010`), active UI highlights |
| **Crisp Lime** | `#8FD926` | Restrained diacritical dot accent on pure white (`#FFFFFF`) |
| **Soft Lime Accent** | `#7EC81C` | Diacritical dot accent on Soft Pale Lime (`#ECF7E3`) |
| **Soft Pale Lime** | `#ECF7E3` | Soft tinted brand cards and editorial backgrounds |
| **Pure White** | `#FFFFFF` | Calligraphy on dark backgrounds, primary light cards |
| **Warm Sanctuary** | `#F5F7F5` | Light app canvas & Light native Splash Screen background |
| **Deep Obsidian** | `#0E1010` | Dark app canvas & Dark native Splash Screen background |

**Forbidden Finishes:** Never apply metallic gold, yellow-gold, unrelated blues, neon glow, drop shadows behind the vector mark, bevels, or arbitrary rainbow gradients.

---

## 3. Logo Variants & Intended Use

All files live in `brand/svg/` and share identical verbatim calligraphy geometry.

| Variant File | Background | Calligraphy | Arch | Diacritical Dots | Primary Use |
| :--- | :--- | :--- | :--- | :--- | :--- |
| `muqime-primary-light.svg` | `#FFFFFF` / `#F5F7F5` | `#123524` | `#1B5E3A` | `#8FD926` | Light Splash Screen, docs, web headers, light print |
| `muqime-primary-dark.svg` | `#123524` / `#0E1010` | `#FFFFFF` | `#A8EA3B` | `#A8EA3B` | Adaptive Launcher Icon, Dark Splash Screen, dark marketing cards |
| `muqime-soft-light.svg` | `#ECF7E3` | `#123524` | `#1B5E3A` | `#7EC81C` | Soft sage feature banners, onboarding cards |
| `muqime-monochrome-black.svg` | Transparent (on light) | `#000000` | `#000000` | `#000000` | B&W print, stamps, Android 13+ monochrome icon mask |
| `muqime-monochrome-white.svg` | Transparent (on dark) | `#FFFFFF` | `#FFFFFF` | `#FFFFFF` | Dark overlays, subtle watermarks |
| `muqime-monochrome-pine.svg` | Transparent (on light) | `#123524` | `#123524` | `#123524` | Single-ink print and small UI wordmark headers |
| `muqime-notification.svg` | Transparent | `#FFFFFF` | — | — | Android status-bar notification icon (`24dp`) |

---

## 4. Clear-Space, Minimum Sizes & Background Compatibility

- **Clear Space:** Maintain an unobstructed margin of at least **`0.2×` logo height** around all four sides of the full `مقيم` + Arch mark (and at least `2dp` optical padding inside `24dp` for the `م` notification icon).
- **Minimum Sizes:**
  - Full Logo (`App logo`): minimum **`40dp`** wide on mobile UI (`120px` in print/marketing). Below `40dp`, switch to the simplified `م` mark (`muqime-notification.svg`).
  - Simplified `م` Mark: tested and crisp down to **`16dp`** (`24dp` Android notification spec with `20dp` live height).
- **Background Rules:**
  - Never place `Primary Light` on dark surfaces or busy photography.
  - Never use `#A8EA3B` Lime Green for the main calligraphy on white backgrounds (fails WCAG contrast).

---

## 5. Incorrect Usage (Strictly Prohibited)

- Do **not** replace the hand-drawn `مقيم` calligraphy with an Arabic computer font.
- Do **not** stretch, compress, rotate, or change the aspect ratio (`401.07 : 367.65`).
- Do **not** move, re-space, or remove the four diamond diacritical dots (`ق` and `ي`).
- Do **not** place the full `مقيم` + Arch wordmark into the `24dp` Android status bar.
- Do **not** use a colored rounded-square app icon as the Android notification small icon.

---

## 6. Android Platform Implementation Rules

### Adaptive Launcher Icon (`minSdk 26`, `targetSdk 36`)
- **Canvas:** `108dp × 108dp` separate `<background>` (`ic_launcher_background.xml`, `#123524`) and `<foreground>` (`ic_launcher_foreground.xml`, Primary Dark geometry).
- **Safe Zone:** Scaled uniformly (`scale = 0.1295`, width `51.94dp`, centered optically at `(54dp, 53dp)`) so both the pointed Mihrab peak (`24.8dp` from center) and bottom-left `م` tail (`32.98dp` from center) stay strictly inside Android's **`66dp` circular safe zone (`33dp` radius)** across Circle, Squircle, Rounded Square, and Teardrop masks.
- **Android 13+ Themed Icons:** `<monochrome android:drawable="@drawable/ic_launcher_monochrome" />` included in `mipmap-anydpi-v26/ic_launcher.xml` and `ic_launcher_round.xml`. (Keep the `-v26` qualifier whenever density fallback PNGs exist in `mipmap-mdpi..xxxhdpi`, so `aapt2` preserves the adaptive XML alongside `-v4` density fallbacks.)
- **Legacy Fallbacks:** Crisp PNGs (`ic_launcher.png`, `ic_launcher_round.png`) provided across `mipmap-mdpi` through `mipmap-xxxhdpi`.

### Android Status-Bar Notification Icon
- Resource: `app/src/main/res/drawable/ic_notif_muqime.xml` (`24dp × 24dp`, pure `#FFFFFFFF` on transparent, `2dp` vertical margin).
- Derived verbatim from `brand/source/muqime-notification-original.svg` (custom Arabic `م` mark).
- System tints automatically for Light & Dark status bars and notification headers. Used by both `OngoingPrayerService` (`PersistentPrayerNotification.kt`) and `PrayerAlarmScheduler.kt`.

### Android 12+ Native Splash Screen
- Powered by `androidx.core:core-splashscreen` (`installSplashScreen()` in `MainActivity.onCreate()` before `super.onCreate()`).
- Light theme (`values/themes.xml`): `#F5F7F5` canvas + `drawable/ic_splash_logo.xml` (`Primary Light` scaled inside `288dp` to stay comfortably within Android 12+'s `160dp` circular mask).
- Dark theme (`values-night/themes.xml`): `#0E1010` canvas + `drawable-night/ic_splash_logo.xml` (`Primary Dark`).
- Zero duplicate Compose splash screens or artificial launch delays.

---

## 7. SVG Export & Repository Directory Map

- Export clean SVGs with explicit `viewBox`, zero embedded raster `<image>` tags, zero stray 0-area anchor paths in Android `VectorDrawable`s, and canonical whitespace between numeric tokens (`26.3 0.36`, never `26.3.36`) for strict `aapt2` compatibility.

```text
brand/
├── BRAND_GUIDELINES.md
├── source/
│   ├── muqime-logo-original.svg              # Untouched master (App logo)
│   └── muqime-notification-original.svg      # Untouched master (Small م logo)
├── svg/
│   ├── muqime-primary-light.svg
│   ├── muqime-primary-dark.svg
│   ├── muqime-soft-light.svg
│   ├── muqime-monochrome-black.svg
│   ├── muqime-monochrome-white.svg
│   ├── muqime-monochrome-pine.svg
│   └── muqime-notification.svg
└── previews/
    ├── primary-light.png
    ├── primary-dark.png
    ├── soft-light.png
    ├── notification-light.png
    ├── notification-dark.png
    ├── brand-sheet-1-logos.png
    └── brand-sheet-2-android.png
```
