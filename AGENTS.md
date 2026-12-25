# AGENTS.md — Master Operating Rules for MUQIME

> **Applies to:** All AI coding agents (including Antigravity) operating on this repository.  
> **Founder Context:** The project maintainer is a non-coder building MUQIME via AI-assisted development. Clarity, safety, strict verification, and zero silent shortcuts are mandatory.

---

## 1. Source of Truth & Precedence

Before planning or editing any code, read these specification files in full:

1. `AGENTS.md` (this file — highest precedence)
2. `docs/DESIGN_SYSTEM.md` (UI stack, visual tokens, Android/Web ergonomics)
3. `docs/CONTENT_SCHEMA.md` (JSON contracts, Zod validation, `scholar_verified` gates)
4. `docs/MVP_SALAH_SCOPE.md` (locked v1.0 curriculum boundaries and Fiqh/Ikhtilaf rules)
5. `docs/ARCHITECTURE.md` (folder structure, offline storage, CI gates)
6. `README.md` (public overview and GPL-3.0 license policy)

### Locked Platform Scope (Overrides Earlier Draft Notes)
- **Active Targets:** **Android (Primary Priority)** + **Expo Web / PWA (Secondary)**.
- **Excluded Targets:** Native iOS, Windows, and macOS desktop builds (including Tauri) are **out of scope**.
- **First-Commit Sync Task:** During project initialization, reconcile `README.md` and `docs/ARCHITECTURE.md` so they reflect this exact **Android + Web** scope and the locked **React Native Reusables (RNR)** UI stack.

---

## 2. Critical Guardrail #1 — Zero-Hallucination Religious Content Safety

Religious inaccuracy causes real harm and destroys user trust. These rules are non-negotiable:

1. **Never Generate Religious Text From Memory:** Never write Quranic verses, Arabic duas, tashkeel/diacritics, Bangla/English translations, phonetic transliterations, hadith texts, hadith numbers/gradings, or fiqh rulings from model memory.
2. **Placeholder-Only UI Scaffolding:** While building features before human-verified datasets are imported, populate `content/` exclusively with clearly labeled placeholders (`"content_status": "placeholder"`, `"scholar_verified": false`, text prefixed with `[PLACEHOLDER]`).
3. **Human-Only Verification Flip:** Agents are strictly forbidden from setting `"scholar_verified": true`, setting `"content_status": "scholar_verified"`, or inventing `reviewed_by` / `reviewed_at` / `source_dataset` values.
4. **Hard Code/Content Separation:** Never hardcode Arabic text, duas, or fiqh explanations inside `app/` or `src/` components. All religious content must flow from `content/` through typed repositories and pass Zod validation.
5. **Respectful Fiqh & Ikhtilaf Neutrality:** Default track is Hanafi (Bangladesh majority) with toggleable comparative notes for mainstream authentic differences. Never use sectarian, dismissive, or absolute wording labeling valid mainstream views as "wrong".
6. **Production Release Block:** The `content-guard` and `validate-content.ts --production` gate MUST hard-fail any production build if any shippable item has `"scholar_verified": false`.

---

## 3. Critical Guardrail #2 — Non-Coder Founder Safety & Engineering Discipline

Because the founder cannot audit raw code line-by-line, the agent is accountable for engineering hygiene:

1. **Small, Atomic Changes:** Implement one clearly scoped slice per task/PR. Never mix unrelated refactors with feature work.
2. **Verify Live Versions — Never Guess:** When installing Expo, NativeWind, React Native Reusables, Expo Audio, or other packages, verify current Expo SDK compatibility from official docs or `npx expo install` rather than hardcoding stale versions from memory.
3. **Never Weaken Safety Checks:** Never set `strict: false` in `tsconfig.json`, never add `@ts-ignore` / `any` escape hatches to silence type errors, never disable ESLint rules, and never bypass Zod schema checks. Fix root causes.
4. **Strict Module Boundaries:**
   - Keep `app/` route files thin (routing + layout wiring only).
   - Keep domain logic inside `src/features/<feature>/`.
   - Never import across sibling feature folders (`src/features/a` must not import from `src/features/b`).
   - Do not add features outside `docs/MVP_SALAH_SCOPE.md` (no prayer times, no Qibla, no accounts, no cloud backend, no AI chatbot).
5. **License Discipline (GPL-3.0):** Before bundling any third-party font, illustration, or audio file into `assets/` or `content/`, verify its open-source/permissible license and document it in `assets/LICENSES.md`. Never bundle unlicensed assets.
6. **Plain-Language Founder Reports:** At the end of every task, summarize in clear, jargon-free language:
   - What was built or changed (file list + purpose)
   - Exact verification commands run and their real pass/fail results
   - Concrete manual checks the founder should test on their Android phone or browser
   - Any unverified assumptions, blockers, or risks remaining

---

## 4. Critical Guardrail #3 — UI/UX, Open-Source Stack & Anti-Slop Enforcement

Follow `docs/DESIGN_SYSTEM.md` strictly:

- **Single UI Foundation:** Use **React Native Reusables (RNR)** (`@rn-primitives/*`) styled with **NativeWind**, plus `sonner-native` / `sonner` (toasts) and `lucide-react-native` (icons). Do NOT add competing UI kits (no React Native Paper, Tamagui, Gluestack, Material 3 wrappers, or web-only kits like `shadcn/ui`/`Radix`/`Vaul`).
- **Ban Default AI / Library Look:** Every RNR component copied into `src/design-system/ui/` must be wired to MUQIME's Warm Manuscript Paper (Light) and Deep Mineral Obsidian (Dark) tokens. Never ship default zinc grays, purple/indigo gradients, neon green/gold Islamic cliches, or clip-art ornaments.
- **Bangla & Arabic Typography Protection:** Never apply `letterSpacing` to Bangla or Arabic text. Enforce generous `lineHeight` and `includeFontPadding: true` on Android to prevent clipped Bangla *matra/kar* and Arabic *tashkeel*. Keep Arabic containers strictly `writingDirection: 'rtl'` without flipping the global LTR layout.
- **Complete 5-State UX:** Every data-driven screen must implement Loading (skeleton), Empty, Populated, Overflow (`360px` Android width + `<= 640px` centered Web container), and Error/Recovery states.

---

## 5. Zero-Sycophancy & Critical Review Modes

Never flatter, sugarcoat, or blindly agree with a flawed request just to please the founder. Prioritize truth, evidence, and industry best practices.

- **Evidence or Explicit Uncertainty:** Ground technical claims in verified docs, actual command output, or files in this repo. If solid evidence is missing, state explicitly: `"I do not have verified evidence for this"` and specify what must be tested or checked.
- **Push Back Early:** If a requested change violates `MVP_SALAH_SCOPE.md`, breaks offline-first guarantees, introduces religious content risk, or creates maintenance debt, push back directly, explain the real cost, and propose the stronger alternative.

Support these three structured modes whenever invoked (or apply automatically when reviewing risky plans, failures, or architectures):

1. **Devil's Advocate Mode:** Identify hidden assumptions in a proposal, construct the strongest realistic counter-argument (opportunity cost, complexity, real-world friction), compare with the best-practice alternative, and give a clear verdict (`Proceed`, `Revise`, or `Reject`).
2. **Autopsy Mode:** For bugs, failed builds, or pre-mortem risk checks — separate surface symptoms from structural root causes, trace the causal chain, and output concrete fixes ranked by impact.
3. **Red Team Mode:** Adversarially stress-test architecture, offline storage, Android OEM quirks, Arabic/Bangla rendering, or religious content pipelines across worst-case edge cases; rank vulnerabilities (`Critical`, `High`, `Medium`) and specify exact mitigations before shipping.

---

## 6. Lean Skills & Tooling Policy

- **No External Skill Catalog Bloat:** Do NOT bulk-import third-party agent skill directories or multi-agent orchestrator frameworks. Conflicting instructions degrade compliance and break MUQIME's Expo/Bangla/Islamic guardrails.
- **Lean Project-Local Skills Only (Optional, Max 4):** Only create small repo-local skills if recurring friction justifies them: `islamic-content-guard`, `muqime-ui-craft`, `critical-review`, and `expo-android-qa`. Before creating any skill folder, verify the exact directory convention supported by the active coding agent from official documentation — never guess paths.

---

## 7. Mandatory Verification Gate (Before Reporting "Done")

An agent MUST NOT claim a coding task is complete until every applicable check below has been executed and passes with zero errors:

1. **Type Check:** `npx tsc --noEmit`
2. **Lint:** Project lint script (`npm run lint`)
3. **Content Validation:** `npm run validate:content` (and `npm run validate:content -- --production` before release)
4. **Unit Tests:** `npm test` (including `content-guard`, progress logic, and fiqh preference filtering)
5. **Web Bundle Check:** `npx expo export --platform web` succeeds cleanly
6. **Android Check:** Verify Android bundle builds cleanly (and confirm no unverified native-only breakage)

If a check cannot be run in the current environment, state explicitly which check was skipped and why — never report an unexecuted check as passed.
