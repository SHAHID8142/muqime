# MUQIME — Founder Roadmap, Audit Scorecard & Next-Work Queue

> **Maintained Per Owner Direction (2026-12-30):** No rush to publish on Play Store yet. Focus on deep, multi-source verified Islamic completeness (Daily Duas + Real-Life Salah Masa'il) and best-in-class learning/memorization UX.

---

## Active Queue (Prioritized Order)

### Queue Item 1 — Daily Life Dua & Dhikr Treasury (`feature/dua/`) *(In Progress)*
- [x] **Phase 1 (Complete — `sads-checkpoint-daily-dua-phase1-20261230`):** 28 strictly Sahih/Hasan daily routine duas across 6 life-moment categories (*Sleep & Waking*, *Restroom*, *Eating & Drinking*, *Dressing*, *Home Entry/Exit*, *Travel & Market*) + 25 bundled MIT offline `.m4a` clips (`2.4 MB`) + **4-Stage Guided Memorization Trainer** (Read/Chunk + Cloze/Full Recall + Haptic Counter + Leitner Spaced Review).
- [x] **Phase 2 (Complete — `sads-checkpoint-daily-dua-phase2-20261230`):** **সকাল ও সন্ধ্যার মাসনূন আজকার (Morning & Evening Adhkar)** — 16 strictly Sahih/Hasan adhkar cross-verified across *Hisn al-Muslim*, *Sunnah.com*, and *IslamQA* (excluded 3 weak chains: `Hisn #80`, `Abu Dawud 5073`, `Abu Dawud 5081`), wired with `3x/7x/33x/100x` Haptic Counter and resumable local-first auto-caching + Settings' 1-Tap Offline Downloader (ZERO APK size bloat!).
- [x] **Phase 3 (Complete — `sads-checkpoint-daily-dua-phase3-complete-20261230`):** **বিপদ, দুশ্চিন্তা, রোগ, বৃষ্টি, রাগ, হাঁচি, কবর জিয়ারত ও সামাজিক সুন্নত** — 20 strictly Sahih/Hasan duas across 3 new categories (`distress_relief`, `illness_ruqyah`, `weather_social`) — bringing the complete Daily Life Dua & Dhikr Treasury to **64 multi-source verified Sahih/Hasan duas across 10 categories** (+ 22 Salah/Wudu/Adhan/Mosque duas in Unit 3 = **86 total authentic duas**!).
- [x] **Scholar Review Sync for Daily Duas:** Synced `daily_duas.json` (64 duas across 10 categories) + all 7 Units (`33` lessons, `138` steps, `35` quizzes) into `docs/SCHOLAR_REVIEW_PACK.md` & `docs/SCHOLAR_REVIEW_PACK.html` for `v0.17.0-audit`.

---

### Queue Item 2 — Complete Real-Life Salah Masa'il & Scenarios (`Unit 6: unit-6-masail`) *(COMPLETE — `sads-checkpoint-unit6-salah-masail-20261231`)*
Everything an everyday Muslim faces in real-world Salah, verified from authentic Hanafi primary references (*Nur al-Idah*, *Al-Hidayah*, *Radd al-Muhtar*, *Sahih al-Bukhari/Muslim*) with respectful comparative Ikhtilaf notes:
- [x] **6.1 — ইমামের পেছনে নামাজ বনাম একাকী নামাজ (*Muqtadi vs. Munfarid*):** Jahri vs. Sirri rules, Thana + Hanafi silence behind Imam + respectful Shafi'i Ikhtilaf note, Qawmah (*Sami'Allahu* vs *Rabbana wa lakal hamd* with bundled inline audio), never preceding Imam, and *Luqmah* / *Tasfiq* etiquette.
- [x] **6.2 — কাজা ও উমরি কাজা নামাজের পূর্ণ নিয়ম (*Qada & Umri Qada*):** 5 Fard + Witr Qada, Fajr Sunnah before Zawal exception, *Sahib al-Tartib* (`< 6` vs `>= 6`), practical daily *Umri Qada* plan, and the 3 forbidden solar windows.
- [x] **6.3 — জামাতে দেরিতে যোগ দেওয়া (*Complete Masbuq & Lahiq Encyclopedia*):** Standing upright for Takbir, catching vs. missing Ruku, interactive 1/2/3 missed Rak'ahs & final sitting guides, plus *Lahiq* (broken Wudu mid-congregation).
- [x] **6.4 — সিজদায়ে সাহু — ভুলের সিজদা (*Sajdah al-Sahw*):** Exact 5-step Hanafi sequence (Tashahhud → 1 right Salam → 2 Sujuds → repeat full sitting → 2 Salams) with inline audio, when Wajib vs. unneeded vs. Salah breaks, congregation rules, and respectful Ikhtilaf note.
- [x] **6.5 — মুসাফিরের নামাজ (*Qasr*) ও যানবাহনে নামাজ:** `~78 km / 48 miles` threshold, `< 15 days` vs `>= 15 days` vs indefinite stay, shortening 4-Rak'ah Fard to 2, praying behind resident Imam (full 4) vs. leading residents, and bus/train/plane Salah rules.
- [x] **6.6 — অসুস্থ অবস্থায়, চেয়ারে নামাজ ও নারীদের বিশেষ ফিকহি মাসআলা:** Standing → floor → chair head-gesture (*Ishara*) hierarchy + mosque chair etiquette + Women's *Hayd*, *Nifas* (no Qada for Salah, only Ramadan fasts), and *Istihadah* / *Ma'dhur* fresh-Wudu-per-waqt rule.
- [x] **Unit 6 Mastery Quiz (`q6-1..q6-5`):** 5 scenario-based Bangla + English mastery questions.

---

### Queue Item 3 — Surah Audio Word-by-Word Highlighting & Stronger Active-Ayah Focus *(COMPLETE — `sads-checkpoint-surah-word-by-word-20261231`)*
- [x] **Stronger Active-Ayah Visual Highlight:** Upgraded `SurahStudyView.kt` active Ayah container to calm Sanctuary Emerald tint + `1.5dp` Pine/Emerald border (`#EAF5EC` Light / `#14271D` Dark) + illuminated Deep Pine/Lime Ayah badge.
- [x] **Word-by-Word Real-Time Color Highlighting:** Embedded all `280` verified Al-Husary millisecond word segments across all `56` ayahs (`11` Surahs + Ayatul Kursi) offline in `lessons.json`, added `40ms` change-gated position tracking in `SurahAudioPlayer.kt` + HarfBuzz-safe `AnnotatedString` word color highlighting in `SurahStudyView.kt` + live `"আয়াত X/Y · শব্দ M/N"` dock readout + 56-ayah Indo-Pak/Uthmani alignment guard test.

---

### Queue Item 4 — Complete Adhan & Iqamah Guide (`Unit 7: unit-7-adhan-iqamah`) *(COMPLETE — `sads-checkpoint-unit7-adhan-iqamah-20261231`)*
Deep multi-source verified module covering everything a Muslim needs to know about **Adhan & Iqamah** (Hanafi primary sources: *Nur al-Idah*, *Al-Hidayah*, *Radd al-Muhtar*, *Sahih al-Bukhari/Muslim/Abu Dawud/Tirmidhi* + respectful comparative Ikhtilaf notes + verified Arabic/Indo-Pak/Bangla pronunciation/meaning + bundled offline audio):
- [x] **7.1 — আযানের পূর্ণ বাক্য, অর্থ ও মুয়াযযিনের সুন্নত নিয়ম:** 15 Hanafi phrases + 2 Fajr *As-Salatu Khayrum Minan-Nawm*, Wudu, facing Qiblah, fingers in ears, head turn right/left while keeping chest fixed, *Tarassul*, plus Shafi'i/Maliki *Tarji'* Ikhtilaf.
- [x] **7.2 — ইকামতের পূর্ণ নিয়ম, কীভাবে ও কখন দাঁড়াবেন:** 17-phrase Hanafi Iqamah + Shafi'i/Hanbali 11-phrase Ikhtilaf, exact standing cue at *Hayya 'alal-Falah* (Imam present vs. entering), solo/Qada Iqamah, and Women's Adhan/Iqamah ruling (`woman_note_bn` + `pose_woman_qiyam`).
- [x] **7.3 — আযান ও ইকামতের জবাব, দরুদ ও ওয়াসীলার দোয়া:** Word-by-word replies (*La hawla wa la quwwata illa billah*, *Raditu billahi rabban* [Muslim 386], *Sadaqta wa barirta*, transparent grading on *Aqamahallahu wa adamaha*), plus Post-Adhan Durood & Dua-e-Wasila with bundled offline audio.
- [x] **7.4 — আযান ও ইকামতের মধ্যবর্তী দোয়া, আদব ও বাস্তব মাসআলা:** Accepted Dua window (*Tirmidhi 212 / Abu Dawud 521*), Qur'an/conversation pause, multiple overlapping Adhans, mosque exit (*Muslim 655*), and newborn ear Adhan/Iqamah transparent grading.
- [x] **Unit 7 Mastery Quiz (`q7-1..q7-5`):** 5 Bangla + English mastery questions (temporary reused icons ready for 1-shot swap with `#10–#16` in `assets/staging/PENDING_ASSET_PROMPTS.md`).

---

### Queue Item 5 — Custom Visual Asset Swap + Full Scholar Review Pack Sync & `v0.17.0-audit` Release *(Scholar Pack & Release DONE — Pending Custom Visual Swap Tomorrow)*
- [ ] Swap all temporary Unit 6 (`#1–#9`) & Unit 7 (`#10–#16`) visuals (and optional Daily Dua category icons `#17–#26`) from `assets/staging/PENDING_ASSET_PROMPTS.md` once generated by the founder.
- [x] Regenerated `docs/SCHOLAR_REVIEW_PACK.md` & `docs/SCHOLAR_REVIEW_PACK.html` containing ALL **7 Units** (`lessons.json`) + **64 Daily Duas** (`daily_duas.json`).
- [x] Published `v0.17.0-audit` staging release (`muqime-staging.apk`, `version.json`, `MUQIME-Scholar-Review-Pack.html`) on GitHub Releases.

---

### Queue Item 6 — Pre-Play-Store Production Hardening *(Deferred Until Founder Decides to Publish)*
- [ ] Human Alim/Mufti review & sign-off (`scholar_verified: true`) on `lessons.json` + `daily_duas.json` via `docs/SCHOLAR_REVIEW_PACK.html`.
- [ ] `assembleRelease` R8/ProGuard stress test on physical devices + signed release keystore + Play Store privacy policy & listing assets.
