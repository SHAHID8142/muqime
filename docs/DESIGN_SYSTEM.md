# MUQIME — Design System, Component Library & UX Craft Specification

> **Status:** Draft direction — **not final** (owner rule, 2026-12-25). Neither this document nor any external prototype (e.g. Google Stitch demo) is the final design system; the final system will be a better, anti-AI-slop combination of both, owner-approved after comps, and this file will be updated in that same chunk. Until then, treat tokens below as the current draft baseline, not a lock.  
> **Platform Priority:** **Android (Primary)** + **Web PWA (Secondary)**. No native Windows/macOS desktop builds.  
> **Rule:** Every screen and component in `app/` and `src/` MUST consume tokens and UI primitives from `src/design-system/`. Raw hex codes, arbitrary font sizes, uncustomized library defaults, and ad-hoc shadows inside feature components are forbidden.

---

## 1. Open-Source Component Library Strategy (Do Not Reinvent Primitives)

Complex interactive UI controls (dialogs, accordions, switches, tabs, toasts, progress indicators) fail accessibility, gesture handling, and keyboard focus when built from scratch. MUQIME adopts a **single foundation library + targeted specialists** approach — never mixing competing UI kits.

### 1.1 Locked Open-Source UI Stack
*(Verify exact latest Expo-compatible package versions at initialization — never hardcode stale versions.)*

| Layer | Open-Source Package | Role in MUQIME |
| :--- | :--- | :--- |
| **Foundation UI (Copy-Paste)** | **React Native Reusables (`RNR`)** + **`@rn-primitives/*`** | Installed directly into `src/design-system/ui/` so AI agents can read and theme every component (`Button`, `Card`, `Accordion`, `Dialog`, `Switch`, `Tabs`, `Progress`, `Badge`, `Separator`) with zero black-box overrides. Works cleanly on both Android and Web. |
| **Styling Engine** | **NativeWind (Tailwind CSS)** | Applies MUQIME semantic tokens uniformly across Android and Web. |
| **Toast Notifications** | **`sonner-native`** (Android) + **`sonner`** (Web) | Wrapped behind a single `src/design-system/toast.ts` + `toast.web.ts` module for subtle local feedback (e.g., progress saved, audio retry). |
| **Icons** | **`lucide-react-native`** | Crisp, uniform open-source stroke icons (`strokeWidth={1.75}`). |

### 1.2 Custom Look + Native Feel Rule
- **Ban Default Library / AI Look:** Never ship default `shadcn`/RNR zinc grays, default border radii, or generic system fonts. Every installed RNR component in `src/design-system/ui/` MUST be wired to MUQIME's color tokens, concentric radius scale, and Bangla/Arabic typography before use.
- **No Competing Kits:** Do NOT install React Native Paper, Tamagui, Gluestack, or web-only kits (`shadcn/ui`, `Radix`, `Vaul`, `Aceternity`, `Magic UI`) alongside RNR.
- **Domain Components Built by Composition:** Islamic-specific UI (`RecitationDeck`, `PostureStepCard`, `IkhtilafDrawer`, `QuizOptionRow`) must be composed from RNR primitives + MUQIME design tokens, never raw unstyled Views.
- **Native Behavior Preserved:**
  - **Android (Primary):** Proper `SafeAreaView` / edge-to-edge status & navigation bar insets, hardware back-button support on lessons/drawers, system dark mode sync, and subtle native haptics (`expo-haptics`).
  - **Web (Secondary):** Clean browser back/forward URLs via Expo Router, full keyboard navigation (`Tab`, `Enter`, `Space`, `Esc`), and clear `:focus-visible` outlines.

---

## 2. Design Commitment (Anti-Slop Pre-Flight)

MUQIME rejects both generic AI SaaS templates (indigo/purple neon gradients, floating blurred orbs, 3-column Lucide icon grids) and cheap Islamic app cliches (noisy arabesque wallpapers behind text, neon green + fake metallic gold gradients, clip-art lanterns/mosques, guilt-tripping streak animations).

1. **Aesthetic Archetype:** *Print-Inspired Editorial meets Quiet Sanctuary*. Generous whitespace, warm paper light mode, deep mineral dark mode, crisp `1px` structural hairlines, zero decorative clutter.
2. **Typography System:** Four strictly separated roles — **Display**, **Bangla/English UI & Reading Body**, **Monospace Metrics** (`tabular-nums`), and **Isolated Dual-Script Arabic** (Indo-Pak default + Uthmani toggle).
3. **Color & Surface Architecture:** Tinted neutral 3-level surface ramp (never pure `#000000` or lifeless gray), strict **60-30-10 ratio**, and a single calm high-intent accent (deep sanctuary pine/emerald).
4. **Signature Structural Details:**
   - **Exposed Step-Index Gutter:** Clean monospace step coordinates (`01 / 07`) and crisp `1px` dividers anchoring each micro-learning card.
   - **Integrated Recitation Deck:** An embedded, tactile audio-and-script panel inside lesson cards (inline play/pause, clean scrub bar, instant `নূরানি` / `উসমানি` toggle, and expandable RNR Accordion Ikhtilaf drawer).

---

## 3. Color Tokens & Surface Physics

### 3.1 Light Mode — Warm Manuscript Paper (Default)
| Token | Hex / Value | Usage |
| :--- | :--- | :--- |
| `--bg-canvas` | `#FAF8F4` | Primary app background (60% viewport) |
| `--bg-surface-1` | `#F3EFE8` | Elevated cards, lesson containers, navigation bar (30%) |
| `--bg-surface-2` | `#EAE4DA` | Pressed/hover states, recessed recitation well, input wells |
| `--border-subtle` | `rgba(24, 24, 22, 0.08)` | Crisp `1px` card & divider hairlines |
| `--border-strong` | `rgba(24, 24, 22, 0.16)` | Focused inputs, active card outlines |
| `--text-primary` | `#181A18` | Primary headlines, Bangla body, Arabic script (WCAG AAA) |
| `--text-secondary` | `#4A4F4B` | Translations, explanations, secondary descriptions (WCAG AA+) |
| `--text-muted` | `#6E746F` | Captions, citations, timestamps, inactive icons (WCAG AA) |
| `--accent-primary` | `#165B45` | Primary CTA buttons, active lesson node, audio play control (<=10%) |
| `--accent-primary-hover` | `#104735` | Pressed/hover state for primary CTA |
| `--accent-tint` | `rgba(22, 91, 69, 0.10)` | Soft highlight surface for active selections & mastery chips |
| `--accent-on-primary` | `#FAF8F4` | Text/icons placed on `--accent-primary` |

### 3.2 Dark Mode — Deep Mineral Obsidian
*(Never use pure `#000000`; use overhead-light `1px` top highlights on elevated cards instead of heavy drop shadows.)*

| Token | Hex / Value | Usage |
| :--- | :--- | :--- |
| `--bg-canvas` | `#0E110F` | Primary dark background |
| `--bg-surface-1` | `#151A17` | Elevated cards (pair with `border-t` `rgba(255,255,255,0.08)`) |
| `--bg-surface-2` | `#1D2420` | Interactive wells, hover/pressed surfaces |
| `--border-subtle` | `rgba(245, 243, 238, 0.08)` | Subtle `1px` hairlines |
| `--border-strong` | `rgba(245, 243, 238, 0.16)` | Focused borders |
| `--text-primary` | `#F2EFE9` | Primary text & Arabic script |
| `--text-secondary` | `#B2B8B3` | Explanations & translations |
| `--text-muted` | `#7E8680` | Metadata & citations |
| `--accent-primary` | `#369B78` | High-contrast calm emerald accent on dark surfaces |
| `--accent-primary-hover` | `#44B08B` | Pressed/hover accent |
| `--accent-tint` | `rgba(54, 155, 120, 0.14)` | Selected option fill |
| `--accent-on-primary` | `#0B120F` | High-contrast label on dark-mode primary CTA |

### 3.3 Semantic & Ruling Badges (Restrained, Never Neon)
| Semantic Role | Light Fill / Text | Dark Fill / Text | Usage |
| :--- | :--- | :--- | :--- |
| **Fard (ফরজ)** | `#F6E9E4` / `#8C2D19` | `#2E1B16` / `#F2A594` | Obligatory steps (warm terracotta, not alarm red) |
| **Wajib (ওয়াজিব)** | `#F5EFE0` / `#7A5311` | `#2B2314` / `#E6C27A` | Necessary Hanafi acts (muted ochre) |
| **Sunnah (সুন্নত)** | `#E4F0EB` / `#165B45` | `#162922` / `#7ED4B4` | Prophetic practices (calm sage/emerald) |
| **Correct / Mastery** | `#E4F0EB` / `#165B45` | `#162922` / `#7ED4B4` | Quiz correct state & completed lesson check |
| **Mistake / Avoid** | `#F7E6E6` / `#992626` | `#2E1717` / `#F29999` | Common mistake card & quiz incorrect state |
| **Unverified Draft (`__DEV__` only)** | `#FFF3CD` / `#7A4F01` | `#332605` / `#F7CE68` | Unmistakable warning stripe on `scholar_verified: false` items |

---

## 4. Typography & Script Rendering Rules

### 4.1 Bundled Open-License Fonts (`expo-font`)
*License Gate:* Before adding any `.ttf`/`.otf` file to `assets/fonts/`, its open-source license (OFL / Apache / GPL-compatible) MUST be verified and recorded in `assets/fonts/LICENSES.md`.

| Role | Target Open-License Font | Fallback |
| :--- | :--- | :--- |
| **Bangla UI & Body** | `Hind Siliguri` (Regular, Medium, SemiBold, Bold) or `Noto Sans Bengali` | System Bengali |
| **English Display / Headings** | `Newsreader` (Medium, SemiBold) | Serif |
| **English UI & Body** | `Plus Jakarta Sans` (Regular, Medium, SemiBold) | System Sans |
| **Metrics / Step Index / Timers** | `JetBrains Mono` (Medium) with `fontVariant: ['tabular-nums']` | Monospace |
| **Arabic — Indo-Pak (Default)** | Verified OFL/GPL-compatible Indo-Pak Quranic font (license-verified before bundling) | — |
| **Arabic — Uthmani (Toggle)** | Verified OFL/GPL-compatible Uthmani font (e.g., `Amiri Quran` or verified KFGQPC Uthmani) | — |

### 4.2 Optical Type Scale & Android Clipping Protection
Android clips Bangla *matra/kar* and Arabic *tashkeel* if tight line-heights are used. All text primitives in `src/design-system/Text.tsx` MUST enforce these minimums:

| Token | Size | Line Height | Rules |
| :--- | :--- | :--- | :--- |
| `display` | `26px` | `34px` (`1.31`) | Tight tracking (`-0.02em`) for EN only; **`0` tracking for BN/AR** |
| `heading` | `20px` | `30px` (`1.50`) | Card headlines |
| `body` | `16px` | `26px` (`1.625`) | Reading copy; constrain Web width to `max-w-[64ch]` |
| `body-sm` | `14px` | `22px` (`1.57`) | Secondary notes, citations, Ikhtilaf drawer copy |
| `label` | `12px` | `18px` (`1.50`) | Ruling badges & kickers (uppercase + `0.06em` for EN only; never uppercase/track Bangla) |
| `mono-metric` | `13px` | `18px` (`1.38`) | Step numbers (`02 / 06`), audio duration (`00:18`), quiz scores (`tabular-nums` mandatory) |
| `arabic-recitation` | `28px` | `58px` (`2.07`) | **Strict `writingDirection: 'rtl'`**, `paddingVertical: 6`, `includeFontPadding: true` on Android |
| `arabic-inline` | `22px` | `44px` (`2.00`) | Short Arabic phrases inside posture cards; isolated RTL container |

**Critical Script Rules:**
- **Never apply `letterSpacing` to Bangla or Arabic text** — it breaks Arabic cursive joining and Bangla conjuncts (*juktakkhor*).
- Arabic containers must stay RTL-isolated without flipping the global LTR Bangla/English navigation layout.

---

## 5. Spatial Rhythm, Layout & Concentric Geometry

- **Base Spacing Unit:** `4px` (`4, 8, 12, 16, 20, 24, 32, 48`).
- **Android-First Gutters + Web Constraint:** `16px` horizontal screen padding on Android phones (`360px–430px`); centered column capped at **`640px` max-width** on Web so mobile-designed learning cards remain crisp and legible in desktop browsers.
- **Concentric Border Radii (`R_outer = R_inner + padding`):**
  - Badges / chips / small controls: `6px` (`rounded-md`)
  - Primary buttons / quiz option rows / audio deck inside card: `10px` (`rounded-[10px]`)
  - Outer lesson card (with `12px–16px` padding): `20px–22px` (`rounded-[20px]`)
- **Elevation Model:**
  - Light mode: `1px solid --border-subtle` + diffused shadow (`0 1px 2px rgba(24,24,22,0.04), 0 6px 16px rgba(24,24,22,0.03)` on Web; subtle Android elevation `1` + border).
  - Dark mode: `1px solid --border-subtle` with `1px` top highlight (`rgba(255,255,255,0.08)`) and zero heavy drop shadows.

---

## 6. Core v1.0 Screen Anatomy

### 6.1 Home / Learning Path Screen
- **Header:** Quiet greeting + compact local progress indicator (`ইউনিট ১ • ৩/১১ পাঠ সম্পন্ন` in `tabular-nums`) + single top-right Settings icon.
- **Active Resume Card:** One prominent asymmetric card pointing directly to the next unfinished lesson (`পাঠ ১.২ শুরু করুন` / `Resume Lesson 1.2`).
- **Vertical Unit Path:** Clean vertical timeline with exposed `1px` connecting rail and numbered unit headers — zero cluttered dashboard grids.

### 6.2 Micro-Learning Lesson Screen
- **Top Bar:** Close button (`44x44px`), RNR thin progress bar, and monospace step counter (`03 / 07`).
- **Card Canvas:** One focused concept or posture step per viewport.
- **Ikhtilaf Disclosure (RNR Accordion):**
  - When `fiqhMode === 'hanafi'` and `showIkhtilafInline === false`, display a quiet hairline Accordion trigger at the bottom of relevant cards: `অন্যান্য গ্রহণযোগ্য মত ও দলিল দেখুন` (`View Scholarly Differences & Sources`).
  - Expanding reveals Hanafi position + comparative positions + verified citations inline.
- **Thumb-Zone Footer:** Sticky bottom bar (respecting Android bottom navigation inset) with `Back` (secondary ghost) and `Next / Complete Lesson` (primary accent).

### 6.3 Recitation & Offline Audio Deck
- Recessed `--bg-surface-2` container with concentric corners.
- Top strip: Recitation title + RNR segmented script switcher (`নূরানি` | `উসমানি`).
- Center: High-legibility RTL Arabic block with generous breathing room.
- Below Arabic: Bangla/English meaning (`--text-secondary`), optional collapsible phonetic aid with subtle notice (`সঠিক উচ্চারণের জন্য অডিও অনুসরণ করুন`).
- Bottom audio bar: `44x44px` Play/Pause button (`--accent-primary`), slim scrub track, monospace elapsed/total time (`00:08 / 00:24`), and `0.75x / 1x` playback speed toggle.

---

## 7. UX Completeness & Ergonomics

### 7.1 Mandatory 5-State Matrix
Every data-driven screen and component (Home path, Lesson player, Audio deck, Quiz view) MUST implement all five states:
1. **Loading:** Layout-matched surface skeletons (never generic blank screens with spinners).
2. **Empty / First-Run:** Clear orientation state inviting the learner to begin Unit 1 (`অজু ও পবিত্রতা দিয়ে শুরু করুন`).
3. **Populated:** Tested with realistic long Bangla explanations and multi-line Arabic recitations (Tashahhud, Durood Ibrahim).
4. **Overflow & Edge Cases:** Verified on compact **`360px` Android viewports** (zero horizontal overflow, zero text clipping) and wide Web screens (`<= 640px` centered container).
5. **Error & Recovery:** Calm inline recovery UI with explicit `আবার চেষ্টা করুন` (`Retry`) action — never crash or expose raw stack traces.

### 7.2 Interaction, Motion & Accessibility Rules
- **Touch Targets:** Minimum `44x44px` hit area (`hitSlop` where needed) on all interactive controls; minimum `8px` gap between adjacent controls.
- **Tactile Feedback (`<100ms`):** Distinct pressed state (`opacity-90` + subtle `scale-[0.985]`) + subtle Android haptic tick on quiz submit/lesson complete.
- **Action-Specific Microcopy:** Use explicit labels (`উত্তর যাচাই করুন`, `পরবর্তী ধাপ`, `অগ্রগতি রিসেট করুন`) — never vague `"OK"` or `"Submit"`.
- **One Signature Motion Per Viewport:** Smooth card step transition (`180ms` ease-out) and play-button micro-scale (`120ms`). Strictly honor OS `prefers-reduced-motion` (`AccessibilityInfo.isReduceMotionEnabled`).
- **Contrast:** Minimum WCAG AA (`4.5:1`) for all text and `3:1` for interactive borders/icons across both Light and Dark modes.

---

## 8. Pre-PR Anti-Slop Audit Checklist

Before any UI PR is merged, verify:
- [ ] All base controls (Button, Dialog, Accordion, Switch, Tabs, Progress) use themed RNR components from `src/design-system/ui/` — zero hand-rolled duplicates and zero uncustomized default RNR/zinc styles.
- [ ] Zero hardcoded hex colors or inline font families outside `src/design-system/`.
- [ ] Zero decorative gradients, neon blobs, or clip-art Islamic ornaments.
- [ ] Both Light and Dark modes verified for contrast and surface clarity.
- [ ] Bangla and Arabic (Indo-Pak & Uthmani) tested on a physical Android device for zero glyph clipping and zero broken ligatures.
- [ ] Tested on `360px` Android width and `1280px+` Web width with zero horizontal overflow.
- [ ] All 5 UI states (Loading, Empty, Populated, Overflow, Error) implemented.
- [ ] Unverified items (`scholar_verified: false`) visibly display the `__DEV__` warning banner and are hard-blocked in production builds.

> Icons & assets: see `ASSET_AND_ICON_GUIDE.md` (binding) — Lucide-only UI icons, soft matte 3D clay spot artwork (inanimate only), faceless posture diagrams behind scholar gate, human-in-the-loop Google Flow staging.

## 60-30-10 Color Restraint Rule (Permanent — Approved 2026-12-27)
- **60% Neutral Canvas:** Light mode `#F5F7F5` (warm paper); Dark mode `#0E1010` (true neutral mineral obsidian — **never** green-washed dark backgrounds).
- **30% Quiet Neutral Cards:** Light mode `#FFFFFF`; Dark mode `#171A19` / `#212624` with subtle hairline separation.
- **10% Accent (`#A8EA3B` Lime / `#123524` Pine):** Reserved strictly for **1–2 high-signal moments per screen** (the active Next Prayer row/badge, the active bottom tab pill, or a primary Save CTA). Repeated row toggles (like prayer alarm bells) use quiet neutral tonal surfaces on non-active rows so the accent keeps its meaning.
