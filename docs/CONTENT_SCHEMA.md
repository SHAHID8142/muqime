# MUQIME — Religious Content Schema & Verification Gates

> **Status:** Locked v1.0 Data Contract  
> **Enforcement:** Every JSON file under `content/` MUST validate against Zod schemas derived from this document during CI (`npm run validate:content`) and before any production build.

---

## 1. Core Safety Rules (Non-Negotiable)

1. **No AI-Generated Religious Text:** AI coding agents must **never** populate Quranic verses, Arabic duas, translations, transliterations, hadith citations, or fiqh rulings from model memory.
2. **Placeholder-First UI Development:** While building UI screens before verified datasets are imported, agents must use explicit placeholder fixtures (`"content_status": "placeholder"`, `"scholar_verified": false`) containing clearly labeled dummy strings (e.g., `"[PLACEHOLDER: Verified Arabic pending]"`).
3. **Human-Only Verification Flip:** AI agents are strictly forbidden from setting `"scholar_verified": true` or fabricating reviewer names/dates. Only a human maintainer may flip this flag after documented review by a qualified Alim/Hafiz or import from a verified primary Quran dataset.
4. **Hard Production Build Block:** Production builds (`APP_ENV=production`) must fail automatically if any bundled lesson, recitation, or quiz item has `"scholar_verified": false` or `"content_status": "placeholder"`.

---

## 2. Shared Primitive Schemas

All files under `content/` share these base types (implemented in `content/schemas/primitives.ts` using Zod).

### 2.1 `LocalizedText`
Every user-facing UI or educational string must provide both Bangla (primary) and English.

```json
{
  "bn": "string (non-empty)",
  "en": "string (non-empty)"
}
```

### 2.2 `ArabicText`
Supports Bangladesh default (Indo-Pak / Noorani) and toggleable Uthmani / Madani script.
{
  "indopak": "string (non-empty verified Indo-Pak Unicode text)",
  "uthmani": "string (non-empty verified Uthmani Unicode text)",
  "transliteration": {
    "bn": "string (optional phonetic aid)",
    "en": "string (optional phonetic aid)"
  },
  "audio_preferred_notice": true
}

Rule: Whenever transliteration is rendered in UI, audio_preferred_notice: true triggers a subtle reminder that phonetic spelling cannot accurately represent Arabic letters and learners should follow the audio.
### 2.3 `Citation`
Every religious ruling, recitation, or scholarly difference must carry structured, checkable attribution.
{
  "type": "quran | hadith | fiqh_manual",
  "source": "string (e.g., 'Quran', 'Sahih al-Bukhari', 'Al-Hidayah')",
  "reference": "string (e.g., '1:1-7', 'Book 10, Hadith 757', 'Vol. 1, p. 48')",
  "grading": "string | null (required for 'hadith', e.g., 'Sahih', 'Hasan')",
  "note": {
    "bn": "string (optional context)",
    "en": "string (optional context)"
  }
}

### 2.4 `VerificationMeta`
Mandatory on every lesson, recitation, ikhtilaf note, and quiz file.
{
  "content_status": "placeholder | draft_curated | scholar_verified",
  "scholar_verified": false,
  "reviewed_by": null,
  "reviewed_at": null,
  "source_dataset": null,
  "notes": "string | null"
}

Zod Cross-Field Invariants:
 * If scholar_verified === true:
   * content_status MUST equal "scholar_verified".
   * reviewed_by MUST be a non-empty string (reviewer name + qualification/institution).
   * reviewed_at MUST match ISO-8601 date format (YYYY-MM-DD).
   * source_dataset MUST be a non-empty string.
 * If content_status === "placeholder":
   * scholar_verified MUST be false.
### 2.5 `IkhtilafNote`
Used on cards where authentic mainstream scholarly differences apply (Hanafi default vs. comparative views).
{
  "id": "string (kebab-case unique ID)",
  "topic": { "bn": "string", "en": "string" },
  "hanafi_position": {
    "summary": { "bn": "string", "en": "string" },
    "citations": [ "Citation" ]
  },
  "comparative_positions": [
    {
      "school_or_view": { "bn": "string", "en": "string" },
      "summary": { "bn": "string", "en": "string" },
      "citations": [ "Citation" ]
    }
  ],
  "verification": "VerificationMeta"
}

Rule: Both hanafi_position and each entry in comparative_positions must include at least one Citation when scholar_verified === true. Sectarian or dismissive language is strictly prohibited.
## 3. Domain Schemas for v1.0 (content/salah/)
### 3.1 File Organization
content/
├── schemas/
│   ├── primitives.ts
│   ├── salah.schema.ts
│   └── validate-content.ts     # CLI script run by GitHub Actions CI
├── salah/
│   ├── manifest.json           # Unit ordering & lesson registry
│   ├── lessons/
│   │   ├── unit-1-wudu.json
│   │   ├── unit-2-fard.json
│   │   └── unit-3-recitations.json
│   ├── recitations.json        # Canonical recitation bank referenced by ID
│   └── quizzes.json            # Unit & lesson quizzes
└── audio/
    └── salah/                  # Local M4A/MP3 files (64kbps mono, total < 8 MB)

### 3.2 `RecitationItem` (content/salah/recitations.json)
Canonical, single-source-of-truth store for all Arabic recitations so text is never duplicated across lessons.
{
  "id": "rec-takbir-tahrimah",
  "title": { "bn": "string", "en": "string" },
  "category": "takbir | tasbih | surah | tashahhud | durood | dua | salam",
  "arabic": "ArabicText",
  "meaning": "LocalizedText",
  "audio": {
    "asset_key": "string (matches file in content/audio/salah/, e.g., 'takbir.m4a')",
    "reciter": "string",
    "duration_ms": 2500,
    "license": "string (verified open/permissible audio license)"
  },
  "citations": [ "Citation" ],
  "verification": "VerificationMeta"
}

### 3.3 Lesson & StepCard (content/salah/lessons/*.json)
Each lesson contains an ordered array of micro-learning cards (discriminated by card_type):
 * concept: Short explanation card (e.g., prerequisites of Salah, Fard vs. Wajib vs. Sunnah).
 * posture_step: Actionable physical step (Wudu wash step or Salah posture) with ruling_level ("fard" | "wajib" | "sunnah" | "mustahabb"), optional illustration_key, optional recitation_id (reference to recitations.json), and optional ikhtilaf_note (including gender-specific notes where applicable under Hanafi/comparative tracks).
 * recitation: Dedicated practice card linked via recitation_id (pulls Arabic, meaning, and offline audio from recitations.json).
 * common_mistake: Side-by-side "Avoid vs. Correct" card highlighting frequent beginner errors or invalidators.
### 3.4 `QuizQuestion` (content/salah/quizzes.json)
Supports three interactive v1.0 question types:
 * multiple_choice: 3–4 localized options + single correct_option_id + explanation: LocalizedText.
 * sequence_order: Ordered list of steps shuffled at runtime (ideal for Wudu order and Rak'ah flow).
 * audio_match: Plays a recitation_id offline and asks the learner to match the correct posture or meaning.
Every quiz question must include explanation: LocalizedText, citations: Citation[], and verification: VerificationMeta.
## 4. Safe Structural Example (Placeholder Format)
This example shows the exact format AI agents should generate during UI development before verified content is imported:
{
  "id": "lesson-2-1",
  "unit_id": "unit-2",
  "order": 1,
  "estimated_minutes": 3,
  "title": {
    "bn": "[PLACEHOLDER] নামাজের মূল রুকন ও ভঙ্গিমা",
    "en": "[PLACEHOLDER] Core Postures and Pillars of Salah"
  },
  "cards": [
    {
      "id": "card-2-1-1",
      "card_type": "posture_step",
      "ruling_level": "fard",
      "title": {
        "bn": "[PLACEHOLDER] কিয়াম (দাঁড়ানো)",
        "en": "[PLACEHOLDER] Qiyam (Standing)"
      },
      "body": {
        "bn": "[PLACEHOLDER] ভেরিফায়েড ব্যাখ্যা ও নিয়ম এখানে বসবে।",
        "en": "[PLACEHOLDER] Verified explanation pending scholar review."
      },
      "illustration_key": "posture_qiyam",
      "recitation_id": null,
      "ikhtilaf_note": {
        "id": "ikhtilaf-hand-placement",
        "topic": {
          "bn": "[PLACEHOLDER] হাত বাঁধার স্থান",
          "en": "[PLACEHOLDER] Hand Placement in Qiyam"
        },
        "hanafi_position": {
          "summary": {
            "bn": "[PLACEHOLDER] হানাফি মতের ভেরিফায়েড সারাংশ।",
            "en": "[PLACEHOLDER] Verified Hanafi summary pending."
          },
          "citations": []
        },
        "comparative_positions": [
          {
            "school_or_view": {
              "bn": "[PLACEHOLDER] অন্যান্য গ্রহণযোগ্য মত",
              "en": "[PLACEHOLDER] Other Authentic Scholarly Views"
            },
            "summary": {
              "bn": "[PLACEHOLDER] তুলনামূলক মতের ভেরিফায়েড সারাংশ।",
              "en": "[PLACEHOLDER] Verified comparative summary pending."
            },
            "citations": []
          }
        ],
        "verification": {
          "content_status": "placeholder",
          "scholar_verified": false,
          "reviewed_by": null,
          "reviewed_at": null,
          "source_dataset": null,
          "notes": "UI scaffolding placeholder only"
        }
      },
      "citations": []
    }
  ],
  "verification": {
    "content_status": "placeholder",
    "scholar_verified": false,
    "reviewed_by": null,
    "reviewed_at": null,
    "source_dataset": null,
    "notes": "UI scaffolding placeholder only"
  }
}

## 5. Local User Progress Schema (StorageAdapter)
Stored locally on the user's device (never transmitted externally). Versioned for safe future migrations:
{
  "schemaVersion": 1,
  "preferences": {
    "uiLanguage": "bn",
    "arabicScript": "indopak",
    "fiqhMode": "hanafi",
    "showIkhtilafInline": false,
    "theme": "system"
  },
  "salahProgress": {
    "completedLessonIds": [],
    "quizBestScores": {},
    "lastActiveLessonId": null,
    "studyDates": []
  }
}

## 6. Automated Validation Script Requirements (validate-content.ts)
The CI validation script must fail with a non-zero exit code if any of the following fail:
 * Schema Integrity: Every JSON file matches its Zod schema strictly (strict() mode — unknown stray keys rejected).
 * Referential Integrity: Every recitation_id referenced in a lesson or quiz exists in recitations.json; every asset_key exists in content/audio/salah/.
 * Audio Budget Check: Combined size of all files in content/audio/salah/ does not exceed 8 MB (8,388,608 bytes).
 * Placeholder Leak Guard: If any item has scholar_verified === true, none of its strings may contain [PLACEHOLDER, TODO, or TBD, and required citations arrays must be non-empty.
 * Production Release Gate: When executed with --production flag, zero items may have scholar_verified === false or content_status !== "scholar_verified".

---