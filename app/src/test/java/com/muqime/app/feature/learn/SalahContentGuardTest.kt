package com.muqime.app.feature.learn

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class SalahContentGuardTest {

    @Test
    fun lessonsJsonParsesCleanlyAndEnforcesSafetyGates() {
        val candidates = listOf(
            File("src/main/assets/content/salah/lessons.json"),
            File("app/src/main/assets/content/salah/lessons.json"),
        )
        val file = candidates.firstOrNull { it.exists() }
            ?: error("Could not locate lessons.json in ${candidates.map { it.absolutePath }}")

        val curriculum = SalahContentRepository.parse(file.readText())
        assertEquals("draft_curated", curriculum.contentStatus)
        assertFalse("Must remain false until human scholar signs off", curriculum.scholarVerified)
        assertEquals(7, curriculum.units.size)

        val drawableDir = listOf(
            File("src/main/res/drawable-nodpi"),
            File("app/src/main/res/drawable-nodpi"),
        ).first { it.exists() }
        val duaAudioDir = listOf(
            File("src/main/assets/audio/duas"),
            File("app/src/main/assets/audio/duas"),
        ).first { it.exists() }
        val totalAudioBytes = duaAudioDir.listFiles()?.sumOf { it.length() } ?: 0L
        assertTrue("Offline Dua audio bundle must stay under 8 MB", totalAudioBytes in 1L..8_388_608L)

        curriculum.units.forEach { unit ->
            assertTrue("Unit ${unit.number} must have at least 5 quiz questions", unit.quiz.size >= 5)
            unit.quiz.forEach { q ->
                assertFalse("Quiz ${q.id} must not contain [PLACEHOLDER]", q.questionBn.contains("[PLACEHOLDER]") || q.questionEn.contains("[PLACEHOLDER]"))
                assertFalse("Quiz ${q.id} options must not contain [PLACEHOLDER]", q.optionsBn.any { it.contains("[PLACEHOLDER]") } || q.optionsEn.any { it.contains("[PLACEHOLDER]") })
                assertFalse("Quiz ${q.id} explanation must not contain [PLACEHOLDER]", q.explanationBn.contains("[PLACEHOLDER]") || q.explanationEn.contains("[PLACEHOLDER]"))
                assertTrue("Quiz ${q.id} correctIndex out of range", q.correctIndex in q.optionsBn.indices && q.correctIndex in q.optionsEn.indices)
            }
        }

        val allLessons = curriculum.units.flatMap { it.lessons }
        assertEquals(33, allLessons.size)
        allLessons.forEach { lesson ->
            assertTrue("Lesson ${lesson.id} must have steps", lesson.steps.isNotEmpty())
            lesson.steps.forEach { step ->
                assertFalse("Step ${step.id} must not contain [PLACEHOLDER]", step.bodyBn.contains("[PLACEHOLDER]") || step.bodyEn.contains("[PLACEHOLDER]"))
                assertTrue("Step ${step.id} must cite a real sourceEdition", !step.sourceEdition.isNullOrBlank())
                step.illustrationAsset?.let { asset ->
                    assertTrue(
                        "Illustration drawable $asset.webp missing in drawable-nodpi/",
                        File(drawableDir, "$asset.webp").exists(),
                    )
                }
                step.womanIllustrationAsset?.let { asset ->
                    assertTrue(
                        "Woman illustration drawable $asset.webp missing in drawable-nodpi/",
                        File(drawableDir, "$asset.webp").exists(),
                    )
                }
                if (step.ayahs.isNotEmpty() || step.duas.isNotEmpty()) {
                    step.ayahs.forEach { a ->
                        assertFalse("Ayah arabic must not contain BOM", a.arabic.startsWith("\ufeff"))
                        assertTrue("Ayah ${a.number} must have Indo-Pak Arabic script", a.arabicIndopak.isNotBlank())
                        assertFalse(
                            "Indo-Pak Arabic must never contain Private Use Area glyphs (causes '?' notdef boxes)",
                            a.arabicIndopak.any { it.code in 0xE000..0xF8FF },
                        )
                        assertFalse(
                            "Indo-Pak Arabic must not contain BiDi override controls",
                            a.arabicIndopak.any { it == '\u202E' || it == '\u202D' || it == '\u200F' },
                        )
                        assertTrue("Ayah ${a.number} must have valid globalNumber", a.globalNumber in 1..6236)
                        assertTrue("Ayah ${a.number} must have allowlisted HTTPS audioUrl", SurahAudioCache.isAllowedUrl(a.audioUrl))
                        assertTrue("Ayah ${a.number} must have verified English transliteration", !a.transliterationEn.isNullOrBlank())
                        assertTrue(
                            "Ayah ${step.id}:${a.number} must have Bangla pronunciation without [PLACEHOLDER]",
                            !a.transliterationBn.isNullOrBlank() && !a.transliterationBn.contains("[PLACEHOLDER]"),
                        )
                        assertTrue("Ayah ${a.number} must have Bangla & English meaning", a.bn.isNotBlank() && a.en.isNotBlank())
                    }
                    if (step.ayahs.isNotEmpty()) {
                        val t = step.surahTafsir
                        requireNotNull(t) { "Surah step ${step.id} must include surah_tafsir" }
                        val fields = listOf(
                            t.classificationBn, t.classificationEn,
                            t.introBn, t.introEn,
                            t.shaanENuzulBn, t.shaanENuzulEn,
                            t.summaryBn, t.summaryEn,
                            t.virtuesBn, t.virtuesEn,
                            t.sourcesBn, t.sourcesEn,
                        )
                        assertTrue("Surah ${step.id} tafsir fields must all be non-blank", fields.all { it.isNotBlank() })
                        assertFalse("Surah ${step.id} tafsir must not contain [PLACEHOLDER]", fields.any { it.contains("[PLACEHOLDER]") })
                    }
                    step.duas.forEach { d ->
                        assertTrue("Dua ${d.id} must have Arabic & Indo-Pak Arabic", d.arabic.isNotBlank() && d.arabicIndopak.isNotBlank())
                        assertFalse(
                            "Dua ${d.id} Indo-Pak Arabic must never contain Private Use Area glyphs",
                            d.arabicIndopak.any { it.code in 0xE000..0xF8FF },
                        )
                        assertTrue("Dua ${d.id} must have Bangla pronunciation", d.transliterationBn.isNotBlank())
                        assertTrue("Dua ${d.id} must have Bangla & English meaning", d.bn.isNotBlank() && d.en.isNotBlank())
                        val duaAudioKey = d.audioAsset
                        assertTrue("Dua ${d.id} must have audio_asset", !duaAudioKey.isNullOrBlank())
                        assertTrue(
                            "Dua ${d.id} audio file $duaAudioKey.m4a missing in assets/audio/duas/",
                            File(duaAudioDir, "$duaAudioKey.m4a").exists(),
                        )
                    }
                }
                step.inlinePhrases.forEach { p ->
                    assertTrue("Inline phrase ${p.id} must have Arabic & Indo-Pak Arabic", p.arabic.isNotBlank() && p.arabicIndopak.isNotBlank())
                    assertTrue("Inline phrase ${p.id} must have Bangla & English meaning", p.bn.isNotBlank() && p.en.isNotBlank())
                    val pAudioKey = p.audioAsset
                    assertTrue("Inline phrase ${p.id} must have audio_asset", !pAudioKey.isNullOrBlank())
                    assertTrue(
                        "Inline phrase ${p.id} audio file $pAudioKey.m4a missing",
                        File(duaAudioDir, "$pAudioKey.m4a").exists(),
                    )
                }
            }
        }
        val lessonsById = curriculum.units.flatMap { it.lessons }.associateBy { it.id }
        listOf("2.2", "2.3", "2.4", "4.1", "4.2", "4.3", "4.4", "5.1", "5.2", "5.3", "5.4", "6.1", "6.2", "6.3", "6.4", "6.5", "6.6", "7.1", "7.2", "7.3", "7.4").forEach { pid ->
            val pLesson = lessonsById[pid]!!
            if (pid in setOf("2.2", "2.3", "2.4")) {
                assertTrue(
                    "Fard lesson $pid must include inline Masbuq latecomer scenarios",
                    pLesson.steps.any { it.masbuqScenarios.isNotEmpty() },
                )
            }
            assertTrue(
                "Prayer lesson $pid must include chronological visual action_stages",
                pLesson.steps.all { it.actionStages.isNotEmpty() || it.masbuqScenarios.isNotEmpty() },
            )
            pLesson.steps.forEach { st ->
                assertFalse(
                    "Prayer step ${st.id} must keep all content inline without cross-nav redirects",
                    st.bodyBn.contains("পাঠে রয়েছে") || st.bodyBn.contains("পাঠে দেখুন"),
                )
            }
        }
    }

    @Test
    fun allBundledIndoPakAndUthmaniCodepointsExistInBundledFontCmaps() {
        val lessonsFile = listOf(
            File("src/main/assets/content/salah/lessons.json"),
            File("app/src/main/assets/content/salah/lessons.json"),
        ).first { it.exists() }
        val indoPakFont = listOf(
            File("src/main/res/font/indopak_quran.otf"),
            File("app/src/main/res/font/indopak_quran.otf"),
        ).first { it.exists() }
        val uthmaniFont = listOf(
            File("src/main/res/font/amiri_quran.ttf"),
            File("app/src/main/res/font/amiri_quran.ttf"),
        ).first { it.exists() }

        val indoPakCmap = parseFontCmap(indoPakFont.readBytes())
        val uthmaniCmap = parseFontCmap(uthmaniFont.readBytes())
        val curriculum = SalahContentRepository.parse(lessonsFile.readText())

        curriculum.units.flatMap { it.lessons }.flatMap { it.steps }.forEach { step ->
            step.bismillahIndopak?.forEach { ch ->
                if (ch != ' ') {
                    assertTrue(
                        "Missing glyph U+${ch.code.toString(16)} in indopak_quran.otf (bismillah of ${step.id})",
                        ch.code in indoPakCmap,
                    )
                }
            }
            step.ayahs.forEach { ayah ->
                ayah.arabicIndopak.forEach { ch ->
                    if (ch != ' ') {
                        assertTrue(
                            "Missing glyph U+${ch.code.toString(16)} in indopak_quran.otf (${step.id}:${ayah.number})",
                            ch.code in indoPakCmap,
                        )
                    }
                }
                ayah.arabic.forEach { ch ->
                    if (ch != ' ') {
                        assertTrue(
                            "Missing glyph U+${ch.code.toString(16)} in amiri_quran.ttf (${step.id}:${ayah.number})",
                            ch.code in uthmaniCmap,
                        )
                    }
                }
            }
            step.duas.forEach { dua ->
                dua.arabicIndopak.forEach { ch ->
                    if (ch != ' ') {
                        assertTrue(
                            "Missing glyph U+${ch.code.toString(16)} in indopak_quran.otf (dua ${dua.id})",
                            ch.code in indoPakCmap,
                        )
                    }
                }
                dua.arabic.forEach { ch ->
                    if (ch != ' ') {
                        assertTrue(
                            "Missing glyph U+${ch.code.toString(16)} in amiri_quran.ttf (dua ${dua.id})",
                            ch.code in uthmaniCmap,
                        )
                    }
                }
            }
            step.inlinePhrases.forEach { phrase ->
                phrase.arabicIndopak.forEach { ch ->
                    if (ch != ' ') {
                        assertTrue(
                            "Missing glyph U+${ch.code.toString(16)} in indopak_quran.otf (phrase ${phrase.id})",
                            ch.code in indoPakCmap,
                        )
                    }
                }
                phrase.arabic.forEach { ch ->
                    if (ch != ' ') {
                        assertTrue(
                            "Missing glyph U+${ch.code.toString(16)} in amiri_quran.ttf (phrase ${phrase.id})",
                            ch.code in uthmaniCmap,
                        )
                    }
                }
            }
        }
    }

    private fun parseFontCmap(bytes: ByteArray): Set<Int> {
        fun u16(off: Int): Int = ((bytes[off].toInt() and 0xFF) shl 8) or (bytes[off + 1].toInt() and 0xFF)
        fun u32(off: Int): Int =
            ((bytes[off].toInt() and 0xFF) shl 24) or
                ((bytes[off + 1].toInt() and 0xFF) shl 16) or
                ((bytes[off + 2].toInt() and 0xFF) shl 8) or
                (bytes[off + 3].toInt() and 0xFF)

        val numTables = u16(4)
        var cmapOff = -1
        for (i in 0 until numTables) {
            val rec = 12 + i * 16
            val tag = String(bytes, rec, 4, Charsets.US_ASCII)
            if (tag == "cmap") {
                cmapOff = u32(rec + 8)
                break
            }
        }
        require(cmapOff > 0) { "cmap table not found in font" }

        val supported = HashSet<Int>()
        val numSub = u16(cmapOff + 2)
        for (i in 0 until numSub) {
            val subOff = cmapOff + u32(cmapOff + 4 + i * 8 + 4)
            when (u16(subOff)) {
                4 -> {
                    val segCount = u16(subOff + 6) / 2
                    val endOff = subOff + 14
                    val startOff = endOff + segCount * 2 + 2
                    for (s in 0 until segCount) {
                        val start = u16(startOff + s * 2)
                        val end = u16(endOff + s * 2)
                        if (start != 0xFFFF) {
                            for (cp in start..end) supported.add(cp)
                        }
                    }
                }
                12 -> {
                    val nGroups = u32(subOff + 12)
                    for (g in 0 until nGroups) {
                        val base = subOff + 16 + g * 12
                        val start = u32(base)
                        val end = u32(base + 4)
                        for (cp in start..end) supported.add(cp)
                    }
                }
            }
        }
        return supported
    }

    @Test
    fun bundledLessonsJsonHasZeroPlaceholdersOrRawFootnoteArtifacts() {
        val raw = File("src/main/assets/content/salah/lessons.json").readText(Charsets.UTF_8)
        assertFalse(
            "lessons.json must contain zero [PLACEHOLDER] markers",
            raw.contains("[PLACEHOLDER]", ignoreCase = true),
        )
        assertFalse(
            "lessons.json must contain zero concatenated ')(' Hisnul Muslim footnote markers",
            raw.contains(")("),
        )
        assertFalse(
            "lessons.json must contain zero malformed stray '.’(' or '.(' footnote markers",
            raw.contains(".’(") || raw.contains(".("),
        )
        assertFalse(
            "lessons.json must contain zero legacy OCR garbled characters or stray Bengali footnote brackets",
            raw.contains("ƒ") || Regex("\\[[০-৯]+\\]").containsMatchIn(raw),
        )
    }

    @Test
    fun allSurahAyahsHaveAlignedAlHusaryWordTimingsForIndoPakAndUthmani() {
        val lessonsFile = listOf(
            File("src/main/assets/content/salah/lessons.json"),
            File("app/src/main/assets/content/salah/lessons.json"),
        ).first { it.exists() }
        val curriculum = SalahContentRepository.parse(lessonsFile.readText())
        val allAyahs = curriculum.units.flatMap { it.lessons }.flatMap { it.steps }.flatMap { it.ayahs }
        assertEquals("Expected all 56 bundled ayahs", 56, allAyahs.size)

        allAyahs.forEach { ayah ->
            assertTrue("Ayah ${ayah.globalNumber} must include word_timings", ayah.wordTimings.isNotEmpty())
            val uthWords = countSpokenQuranWords(ayah.arabic)
            val indoWords = countSpokenQuranWords(ayah.arabicIndopak)
            assertEquals("Indo-Pak & Uthmani word count mismatch on global ayah ${ayah.globalNumber}", uthWords, indoWords)

            val coveredWords = ayah.wordTimings.map { seg ->
                assertTrue("Timing segment must have [wordIdx, startMs, endMs]", seg.size == 3)
                assertTrue("Segment endMs must exceed startMs on global ayah ${ayah.globalNumber}", seg[2] > seg[1])
                seg[0]
            }.toSet()
            assertEquals(
                "word_timings must cover exact words 1..$uthWords on global ayah ${ayah.globalNumber}",
                (1..uthWords).toSet(),
                coveredWords,
            )

            // Verify every word index maps cleanly to a valid character range in both scripts
            for (w in 1..uthWords) {
                val rUth = findQuranWordRange(ayah.arabic, w)
                val rIndo = findQuranWordRange(ayah.arabicIndopak, w)
                assertTrue("Missing Uthmani range for word $w on ${ayah.globalNumber}", rUth != null && !rUth.isEmpty())
                assertTrue("Missing Indo-Pak range for word $w on ${ayah.globalNumber}", rIndo != null && !rIndo.isEmpty())
            }
        }

        // Verify live position resolver on Al-Fatihah 1:1 (global 1: [[1,0,540],[2,540,1350],[3,1350,2356],[4,2356,4810]])
        val fatihah1 = allAyahs.first { it.globalNumber == 1 }
        assertEquals(1, fatihah1.activeWordIndexAt(0))
        assertEquals(1, fatihah1.activeWordIndexAt(300))
        assertEquals(2, fatihah1.activeWordIndexAt(600))
        assertEquals(3, fatihah1.activeWordIndexAt(1500))
        assertEquals(4, fatihah1.activeWordIndexAt(2400))
        assertEquals(null, fatihah1.activeWordIndexAt(-1))
    }

    @Test
    fun audioCacheEnforcesStrictHostAllowlistAndFileValidation() {
        assertTrue(SurahAudioCache.isAllowedUrl("https://cdn.islamic.network/quran/audio/64/ar.husary/1.mp3"))
        assertFalse(SurahAudioCache.isAllowedUrl("http://cdn.islamic.network/quran/audio/64/ar.husary/1.mp3"))
        assertFalse(SurahAudioCache.isAllowedUrl("https://evil.example.com/1.mp3"))
        assertFalse(SurahAudioCache.isAllowedUrl("https://cdn.islamic.network/quran/audio/64/ar.husary/1.exe"))

        val tmpDir = kotlin.io.path.createTempDirectory("muqime_audio_test").toFile()
        try {
            assertFalse(SurahAudioCache.isCached(tmpDir, 1))
            val f = SurahAudioCache.fileFor(tmpDir, 1)
            f.writeBytes(ByteArray(100)) // too small / corrupt
            assertFalse("Files <= 1024 bytes must be treated as invalid cache", SurahAudioCache.isCached(tmpDir, 1))
            f.writeBytes(ByteArray(2048)) // valid mp3 size
            assertTrue("Files > 1024 bytes must be recognized as cached", SurahAudioCache.isCached(tmpDir, 1))
        } finally {
            tmpDir.deleteRecursively()
        }
    }
}
