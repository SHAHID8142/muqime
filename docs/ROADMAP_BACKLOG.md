# MUQIME — Founder Roadmap, Audit Scorecard & Next-Work Queue

> **Maintained Per Owner Direction (2026-12-30):** No rush to publish on Play Store yet. Focus on deep, multi-source verified Islamic completeness (Daily Duas + Real-Life Salah Masa'il) and best-in-class learning/memorization UX.

---

## Active Queue (Prioritized Order)

### Queue Item 1 — Daily Life Dua & Dhikr Treasury (`feature/dua/`) *(In Progress)*
- [x] **Phase 1 (Complete — `sads-checkpoint-daily-dua-phase1-20261230`):** 28 strictly Sahih/Hasan daily routine duas across 6 life-moment categories (*Sleep & Waking*, *Restroom*, *Eating & Drinking*, *Dressing*, *Home Entry/Exit*, *Travel & Market*) + 25 bundled MIT offline `.m4a` clips (`2.4 MB`) + **4-Stage Guided Memorization Trainer** (Read/Chunk + Cloze/Full Recall + Haptic Counter + Leitner Spaced Review).
- [x] **Phase 2 (Complete — `sads-checkpoint-daily-dua-phase2-20261230`):** **সকাল ও সন্ধ্যার মাসনূন আজকার (Morning & Evening Adhkar)** — 16 strictly Sahih/Hasan adhkar cross-verified across *Hisn al-Muslim*, *Sunnah.com*, and *IslamQA* (excluded 3 weak chains: `Hisn #80`, `Abu Dawud 5073`, `Abu Dawud 5081`), wired with `3x/7x/33x/100x` Haptic Counter and resumable local-first auto-caching + Settings' 1-Tap Offline Downloader (ZERO APK size bloat!).
- [x] **Phase 3 (Complete — `sads-checkpoint-daily-dua-phase3-complete-20261230`):** **বিপদ, দুশ্চিন্তা, রোগ, বৃষ্টি, রাগ, হাঁচি, কবর জিয়ারত ও সামাজিক সুন্নত** — 20 strictly Sahih/Hasan duas across 3 new categories (`distress_relief`, `illness_ruqyah`, `weather_social`) — bringing the complete Daily Life Dua & Dhikr Treasury to **64 multi-source verified Sahih/Hasan duas across 10 categories** (+ 22 Salah/Wudu/Adhan/Mosque duas in Unit 3 = **86 total authentic duas**!).
- [ ] **Scholar Review Sync for Daily Duas:** Append `daily_duas.json` (64 duas) into `docs/SCHOLAR_REVIEW_PACK.md` & `SCHOLAR_REVIEW_PACK.html` alongside Queue 2 Salah Masa'il once Queue 2 completes.

---

### Queue Item 2 — Complete Real-Life Salah Masa'il & Scenarios (`Unit 2 / Dedicated Masa'il Module`) *(Owner Request 2026-12-30)*
Everything an everyday Muslim faces in real-world Salah, verified from authentic Hanafi primary references (*Nur al-Idah*, *Al-Hidayah*, *Radd al-Muhtar*, *Sahih al-Bukhari/Muslim*) with respectful comparative Ikhtilaf notes:
- [ ] **ইমামের পেছনে নামাজ বনাম একাকী নামাজ (*Muqtadi vs. Munfarid*):**
  - Exact step-by-step comparison table & visual guide: what a follower recites vs. remains silent during **Jahri (aloud)** and **Sirri (silent)** prayers (Thana, Ta'awwudh, Fatihah/Surah behind Imam in Hanafi fiqh + respectful Shafi'i Ikhtilaf note, silent Ameen, Ruku/Sujud tasbih, Qawmah *Rabbana wa lakal hamd*, Tashahhud, following Imam's Salam).
  - Rules of joining, not preceding the Imam, and what happens if Imam makes a mistake (*Luqmah* / saying *SubhanAllah*).
- [ ] **কাজা নামাজের পূর্ণ নিয়ম (*Qada Salah — Missed Prayers*):**
  - Which prayers have Qada (**5 Fard + Witr**; Sunnah rules including Fajr Sunnah before Zawal).
  - Single missed prayer vs. *Sahib al-Tartib* (strict chronological order when ≤ 5 missed prayers).
  - **উমরি কাজা (*Umri Qada*):** Practical, encouraging, guilt-free step-by-step plan for someone making up months or years of past missed prayers.
  - Forbidden times when Qada cannot be prayed (exact sunrise, zenith, sunset).
- [ ] **জামাতে দেরিতে যোগ দেওয়া (*Complete Masbuq Encyclopedia*):**
  - Audit and expand existing 19 Masbuq scenarios so **every single case** is visual & crystal clear: catching Ruku vs. missing Ruku, catching 1st/2nd/3rd/4th Rak'ah in 2/3/4-Rak'ah prayers, joining in the final sitting (*Tashahhud*), and how to stand up & complete missed rak'ahs with exact Qira'ah & sitting order (including *Mudrik* vs. *Lahiq* vs. *Masbuq*).
- [ ] **সিজদায়ে সাহু — ভুলের সিজদা (*Sajdah al-Sahw* Dedicated Practical Guide):**
  - Clear visual flow of *when* Sajdah al-Sahw is Wajib (forgetting 1st sitting, missing a Wajib, delaying a Fard, adding extra Ruku/sitting) vs. when it is NOT needed vs. when Salah breaks.
  - Exact step-by-step Hanafi performance: finish Tashahhud → Salam to right only → 2 Sujud → re-recite Tashahhud + Durood + Dua Masurah → Salam right & left.
- [ ] **মুসাফিরের নামাজ (*Qasr — Traveler's Prayer*):**
  - Distance threshold (~78 km / 48 miles), stay duration (`< 15 days` = Qasr vs. `>= 15 days` = full), shortening 4-Rak'ah Fard to 2 Rak'ahs, praying behind a resident Imam (must complete 4) vs. leading residents, praying on bus/train/plane.
- [ ] **অসুস্থ অবস্থায় ও বসে/চেয়ারে নামাজ (*Praying While Ill / Seated*):**
  - Standing with support → sitting on floor → chair etiquette (exact rules on Ruku/Sujud inclination *Ishara*) → praying lying down.
- [ ] **নারীদের বিশেষ ফিকহি পরিস্থিতি (*Women's Practical Salah Masa'il*):**
  - Exemption during *Hayd / Nifas* (no Qada for Salah, Qada only for Ramadan fasts), *Istihadah* (continuous bleeding Wudu rule), modest covering, praying at home vs. mosque.

---

### Queue Item 3 — Surah Audio Word-by-Word Highlighting & Stronger Active-Ayah Focus *(Owner Audit Finding 2026-12-30)*
- [ ] **Stronger Active-Ayah Visual Highlight (Quick Polish):** Upgrade `SurahStudyView.kt` active Ayah from subtle gray `surfaceRecessed` to a clear, calm Sanctuary emerald border + subtle highlight tint + active Arabic color emphasis.
- [ ] **Word-by-Word Karaoke Color Highlighting (Real-Time Sync):** Fetch verified millisecond word-level timing segments for Sheikh Al-Husary across all 11 Surahs + Ayatul Kursi (`56` ayahs), store offline in `lessons.json` (or companion `surah_word_timings.json`), and color-highlight the exact Arabic word currently being recited in real time!

---

### Queue Item 4 — Pre-Play-Store Production Hardening *(Deferred Until Founder Decides to Publish)*
- [ ] Human Alim/Mufti review & sign-off (`scholar_verified: true`) on `lessons.json` + `daily_duas.json` via `docs/SCHOLAR_REVIEW_PACK.html`.
- [ ] `assembleRelease` R8/ProGuard stress test on physical devices + signed release keystore + Play Store privacy policy & listing assets.
