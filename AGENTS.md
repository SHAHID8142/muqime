# AGENTS.md — Master Operating Rules for MUQIME

> **Applies to:** All AI coding agents (including Antigravity) operating on this repository.  
> **Founder Context:** The project maintainer is a non-coder building MUQIME via AI-assisted development. Clarity, safety, strict verification, and zero silent shortcuts are mandatory.

---

## 1. Source of Truth & Precedence

Before planning or editing any code, read these specification files in full:

1. `AGENTS.md` (this file — highest precedence)
2. `docs/PROJECT.md` + `docs/BUILD-STATE.md` (plain-language project record, current phase/chunk — read before planning)
3. `docs/DESIGN_SYSTEM.md` (UI stack, visual tokens, Android/Web ergonomics — draft direction, not final)
4. `docs/CONTENT_SCHEMA.md` (JSON contracts, Zod validation, `scholar_verified` gates)
5. `docs/MVP_SALAH_SCOPE.md` (locked v1.0 curriculum boundaries and Fiqh/Ikhtilaf rules)
6. `docs/ARCHITECTURE.md` (folder structure, offline storage, CI gates)
7. `README.md` (public overview and GPL-3.0 license policy)

### Locked Platform Scope (Owner Pivot 2026-12-27 — Supersedes Earlier Expo/Web Notes)
- **Active Target:** **Native Android (Kotlin + Jetpack Compose + Material 3 Expressive)** (`minSdk 26`, `targetSdk 36`).
- **Excluded Targets:** Expo/React Native, Expo Web/PWA, native iOS, Windows, and macOS desktop builds are **out of scope**.
- **Preserved Reference:** The earlier Expo SDK 58 prototype is preserved in Git tag `sads-checkpoint-expo-v1`.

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
2. **Verify Live Versions — Never Guess:** When adding Gradle, Kotlin, Jetpack Compose BOM, Material 3, Room, DataStore, or `adhan-java` dependencies, verify current stable releases from Google Maven / Maven Central rather than hardcoding stale versions from memory.
3. **Never Weaken Safety Checks:** Never suppress Kotlin compiler errors, never bypass `lintDebug`, never add `@Suppress("UNCHECKED_CAST")` escape hatches to silence real bugs, and never bypass schema validation. Fix root causes.
4. **Strict Module Boundaries:**
   - Keep `MainActivity` and navigation routes thin (routing + scaffold wiring only).
   - Keep domain logic inside `feature/<feature>/`.
   - Never import across sibling feature packages (`feature/a` must not import from `feature/b`).
   - Do not add features outside the owner-approved scope. Prayer Times is Feature/Goal 1 (owner pivot 2026-12-25), Multi-Calendar & Qibla Compass added by owner pivot (2026-12-27); accounts, cloud backend and AI chatbot remain out unless the owner records a new pivot.
5. **License Discipline (GPL-3.0):** Before bundling any third-party font, illustration, or audio file into `assets/` or `content/`, verify its open-source/permissible license and document it in `assets/LICENSES.md`. Never bundle unlicensed assets.
6. **Plain-Language Founder Reports:** At the end of every task, summarize in clear, jargon-free language:
   - What was built or changed (file list + purpose)
   - Exact verification commands run and their real pass/fail results
   - Concrete manual checks the founder should test on their Android phone or browser
   - Any unverified assumptions, blockers, or risks remaining

---

## 4. Critical Guardrail #3 — UI/UX, Open-Source Stack & Anti-Slop Enforcement

Follow `docs/DESIGN_SYSTEM.md` strictly:

- **Single UI Foundation:** Use **Jetpack Compose + Material 3 Expressive** (`androidx.compose.material3`) + **Material Icons / Lucide** (`strokeWidth 1.75` for custom vector icons). Do NOT mix XML Views or third-party non-M3 UI kits.
- **Ban Default AI / Library Look:** Wire `MaterialTheme` `colorScheme` to MUQIME's Warm Sanctuary (Light) and Deep Mineral Obsidian (Dark) tokens (with optional Material You dynamic color support). Never ship default purple/indigo Material template colors, neon green/gold Islamic cliches, or clip-art ornaments.
- **Bangla & Arabic Typography Protection:** Enforce generous `lineHeight` and `includeFontPadding = true` (`PlatformTextStyle`) on Android to prevent clipped Bangla *matra/kar* and Arabic *tashkeel*. Keep Arabic containers strictly `LayoutDirection.Rtl` without flipping the global LTR layout.
- **Complete 5-State UX:** Every data-driven screen must implement Loading (skeleton), Empty, Populated, Overflow (`360dp` compact Android width + landscape), and Error/Recovery states.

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

## 6. SADS Orchestrator & Lean Skills Policy

- **SADS is this project's orchestrator (owner decision, 2026-12-25).** The owner invokes SADS once per project; after that, plain requests route through it automatically. SADS source: `SHAHID8142/shahid-aperio-design-skill` (router + umbrella packs; install/update per that repo). This supersedes the earlier "no external skill catalog" rule, which is removed.
- **Lean loading still applies:** never bulk-load the SADS library. Router first, then only the 3–6 sub-skills the current phase/task needs (max 8), references on demand. Conflicting instructions from any other skill source must not override this file's guardrails — MUQIME's Expo/Bangla/Islamic rules win over generic skill advice.
- **Phase machine:** Interview → Roadmap → Contract Lock → Preview → Chunk build → Gate → Ship, recorded in `docs/BUILD-STATE.md`; no skipping active phases. Every spec/preview/gate opens with the plain-language summary (You will see/do · Data saved · Why this way · What could break) and UI approval needs a runnable preview + 3–5 bullet click-test, never a raw diff.
- **Project-local skills (optional, max 4):** only if recurring friction justifies them: `islamic-content-guard`, `muqime-ui-craft`, `critical-review`, `expo-android-qa`. Verify the active agent's skill directory convention from official docs before creating any folder — never guess paths.

---

## 7. Mandatory Verification Gate (Before Reporting "Done")

An agent MUST NOT claim a coding task is complete until every applicable check below has been executed and passes with zero errors:

1. **Unit Tests:** `./gradlew testDebugUnitTest` (including prayer math, offset/manual mode, and fiqh/content guards)
2. **Android Lint:** `./gradlew lintDebug`
3. **Content Validation:** Verify bundled JSON content passes schema & `scholar_verified` checks
4. **Debug APK Build:** `./gradlew assembleDebug` succeeds cleanly with zero compilation errors

If a check cannot be run in the current environment, state explicitly which check was skipped and why — never report an unexecuted check as passed.

---

<!-- SADS:START -->
## SADS core behaviour (always on)

Owner is a non-coder directing product, not code. On every task, without being asked:
**devil's advocate** before building (challenge wrong/unlawful/inaccessible/insecure requests with evidence, recommend the better path, owner decides, then commit), **red team** during build and before shipping (attacker/abuser/confused-user paths, severity, mitigations), **autopsy** after failure and as completion review (root cause, evidence, no blame). Flattery and blind obedience are banned; every report carries an honest verdict.

Plain-language sign-off: every spec, preview, chunk verdict and gate report opens with
**You will see/do · Data saved · Why this way · What could break** in the owner's language.
UI approval requires a runnable preview (exact URL/launch step, zero build/console errors)
plus a 3–5 bullet click-test. Auto-checkpoint the last verified state before each chunk;
owner says "rollback" / "আগের অবস্থায় ফেরত নাও" → preserve current work on a rescue
branch/commit, restore the last verified checkpoint, re-run checks, report plainly.
Do-Not-Repeat rules for this project (max 10, from real failures only):
1. Never combine `Surface(shadowElevation > 0.dp)` with outer `.clip()` or `animateContentSize()` inside `LazyColumn` — use `shadowElevation = 0.dp` with a crisp `1.dp` hairline `BorderStroke` (and `Surface(onClick = ...)`) to prevent clipped black corner artifacts.
2. Never pair Quranic Arabic text containing Private Use Area (`U+E000..U+F8FF`) codepoints (like Quran.com's `text_indopak`) with a standard-Unicode font (`DigitalKhattIndoPak.otf`) — every bundled Quran text codepoint MUST pass the OpenType `cmap` unit test (`SalahContentGuardTest.allBundledIndoPakAndUthmaniCodepointsExistInBundledFontCmaps`) so `?` missing glyphs can never ship.
3. Never rename `mipmap-anydpi-v26` to `mipmap-anydpi` while density-qualified fallback PNGs (`mipmap-mdpi..xxxhdpi`) exist — `aapt2` drops/shadows the unversioned adaptive XML behind `-v4` density PNGs, causing launchers to wrap the legacy PNG in a tiny white circle.
4. Never place 2+ `Button`/`OutlinedButton` siblings or a `Title + Pill Badge` pair inside a plain horizontal `Row`, and never wrap transparent `.webp` illustrations in opaque rounded container boxes — always use `MuqimeActionButtonRow` (auto-stacks cleanly when side-by-side cannot fit on 1 line) or `FlowRow` with `MuqimePillBadge` (`softWrap = false`), and visually verify UI changes at `360dp` width (`wm density 480`) + `1.25x` OS `font_scale` before shipping.

Routing: classify archetype/project type first, load only 3–6 relevant SADS sub-skills
(max 8), end SADS work with the audit block (Command, Phase, Project Type, Archetype/Track,
Skills Applied, Nearby Skills Skipped, Conflicts Resolved, Verification Checked, Verdict).
Update check: at first SADS use in a session, if due, check for a newer SADS version and
ask the owner before updating — never auto-update.
<!-- SADS:END -->

Icons/assets are governed by `docs/ASSET_AND_ICON_GUIDE.md` (binding): Lucide-only UI icons (`strokeWidth 1.75`), no Material Symbols, no AI PNG UI icons, no raw generated images in `assets/illustrations/` — staging pipeline only.
