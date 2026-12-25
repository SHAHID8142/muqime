# MUQIME — Build State (SADS)

> Hot record: read this first on resume. Update at every phase/chunk transition. Never edit this file just to make a gate pass.

- **Archetype:** mobile-app
- **Track:** Full
- **Phase:** Roadmap
- **Chunk:** 0 (docs reconciliation + SADS records) — complete, awaiting owner gate approval
- **Owner approval:** pending
- **Evidence commit:** pending (set to the Chunk 0 commit after push; gate evidence must match HEAD)
- **Checkpoint:** none yet (no verified build state exists; first checkpoint tags the first verified chunk)
- **Check command:** none yet (no code; documentation checks only — see LOG.md Chunk 0 entry)

## Phase exit checks

- [x] Interview — project record exists (`docs/PROJECT.md`), defaults and open questions recorded
- [ ] Roadmap — chunk list below approved by owner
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

Owner gate on Chunk 0, then Chunk 1 comps. Do not scaffold app code before Preview approval and the content spike.
