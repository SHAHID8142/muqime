# LICENSES — bundled asset register (GPL-3.0 compliance)

Every font, illustration and audio file shipped in MUQIME is logged here
before release. Nothing unlogged ships.

| File | Type | Source | Licence | Verified by | Date |
|---|---|---|---|---|---|
| `brand/source/muqime-logo-original.svg`, `brand/source/muqime-notification-original.svg`, `brand/svg/*`, Android launcher/notification/splash vectors | Original Brand Logo & Calligraphy (`مقيم` & `م`) | Founder-authored Adobe Illustrator SVG masters | Project-owned (MUQIME GPL-3.0 repo; brand trademark reserved by founder) | Founder & Agent | 2026-12-28 |
| `app/src/main/res/drawable-nodpi/{calendar_hijri_clay,surah_library_mushaf_clay,learn_3_5_post_salah_clay,learn_3_6_daily_duas_clay,home_sanctuary_lantern_clay,lesson_complete_trophy_clay,offline_audio_ready_clay,pose_takbir,pose_qiyam,pose_ruku,pose_qawmah,pose_sujud,pose_tashahhud,pose_salam}.webp` (14 assets; raw `.jpg` + Photoshop `.png` archived in `assets/staging/`) | Tier 2 Clay Spot Icons (7) & Tier 3 Faceless 2D Salah Posture Diagrams (7) | Generated in founder's official MUQIME Google Flow project (`flow.google.com/project/278cc580-0a62-4d4a-9468-978c08045003`), manually background-removed by founder in Photoshop | Project-owned (MUQIME GPL-3.0 repo; Tier 3 posture diagrams pending human scholar fiqh verification before Play Store launch) | Founder & Agent | 2026-12-28 |
| `app/src/main/res/drawable-nodpi/{lesson_1_1_purity,lesson_1_1_satr,lesson_1_1_niyyah,lesson_1_2_mouth_nose,lesson_1_2_wash_limbs,lesson_1_2_masah,lesson_1_3_sleep,lesson_1_3_valid_shield,lesson_2_5_scale_sahw}.webp` (9 assets; raw `.jpg` + Photoshop `.png` archived in `assets/staging/`) | Tier 2 Clay Per-Step Curriculum Illustrations (Unit 1 & Lesson 2.5) | Generated in founder's official MUQIME Google Flow project (`flow.google.com/project/278cc580-0a62-4d4a-9468-978c08045003`), manually background-removed by founder in Photoshop | Project-owned (MUQIME GPL-3.0 repo) | Founder & Agent | 2026-12-28 |
| `app/src/main/res/font/indopak_quran.otf` | Font (DigitalKhatt IndoPak — Bangladesh/Hafezi Mushaf default) | `DigitalKhatt/indopakfont` release `pre-universal-2026-11-28` (`DigitalKhattIndoPak.otf`) | SIL OFL 1.1 | Agent (verified OTF + OFL.txt) | 2026-12-27 |
| `app/src/main/res/font/amiri_quran.ttf` | Font (Amiri Quran Regular — Uthmani/Madani Mushaf option) | Google Fonts / The Amiri Project (`ofl/amiriquran/AmiriQuran-Regular.ttf`) | SIL OFL 1.1 | Agent (verified TTF + OFL) | 2026-12-27 |
| `app/src/main/assets/content/salah/lessons.json` (Surah Indo-Pak + Uthmani + Duas draft) | Text Data (11 Surahs + Ayatul Kursi + 19 Salah/Wudu/Adhan/Mosque Duas — `scholar_verified: false`) | DigitalKhatt (`digitalkhatt-js` Indo-Pak corpus), `api.alquran.cloud` (`quran-uthmani, bn.bengali, en.sahih, en.transliteration`), Hisnul Muslim (`ThelightHub/dua-api`, `Hisn-Muslim-Json`) | Open-access Quranic/Hadith reference data (pending human scholar sign-off before Play Store release) | Agent (cmap & schema verified) | 2026-12-27 |
| On-demand Surah audio (`ar.husary`, cached locally on device; NOT bundled in repo) | Recitation Audio (Sheikh Mahmoud Khalil Al-Husary, 64kbps MP3) | Islamic Network CDN (`cdn.islamic.network/quran/audio/64/ar.husary/`, EveryAyah) | Permitted on-demand streaming & user-device caching with attribution (copyright remains with reciter) | Agent (verified CDN + GPL separation) | 2026-12-27 |
| `app/src/main/assets/audio/duas/*.m4a` (30 offline audio clips, 4.4 MB total) | Recitation Audio (Wudu Bismillah & closing duas, Salah Adhkar, Dua-e-Qunoot, Adhan & Mosque duas, Takbir, Ta'awwudh, Bismillah, Surah Al-Ikhlas, Istikhara, Janazah & Child Janazah & Salam) | `YousefAsalya/Islamic-Pro-azkar-API` (`audio/*.mp3`, trimmed & encoded cleanly to 48-64kbps mono `.m4a` for offline mobile playback) | MIT License (`free for any use`, explicitly allows modifying & distributing) | Agent (audibly verified every clip & MIT license) | 2026-12-28 |

## To verify before bundling
- Fonts: Noto Serif Bengali, Amiri, Indo-Pak/Uthmani Arabic font licence.
- Illustrations: Google Flow generated, founder-approved (see
  `docs/ASSET_AND_ICON_GUIDE.md` pipeline); record generation date/tool.
- Audio: recitation source + licence per file, 8 MB total budget.
- Icons: lucide-react-native (ISC licence).
