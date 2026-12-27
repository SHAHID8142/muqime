# LICENSES — bundled asset register (GPL-3.0 compliance)

Every font, illustration and audio file shipped in MUQIME is logged here
before release. Nothing unlogged ships.

| File | Type | Source | Licence | Verified by | Date |
|---|---|---|---|---|---|
| `app/src/main/res/font/indopak_quran.otf` | Font (DigitalKhatt IndoPak — Bangladesh/Hafezi Mushaf default) | `DigitalKhatt/indopakfont` release `pre-universal-2026-11-28` (`DigitalKhattIndoPak.otf`) | SIL OFL 1.1 | Agent (verified OTF + OFL.txt) | 2026-12-27 |
| `app/src/main/res/font/amiri_quran.ttf` | Font (Amiri Quran Regular — Uthmani/Madani Mushaf option) | Google Fonts / The Amiri Project (`ofl/amiriquran/AmiriQuran-Regular.ttf`) | SIL OFL 1.1 | Agent (verified TTF + OFL) | 2026-12-27 |
| On-demand Surah audio (`ar.husary`, cached locally on device; NOT bundled in repo) | Recitation Audio (Sheikh Mahmoud Khalil Al-Husary, 64kbps MP3) | Islamic Network CDN (`cdn.islamic.network/quran/audio/64/ar.husary/`, EveryAyah) | Permitted on-demand streaming & user-device caching with attribution (copyright remains with reciter) | Agent (verified CDN + GPL separation) | 2026-12-27 |

## To verify before bundling
- Fonts: Noto Serif Bengali, Amiri, Indo-Pak/Uthmani Arabic font licence.
- Illustrations: Google Flow generated, founder-approved (see
  `docs/ASSET_AND_ICON_GUIDE.md` pipeline); record generation date/tool.
- Audio: recitation source + licence per file, 8 MB total budget.
- Icons: lucide-react-native (ISC licence).
