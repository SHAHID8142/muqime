# BUILD-STATE — MUQIME

**Phase:** Handoff (2026-12-25). Owner judged agent UI output not good
enough and will continue with Antigravity. Read `HANDOFF.md` first.

**Feature/Goal 1:** Prayer Times (owner pivot 2026-12-25), lessons after.
**Code state:** Expo shell + Prayer Times screen + calculation logic;
typecheck PASS, web export OK. Design NOT approved — rework in very
small owner-approved steps is the next work. Interim asset WebPs are
missing on fresh clone (see HANDOFF.md Assets state).

---
# MUQIME — Build State (SADS)

> Hot record: read this first on resume. Update at every phase/chunk transition. Never edit this file just to make a gate pass.

- **Archetype:** mobile-app
- **Track:** Full
- **Phase:** Roadmap
- **Chunk:** 1 (combined-direction comps) — in progress, small steps: 1.1 components, then one screen at a time
- **Owner approval:** Chunk 0 approved by owner 2026-12-25
- **Evidence commit:** f87d6ea1 (Chunk 0)
- **Checkpoint:** none yet (no verified build state exists; first checkpoint tags the first verified chunk)
- **Check command:** none yet (no code; documentation checks only — see LOG.md Chunk 0 entry)

## Phase exit checks

- [x] Interview — project record exists (`docs/PROJECT.md`), defaults and open questions recorded
- [x] Roadmap — chunk list approved by owner 2026-12-25 (Chunk 0 gate)
- [ ] Contract Lock — content/data contract owner-approved (schema exists in `docs/CONTENT_SCHEMA.md`; approval + version record pending; known gaps: card-level verification, re-review trigger on content change, progress card index/streak timezone)
- [ ] Preview — combined-direction comps (Home, Lesson, Recitation) on device, owner click-test approved
- [ ] Chunk build — one chunk at a time, gate per chunk
- [ ] Ship — release checklist with evidence; builder never self-approves

## Roadmap (chunk list, owner approval pending)

0. **Chunk 0 — Docs + SADS records** (this chunk): reconcile README/ARCHITECTURE scope, amend AGENTS §6 for SADS, add PROJECT/BUILD-STATE/DECISIONS/LOG/INDEX, mark design system not-final.
1. **Chunk 1 — Combined design comps:** Home, Lesson step, Recitation deck in the combined direction (360px, light/dark, real Bangla strings, placeholder-labelled religious content); owner picks/corrects; token lock updates `docs/DESIGN_SYSTEM.md` in the same chunk.
2. **Chunk 2 — Content spike:** one lesson verified end-to-end (source dataset, reviewer sign-off, audio + licence, Indo-Pak font licence, illustration) proving the scholar pipeline before scaffolding.
3. **Chunk 3 — Contract Lock:** close schema gaps, owner-approve contract, record version here.
4. **Chunk 4 — Expo scaffold + design-system primitives** (RNR themed, tokens, Bangla/Arabic typography proof on a physical Android device).
5. **Chunks 5+ — v1.0 screens in order:** Home/Learning Path → Lesson player → Recitation deck → Quiz → Settings, each with 5 states and a gate.
6. **Ship:** store/privacy/support/cost decisions, production content gate green, staged rollout.

## Next step

PIVOT (owner 2026-12-25): Prayer Times is Feature/Goal 1, built first; lessons after. Chunk 1 in very small steps (owner rule): components v1 rejected as AI slop (no personality/depth) — identity direction first, owner approves, then components v2, then one screen at a time. Asset/icon system locked (docs/ASSET_AND_ICON_GUIDE.md): Lucide-only, matte clay spot art via human-in-the-loop Flow staging, posture PoC + scholar gate. Zero budget: friends-first release, no Play Store yet, deployment cost must be 0 (GitHub Pages PWA and/or EAS Free APK). Do not scaffold app code before Preview approval and the content spike.
