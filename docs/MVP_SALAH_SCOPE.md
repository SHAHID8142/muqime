# MUQIME — v1.0 MVP Scope: Salah Learning (নামাজ শিক্ষা)

> **Status:** Locked v1.0 Boundary Specification  
> **Rule:** Anything not explicitly listed under "In Scope (v1.0)" is **out of scope** for the initial release. AI coding agents must reject or defer feature additions outside this boundary until v1.0 ships.

---

## 1. Product Goal & Learning Model

Build a distraction-free, offline-first, micro-learning course that takes a beginner or returning learner from zero to performing the **5 daily Fard prayers** accurately and confidently.

- **Primary Audience:** Bangla-speaking learners in Bangladesh (`bn` default UI, `en` toggleable).
- **Script Defaults:** Indo-Pak / Noorani Arabic script by default, switchable to Uthmani / Madani script at any time.
- **Micro-Learning Format:**
  - Short, focused lessons (2–4 minutes each) presented as structured interactive step cards.
  - Inline offline audio playback for every Arabic recitation card.
  - Short end-of-lesson and end-of-unit mastery quizzes (multiple-choice and sequence-ordering).
  - Local-only progress tracking (completed lessons, mastery state, daily study streak)—zero accounts, zero leaderboards, zero manipulative streak-loss paywalls.

---

## 2. In Scope: Exact v1.0 Curriculum

v1.0 consists of **3 sequential Units (11 structured lessons + 3 unit quizzes)**.

### Unit 1: Taharah & Wudu (পবিত্রতা ও অজু)
1. **Lesson 1.1 — Prerequisites of Salah (নামাজের বাইরের ফরজ / শর্তসমূহ):** Purity of body, clothes, and place; Satr; facing Qibla; proper time; intention (*Niyyah* as a matter of the heart).
2. **Lesson 1.2 — Wudu Step-by-Step (অজুর পূর্ণ নিয়ম):** Sequential breakdown distinguishing Fard (obligatory) acts from Sunnah acts, with clean instructional visuals.
3. **Lesson 1.3 — What Invalidates Wudu (অজু ভঙ্গের কারণসমূহ):** Core nullifiers explained clearly with practical everyday examples.
4. **Unit 1 Quiz:** 5–7 interactive scenario and sequence questions.

### Unit 2: Structure of the 5 Daily Fard Prayers (৫ ওয়াক্ত ফরজ নামাজের কাঠামো)
1. **Lesson 2.1 — Core Postures & Pillars (নামাজের রুকন ও ভঙ্গিমা):** Qiyam, Ruku, Qawmah, Sujud, Jalsah, Qa'dah, and Salam—distinguishing Fard, Wajib, and Sunnah acts clearly.
2. **Lesson 2.2 — 2-Rak'ah Fard Flow (ফজর নামাজের পূর্ণ ধাপ):** Step-by-step walkthrough from Takbir Tahrimah to Salam.
3. **Lesson 2.3 — 3-Rak'ah Fard Flow (মাগরিব নামাজের পূর্ণ ধাপ):** Focus on the first sitting (*Qa'dah Ula*) and what changes in the 3rd rak'ah.
4. **Lesson 2.4 — 4-Rak'ah Fard Flow (যোহর, আসর ও এশা):** Audible (*Jahri*) vs. silent (*Sirri*) recitation rules and the 3rd/4th rak'ah structure.
5. **Lesson 2.5 — Common Mistakes & What Invalidates Salah (সাধারণ ভুল ও নামাজ ভঙ্গের কারণ):** High-frequency beginner errors and core invalidators.
6. **Unit 2 Quiz:** Interactive posture/rak'ah sequence check + practical scenario questions.

### Unit 3: Essential Recitations & Offline Audio (প্রয়োজনীয় তেলাওয়াত ও দোয়া)
Each recitation card includes: **Arabic (Indo-Pak + Uthmani)**, **Bangla & English Meaning**, **Optional Phonetic Aid** *(with an explicit note that audio listening is superior to Bangla/English transliteration)*, **Offline Audio**, and **Primary Source Reference**.

1. **Lesson 3.1 — Takbirat & Postural Adhkar:** Takbir Tahrimah, Thana (*Subhanakallahumma*), Ruku tasbih, rising from Ruku (*Sami'allahu... / Rabbana...*), Sujud tasbih, and the supplication between the two prostrations.
2. **Lesson 3.2 — Surah Al-Fatihah (সূরা ফাতিহা):** Ayah-by-ayah breakdown with audio and meaning.
3. **Lesson 3.3 — 4 Beginner Short Surahs (৪টি ছোট সূরা):**
   - Surah Al-Kawthar (108)
   - Surah Al-Ikhlas (112)
   - Surah Al-Falaq (113)
   - Surah An-Nas (114)
4. **Lesson 3.4 — Sitting Recitations & Closing:** Tashahhud (*At-Tahiyyat*), Durood Ibrahim, Dua Masurah, and Salam.
5. **Unit 3 Quiz:** Audio-to-posture matching and meaning recall checks.

---

## 3. Fiqh & Ikhtilaf Policy (Mandatory)

Salah practice in Bangladesh involves well-known, mainstream scholarly differences (*Ikhtilaf*). Handling this carelessly destroys trust.

1. **Default Track (`hanafi`):**
   - Clearly labeled in settings and lesson headers as **"হানাফি (ডিফল্ট)" / "Hanafi (Default)"** to match the majority practice in Bangladesh.
   - Uses standard Hanafi classifications (Fard, Wajib, Sunnah) where applicable.
2. **Comparative Ikhtilaf Toggle (`comparative`):**
   - Users can enable **"অন্যান্য গ্রহণযোগ্য মত দেখান" / "Show Authentic Scholarly Differences"** in Settings (or tap an inline expandable **"ইখতিলাফ নোট"** drawer on relevant cards).
   - Required Ikhtilaf coverage points within v1.0 scope:
     - Hand placement during Qiyam (below navel vs. on chest)
     - *Raf' al-Yadayn* (raising hands only at Takbir Tahrimah vs. before/after Ruku)
     - Saying *Ameen* silently vs. aloud
     - Finger movement/pointing in Tashahhud
     - Posture notes for women in Salah (traditional Hanafi distinction vs. scholarly views holding identical postures for men and women)
     - Saying *Bismillah* silently vs. aloud in audible prayers
3. **Strict Tone & Evidence Rules:**
   - Never use sectarian, dismissive, or absolute language (never label another valid mainstream scholarly view as "wrong" or "invalid").
   - Every ruling and every Ikhtilaf note must cite its verifiable primary reference (Quran, Hadith collection + narrator/grading, or recognized classical Fiqh work)—populated strictly by human-curated, scholar-reviewed content files, never invented by AI.

---

## 4. Phased Curriculum Roadmap (Owner Spec Pivot — 2026-12-28)

Curriculum architecture scales sequentially across prayer categories; **only one category/phase is built and verified at a time**:

| Phase | Target Scope | Rules & Status |
| :--- | :--- | :--- |
| **Phase 1 (Built)** | Complete Granular Wudu (inline opening/closing duas + audio), Complete 2/3/4-Rak'ah Fard Single-Flow Guides (start-to-finish recitations, inline audio, and *Masbuq* congregation/latecomer rules), Dua-e-Qunoot & Dua Audio | Built & verified in Chunk 1–3 (`scholar_verified: false` pending Alim review) |
| **Phase 2 (Active Built)** | Sunnah Prayers (2 & 4 Rak'ah *Mu'akkadah* & *Ghayr Mu'akkadah*, daily 12 Mu'akkadah, missed Fajr/Zuhr Sunnah rulings & inline audio) | Built in Chunk 4 (`scholar_verified: false` pending Alim review) |
| **Phase 3 (Built)** | Witr (3 Rak'ah with Dua-e-Qunoot), Nafl (*Tahajjud*, *Ishraq/Duha*, *Tahiyyatul Wudu/Masjid*, *Salatul Shukr/Tawbah* & *Istikhara*), Eid (6 extra Takbirs), and *Janazah* (4-Takbir Prayer + Adult & Child Duas) | Built in Chunk 5 (`scholar_verified: false` pending Alim review) |
| **Phase 4 (Owner Pivot 2026-12-30)** | **Unit 1 Single-Page Taharah & Wudu Overhaul + Men/Women Guide Profile:** Moved `নামাজের শর্তসমূহ` (`2.0`) to Unit 2 per classical *Kitab al-Taharah / Kitab al-Salah* ordering; added `1.1 পবিত্রতার গুরুত্ব, প্রকারভেদ ও গোসল` (incl. *Sahih Muslim 330* braided hair ruling); converted Unit 1 (`1.1`, `1.2`, `1.3`) to single-page visual scroll guides with 7 faceless Wudu boundary diagrams & 2-semantic-color nullifiers; added `পুরুষ / নারী` profile switcher with 7 faceless Hanafi women's Salah posture diagrams & respectful Ikhtilaf notes | Built (`scholar_verified: false` pending Alim review) |
| **Still Permanently Excluded** | User Accounts, Cloud Sync, Leaderboards, AI Fatwa / Islamic Q&A Chatbot | Permanently out of scope |

---

## 5. v1.0 Definition of Done (Release Gate)

v1.0 cannot be published to Google Play or public Web hosting until **all** conditions below are met:

1. All 3 Units (11 lessons + 3 quizzes) are implemented end-to-end and playable offline on both **Android** and **Web**.
2. Every content JSON file passes strict Zod schema validation with zero warnings.
3. **100% of production-shipped religious content** carries `"scholar_verified": true` with documented reviewer attribution (qualified Alim/Hafiz review completed).
4. Both Bangla (default) and English UI dictionaries have 100% key coverage with no fallback keys exposed.
5. Indo-Pak (default) and Uthmani Arabic scripts render cleanly on physical Android devices with no clipped diacritics (*harakat*) or clipped Bangla *matra*.
6. Bundled offline audio plays cleanly in Airplane Mode and total v1.0 audio payload remains under **8 MB**.
7. All automated CI checks (`tsc`, lint, content validation, unit tests, web export) pass on `main`.
