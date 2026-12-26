# design/ — design reference for MUQIME

Everything design-related that an agent needs lives here, so it survives
outside any one chat. Read this before any UI work.

## Lead design language

**Vibrant Sanctuary** — from the owner's Google Stitch prototype (see below).
Botanical canvas `#F5F7F5`, white floating cards, lime `#A8EA3B` pill CTAs
with dark ink, pine `#123524`, pastel unit cards, serif Bangla
(Noto Serif Bengali), Amiri for Arabic, zero nested cards, obsidian dark
`#0C1410`. Full tokens: `stitch-design-system.md` and `tokens.json`.

Owner verdicts so far:
- Components v1 (generic pine/rounded): rejected as AI slop (2026-12-25).
- Components v2 (print/manuscript identity): rejected outright (2026-12-25).
- Components v3 (`components-v3.html`): removed and superseded (2026-12-26).
- Components v4.1 (`components-v4.html`, 12 sections + live clay WebPs + calm dark mineral units + natural Bangla time-of-day + Feature 1 bottom sheets): **APPROVED by owner (2026-12-26)**; tokens locked in `design/tokens.json`.

## Prototype provenance — read before copying anything

The owner made a Google Stitch demo prototype (14 HTML screens) only to see
colour/spacing/theme. His standing rule: **never treat it as final; plan
better from it.** The zip and extracted screens are NOT committed here,
because the screens contain unverified religious content presented as real
(Arabic text, fiqh positions, hadith citations, prayer times) and
out-of-scope features (Quran reader, tajweed, prayer times, audio library).
That content is quarantined: never copy it into `content/` or the app.
Only its design language (tokens above) is the reference.

## SADS orchestrator

This project is built under SADS, the owner's skill library:
https://github.com/SHAHID8142/shahid-aperio-design-skill
Invoke with "SADS" or "/SADS". The binding rules for this repo are in
`../AGENTS.md` §6 and the SADS block at its end; project state is in
`../docs/BUILD-STATE.md`, decisions in `../docs/DECISIONS.md`.
Classification: archetype `mobile-app`, track Full, phase Roadmap
(Chunk 1 comps, small steps, owner approves each).

## No-glow rule (owner, 2026-12-25)

No glow anywhere — no coloured glow shadows under buttons/play, no
exaggerated effects. They read as AI slop. Design target: simplistic,
clean, minimal, modern, premium, pure, humanised — like a real designer
working carefully in Figma. Shadows only as the soft neutral card shadow
in tokens; buttons are flat.

## Text size rule (owner, 2026-12-25)

Minimum font size 14px everywhere. Settings offers Default / Larger /
Largest text size for older users; choice persists.

## Native Android pattern layer (researched 2026-12-25)

Latest Android design language is **Material 3 Expressive** (Android 16,
2025–2026): spring-physics motion, emphasized typography, shape morphing,
short navigation bar with active indicator pill, button press shape-morph,
container-transform transitions. MUQIME adopts it in the **calm/standard
register**, not the bouncy one (owner: no exaggeration): native navigation
bar with indicator pill + always-visible labels (label stays 14px per the
minimum-font rule, above Material's 12sp), press shape-morph on buttons,
spring page transitions, one emphasized headline per screen. Brand colours
and serif Bangla stay MUQIME's own — pattern native, identity ours.

## Theme rule

System / Light / Dark. First launch follows the device system mode
automatically; a manual choice persists. Default preference is `system`.
