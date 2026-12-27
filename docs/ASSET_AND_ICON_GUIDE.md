# ASSET_AND_ICON_GUIDE — binding spec (locked 2026-12-25)

3-tier icon & asset system. Read before any UI or asset work.
Related: `design/README.md`, `docs/DESIGN_SYSTEM.md`, `AGENTS.md`.

## Tier 1 — UI & navigation icons: Lucide only

- All functional UI icons: `lucide-react-native`, `strokeWidth={1.75}`,
  coloured dynamically from MUQIME light/dark tokens.
- NO AI-generated PNG/WebP UI icons. NO Material Symbols/Icons.
  NO mixed icon libraries.
- Calm Material 3 Expressive adaptation keeps only native Android
  ergonomics/layout rhythm (pill shapes, safe areas, navigation indicator,
  press morph, spring transitions, 14px minimum font + adjustable text
  size). The icon system, RNR components and Vibrant Sanctuary identity
  remain ours. Pattern native, identity MUQIME.

## Tier 2 — Focal spot & unit card artwork: soft matte 3D clay

- UI shell (cards, buttons, switches, rows) stays flat, clean,
  ZERO-nesting. No claymorphic/puffy buttons, no box-in-box cards.
- Soft Matte 3D Clay ONLY for focal spot illustrations inside hero cards,
  unit cards, empty/completion states.
- Subjects: inanimate objects only (water droplet & ceramic vessel,
  stylized prayer mat, open book & sound wave, mastery badge).
  Zero faces, zero human characters, zero text/calligraphy in images.
- Technical: transparent `.webp`, strictly < 60 KB per file, total v1.0
  illustration budget < 1.5 MB. Every asset passes a Dark-Mode White-Halo
  Check on `#0C1410`; sit inside a subtle tinted container if needed.

## Tier 3 — Wudu & Salah posture diagrams (sensitive)

- Strictly faceless (no eyes, nose, mouth).
- 3-pose PoC first: `ruku`, `sujud`, `tashahhud` — the hardest poses —
  checked for fiqh/anatomical accuracy and qualified scholar approval
  before any full set is made.
- If faceless 3D clay mannequin fails precision or scholar sign-off,
  fall back to clean minimalist 2D faceless line-art/silhouette diagrams.
- Agents never approve posture accuracy; scholar gate is human-only.

## Human-in-the-loop Google Flow staging pipeline

- **Official MUQIME Google Flow Project (consistent style context):** `https://flow.google.com/project/278cc580-0a62-4d4a-9468-978c08045003`
- Agents NEVER place raw AI-generated images (Flow or Stitch) directly in
  `assets/illustrations/`, and NEVER embed base64 JPEGs or remote URLs
  in app code or comps.
- Flow:
  1. Agent logs specs + prompts in `assets/staging/ASSET_REQUESTS.md`.
  2. Raw candidates go ONLY into `assets/staging/raw/` (gitignored).
  3. Founder manually removes the pure `#FFFFFF` background, inspects
     edges on `#0C1410` for white halos, compresses to transparent
     `.webp` (< 60 KB), verifies visual/fiqh accuracy, drops approved
     files into `assets/illustrations/`.
  4. App code imports ONLY from `assets/illustrations/` via a typed
     registry, with graceful non-crashing placeholders for unapproved
     items. Every approved file is logged in `assets/LICENSES.md`
     (GPL-3.0 compatible).
- Comps use tonal placeholders tagged with target asset IDs
  (e.g. `asset:wudu_hero_clay`), never raw generated images.

## Automatic conversion (founder PC workflow)

Founder drops the background-removed PNG (same base name, e.g.
`wudu_hero_clay.png`) into `assets/staging/bg-removed/`. Then:
`python3 scripts/asset-pipeline.py --watch` converts it automatically —
transparency check, white-halo warning against `#0C1410`, transparent
WebP < 60 KB into `assets/illustrations/`, and regenerates the typed
`registry.ts`. With the Expo dev server running, Fast Refresh reflects
the new asset in the app immediately. A published build (GitHub Pages /
APK) still needs a commit + rebuild; nothing auto-publishes.

## Unified master Google Flow style prompt (verbatim)

> `[SUBJECT: single inanimate object]` — Soft matte 3D claymorphism object, smooth satin velvety clay finish (NOT glossy plastic, NOT metallic), gentle rounded tactile geometry, consistent soft diffused studio lighting strictly from top-left with very subtle self-shadow only. MUQIME Vibrant Sanctuary palette anchored to warm stone (`#EAE4DA`), muted deep forest pine (`#123524`), soft sky aqua (`#C9EEFA`), warm sunlight peach (`#FDE0BA`), and a restrained soft vibrant lime accent (`#A8EA3B`). Single centered isolated object with generous margin on all sides, crisp edges for clean background removal, placed on a PURE SOLID FLAT WHITE (`#FFFFFF`) background with ZERO cast floor shadow. STRICT NEGATIVES: no text, no letters, no Arabic calligraphy, no human faces, no eyes, no characters, no background gradient, no neon glow, no black outlines.
