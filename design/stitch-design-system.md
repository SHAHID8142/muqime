---
name: "MUQIME — Bangla-First Vibrant Sanctuary"
description: "Bangla-first modern, colorful, warm consumer learning design system for the MUQIME Android Salah app (360px viewport)."
---

## Overview

MUQIME ("Vibrant Sanctuary") is a Bangla-first (`lang="bn"`), warm, dignified, human-crafted Android learning app for Salah, Wudu, and daily recitations. Built around a soft botanical off-white canvas (`#F5F7F5`), pure white floating cards (`#FFFFFF`), Deep Forest Pine (`#123524`), and Signature Vibrant Lime (`#A8EA3B`) — paired with a Deep Forest Obsidian (`#0C1410`) dark mode for Settings — the interface feels airy, book-inspired, and effortlessly scannable.

**Mandatory Anti-Slop & Zero-Nesting Rules:**
- **Zero nested cards:** Never place a card, tinted box, or bordered container inside another card. Maximum surface depth is strictly 1 layer (`Canvas -> Single Card` or `Full-bleed Canvas` directly).
- **No outer wrapper cards on lesson, quiz, audio, or settings screens:** Let content breathe edge-to-edge directly on the canvas using generous vertical whitespace (`20px–28px`) instead of boxes and dividers.
- **No harsh 1px wireframe borders:** Separate surfaces with gentle tonal contrast (`#F5F7F5` canvas vs `#FFFFFF` card) and ultra-soft ambient shadows (`0 4px 18px rgba(18,53,36,0.05)`).
- **High-contrast lime & forest pairing:** Pair Signature Vibrant Lime (`#A8EA3B`) with dark forest ink (`#0E291B`) for primary CTAs. Pair Deep Forest Pine (`#123524`) with **crisp white (`#FFFFFF`)** text for calm secondary badges and active toggles.

## Colors

The palette pairs a soft botanical canvas (`#F5F7F5` / `#F4F7F4` / `#F7F9F7`) and pure white floating cards (`#FFFFFF`) with Deep Forest Pine (`#123524`) and Signature Vibrant Lime (`#A8EA3B`). Unit cards and lesson headers use soft pastel gradients (`Sky Aqua`, `Sunlight Peach`, `Lime-Sage`) only as standalone cards or full-bleed headers—never nested. Settings uses Deep Forest Obsidian (`#0C1410`) with `#16221C` standalone floating pill rows.

```yaml
colors:
  light:
    primary: "#A8EA3B"
    on-primary: "#0E291B"
    brand-pine: "#123524"
    on-brand-pine: "#FFFFFF"
    surface: "#F5F7F5"
    surface-soft: "#F4F7F4"
    surface-warm: "#F7F9F7"
    on-surface: "#12291E"
    surface-card: "#FFFFFF"
    on-surface-card: "#12291E"
    surface-recessed: "#E8EEE9"
    on-surface-recessed: "#12291E"
    secondary-text: "#4A5E53"
    body-serif: "#3B4F44"
    muted-text: "#556B5F"
    muted-serif: "#52665B"
    track: "#DCE5DE"
    track-soft: "#E4ECE5"
    lime-tint: "#E7F9C8"
    badge-lime: "#EAF9D6"
    badge-sage: "#ECFAD8"
    on-badge-sage: "#1E4D2B"
    on-recite-ready: "#1E6B38"
    on-recite-link: "#1F5C3A"
    badge-peach: "#FDECE7"
    on-badge-peach: "#A6361D"
    badge-aqua: "#E4F5FA"
    on-badge-aqua: "#0F4C5C"
    destructive: "#B91C1C"
    unit-aqua-start: "#E4F5FA"
    unit-aqua-end: "#CCEEFA"
    unit-peach-start: "#FFF1DE"
    unit-peach-end: "#FDE0BA"
    unit-sage-start: "#ECFAD8"
    unit-sage-end: "#D9F4B4"
  dark:
    surface: "#0C1410"
    on-surface: "#F3F7F4"
    surface-card: "#16221C"
    on-surface-card: "#F3F7F4"
    muted-text: "#7B9184"
    section-label: "#88A092"
    value-text: "#A8C0B2"
    primary: "#A8EA3B"
    on-primary: "#0C1410"
    destructive: "#F28B82"
    track: "#26382F"
```

## Typography

Primary UI language is **Bangla (`lang="bn"`)**. Render all visible Bangla text in a dignified, book-inspired serif system using Google Fonts **Noto Serif Bengali** (`400, 500, 600, 700`), paired with **Source Serif 4** (`400, 500, 600, 700`) for English/Latin text, and **Amiri** (`400, 700`) for Arabic recitation calligraphy.

**Critical Bangla Serif Rendering Rules:**
- **No fake bold:** Enforce `font-synthesis: none` so browsers only use real loaded static weights (`400`, `500`, `600`, `700`).
- **Zero tracking:** Keep `letter-spacing: 0px` strictly on all Bangla text so matra and juktakkhor never split.
- **Generous Bangla line-height (1.45 to 1.65):** Upper/lower vowel signs (kar/fola) never clip.

Icons: Lucide — render crisp outline icons (`1.75px` stroke).

```yaml
typography:
  serif-greeting:
    fontFamily: "Noto Serif Bengali, Source Serif 4"
    fontSize: 21px
    fontWeight: 700
    lineHeight: 1.45
    letterSpacing: 0px
  serif-hero:
    fontFamily: "Noto Serif Bengali, Source Serif 4"
    fontSize: 19px
    fontWeight: 700
    lineHeight: 1.45
    letterSpacing: 0px
  serif-section:
    fontFamily: "Noto Serif Bengali, Source Serif 4"
    fontSize: 16px
    fontWeight: 600
    lineHeight: 1.45
    letterSpacing: 0px
  serif-unit:
    fontFamily: "Noto Serif Bengali, Source Serif 4"
    fontSize: 14.5px
    fontWeight: 600
    lineHeight: 1.65
    letterSpacing: 0px
  serif-step-title:
    fontFamily: "Noto Serif Bengali, Source Serif 4"
    fontSize: 20px
    fontWeight: 700
    lineHeight: 29px
    letterSpacing: 0px
  serif-step-body:
    fontFamily: "Noto Serif Bengali, Source Serif 4"
    fontSize: 15.5px
    fontWeight: 400
    lineHeight: 26px
    letterSpacing: 0px
  serif-recite-title:
    fontFamily: "Noto Serif Bengali, Source Serif 4"
    fontSize: 17px
    fontWeight: 600
    lineHeight: 24px
    letterSpacing: 0px
  serif-quiz-option:
    fontFamily: "Noto Serif Bengali, Source Serif 4"
    fontSize: 15.5px
    fontWeight: 500
    lineHeight: 24px
    letterSpacing: 0px
  serif-settings-title:
    fontFamily: "Noto Serif Bengali, Source Serif 4"
    fontSize: 22px
    fontWeight: 700
    lineHeight: 31px
    letterSpacing: 0px
  arabic-display:
    fontFamily: "Amiri"
    fontSize: 28px
    fontWeight: 600
    lineHeight: 46px
    letterSpacing: 0px
```

## Layout & App-Shell Architecture

Designed for a `360px` Android mobile viewport with `18px–20px` horizontal screen padding (`24px` on open lesson/recitation stage) and `20px–24px` vertical breathing room between sections (staying on the 4px grid).

**14-Screen Final Android Flow:**
- **Destination Tabs (shared 56px 4-tab bottom nav: `শিখুন` | `কোরআন` | `অডিও` | `সেটিংস`):**
  1. `Home — Salah Learning Path` (`screens/home-salah-learning-path/HomeSalahLearningPath.html`): Greeting + 7-day streak strip + Sky Aqua hero card (`"২ / ৫ ধাপ সম্পন্ন"`) + `"সকল ইউনিট"` + `"দ্রুত অনুশীলন"` (Recitation, Quiz, Prayer Times) + `"আল-কোরআন ও তিলাওয়াত"` card + `"আজকের সুন্নাহ"` card.
  2. `Al-Quran — Surah & Juz List` (`screens/quran-home/QuranHome.html`): Last-read hero card (`"সুরা আল-মুলক • আয়াত ১৪ / ৩০"`) + interactive `সুরা`, `পারা`, and `সংরক্ষিত` tabs.
  3. `Offline Audio Library` (`screens/audio-library/AudioLibrary.html`): Category filter chips (`"সকল"`, `"রুকু ও সিজদা"`, `"তাশাহহুদ"`, `"দোয়া"`) + 5 standalone offline audio rows linking to the Recitation player.
- **Unit 1 — Wudu & Quiz Flow:**
  4. `Unit 1 — Wudu Lesson Step` (`screens/wudu-lesson-step/WuduLessonStep.html`): Edge-to-edge Sky Aqua header with seamless clay bowl artwork + open Bangla explanation + key points + expandable Fiqh note + `"পরবর্তী কুইজ →"`.
  5. `Interactive Unit Quiz — Answer Feedback State` (`screens/unit-quiz-feedback/UnitQuizFeedback.html`): Open question prompt + 4 interactive standalone option pills (`data-quiz-option`) + dynamic answer feedback bottom sheet.
  6. `Unit 1 Mastery — Quiz Complete` (`screens/quiz-completion/QuizCompletion.html`): Celebratory trophy stage + score & streak cards + earned badge row + `"ইউনিট ২ শুরু করুন →"`.
- **Unit 2 — Daily Prayers & Salah Posture Flow:**
  7. `Daily Prayers — Unit 2` (`screens/daily-prayers-unit/DailyPrayersUnit.html`): Warm Sunlight Peach header + 5 standalone Fajr-to-Isha prayer cards (`ফজর`, `যোহর`, `আসর`, `মাগরিব`, `এশা`).
  8. `Dhuhr Prayer — Rak'at & Guide` (`screens/prayer-guide-detail/PrayerGuideDetail.html`): Warm Sunlight Peach header + 4 standalone Rak'at breakdown cards (`সুন্নত`, `ফরজ`, `নফল`) + Niyyah note + `"ধাপে ধাপে শিখুন →"`.
  9. `Interactive Lesson Step Card — Salah Posture` (`screens/lesson-step-qiyam/LessonStepQiyam.html`): Edge-to-edge Sunlight Peach Qiyam illustration + open Bangla explanation + interactive Ikhtilaf drawer (`#ikhtilaf-sheet`) + sticky navigation footer.
  10. `Salah Recitation & Offline Audio Card` (`screens/lesson-recitation-audio/LessonRecitationAudio.html`): Open Amiri Arabic calligraphy + `"নূরানি | উসমানি"` script toggle + interactive Play/Pause & speed controls + source reference drawer.
- **Al-Quran Reader & Tajweed Flow:**
  11. `Al-Quran — Surah Reader` (`screens/quran-reader/QuranReader.html`): Open Bismillah banner + `Amiri` Arabic verses + Bangla transliteration/meaning + `নূরানি | উসমানি` toggle + sticky mini audio player.
  12. `Quran — Tajweed & Makhraj Guide` (`screens/quran-tajweed-guide/QuranTajweedGuide.html`): Warm Sunlight Peach header + 4 standalone Tajweed rule cards (`গুন্নাহ`, `কলকলাহ`, `মদ্দে তবয়ী`, `ইদগাম`).
- **Prayer Times & Settings:**
  13. `Prayer Times & Azan Setup` (`screens/prayer-times/PrayerTimes.html`): City switcher + Sky Aqua next-prayer countdown card + 5 daily prayer rows with individual `আজান চালু` / `নীরব` toggles + calculation method selector.
  14. `Settings & Preferences` (`screens/settings-preferences/SettingsPreferences.html`): Deep Forest Obsidian dark mode (`#0C1410`) with standalone `#16221C` preference rows, interactive cycling selectors, Ikhtilaf toggle, Prayer Times link, and local data reset.

**Build Handover Notes:**
- All visual tokens live in `tailwind.config.js` and reusable UI primitives live in `components/*.html`.
- Keep all Bangla copy in `Noto Serif Bengali` (weights `400, 500, 600, 700`), `font-synthesis: none`, `letter-spacing: 0px`, and `Amiri` for Arabic.
- App is 100% offline-first (no auth/tracking); persist user preferences, streaks, bookmarks, and Azan toggles locally on device.

```yaml
spacing:
  xs: 4px
  sm: 8px
  md: 12px
  base: 16px
  lg: 20px
  xl: 24px
  2xl: 28px
```

## Elevation & Depth

Strictly 1-layer surface depth (`#F5F7F5` canvas -> `#FFFFFF` floating card or standalone pastel unit card; `#0C1410` dark canvas -> `#16221C` pill row with subtle `rgba(255,255,255,0.06)` top highlight). Surfaces separate through gentle tonal contrast and ultra-soft ambient shadows (`0 4px 18px rgba(18,53,36,0.05)`) rather than 1px wireframe borders.

## Shapes

Generous, friendly curvature: `32px` (`rounded-header`) for full-width pastel lesson/unit headers, `28px` (`rounded-sheet`) for bottom feedback sheets, `24px` (`rounded-card`) for floating white cards, `22px` (`rounded-unit`) for standalone unit cards, `20px` (`rounded-deck`) for media frames and rhythm strip, `18px` (`rounded-quiz-option`) for quiz options and settings rows, `16px` (`rounded-group`) for compact practice tiles, and `9999px` (`rounded-full`) for full-pill buttons, circular icon buttons, segmented pills, and status badges.

```yaml
rounded:
  group: 16px
  quiz-option: 18px
  deck: 20px
  unit: 22px
  card: 24px
  sheet: 28px
  header: 32px
  full: 9999px
```

## Motion & Micro-interaction

Quiet, springy feedback with `140ms` ease-out transitions on pill presses, toggles, and option selection, and `200ms` cubic-bezier transitions for expandable drawers.

```yaml
motion:
  state-change:
    duration: 140ms
    delay: 0ms
    timingFunction: ease-out
  accordion-toggle:
    duration: 200ms
    delay: 0ms
    timingFunction: cubic-bezier(0.2, 0, 0, 1)
```

## Voice & Content Strategy

Warm, respectful, natural Bangla copy (`"ধাপ ৩ / ৭"`, `"প্রশ্ন ২ / ৫"`, `"১ / ৫ ওয়াক্ত সম্পন্ন"`). Keep Arabic terms accurate and clear with gentle Bangla explanations.
