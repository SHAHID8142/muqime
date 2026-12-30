package com.muqime.app.feature.dua

import com.muqime.app.core.audio.OfflineAudioStorage
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.nio.ByteBuffer
import java.nio.ByteOrder

class DailyDuaContentGuardTest {

    private fun repoFile(relPath: String): File {
        val candidates = listOf(
            File(relPath),
            File("app/$relPath"),
            File("../app/$relPath"),
        )
        return candidates.firstOrNull { it.exists() }
            ?: error("Could not locate $relPath from ${File(".").absolutePath}")
    }

    @Test
    fun phase1DailyDuasPassStrictAuthenticityAudioAndSchemaGuards() {
        val jsonFile = repoFile("src/main/assets/content/duas/daily_duas.json")
        val raw = jsonFile.readText(Charsets.UTF_8)
        assertFalse("daily_duas.json must never contain [PLACEHOLDER]", raw.contains("[PLACEHOLDER"))

        val treasury = DailyDuaRepository.parseJson(raw)
        assertFalse("Top-level scholar_verified must stay false until human Alim sign-off", treasury.scholarVerified)
        assertEquals("Phase 1+2+3 must have 10 life-moment categories", 10, treasury.categories.size)
        assertEquals("Phase 1+2+3 must have 64 verified Sahih/Hasan duas", 64, treasury.duas.size)

        val categoryIds = treasury.categories.map { it.id }.toSet()
        val uniqueIds = mutableSetOf<String>()

        treasury.duas.forEach { d ->
            assertTrue("Duplicate dua id ${d.id}", uniqueIds.add(d.id))
            assertTrue("Unknown category_id ${d.categoryId} on ${d.id}", d.categoryId in categoryIds)
            assertFalse("scholar_verified must remain false on ${d.id}", d.scholarVerified)
            assertTrue(
                "Only Sahih or Hasan narrations allowed (${d.id} has '${d.grading}')",
                d.grading == "sahih" || d.grading == "hasan",
            )
            assertTrue("Reference missing on ${d.id}", d.referenceBn.isNotBlank() && d.referenceEn.isNotBlank())
            assertTrue("Multi-source comparison missing on ${d.id}", d.sourcesCompared.size >= 2)
            assertTrue("Arabic text missing on ${d.id}", d.arabicIndopak.isNotBlank() && d.arabicUthmani.isNotBlank())
            assertTrue("Bangla pronunciation missing on ${d.id}", d.transliterationBn.isNotBlank())
            assertTrue("Bangla translation missing on ${d.id}", d.translationBn.isNotBlank())
            assertTrue("Memorization chunks missing on ${d.id}", d.chunks.isNotEmpty())

            val audioRel = d.audioAsset
            val remoteUrl = d.remoteAudioUrl
            assertTrue(
                "Dua ${d.id} must have either bundled audio_asset or allow-listed remote_audio_url",
                !audioRel.isNullOrBlank() || OfflineAudioStorage.isAllowedRemoteUrl(remoteUrl),
            )
            if (!audioRel.isNullOrBlank()) {
                val audioFile = repoFile("src/main/assets/audio/$audioRel")
                assertTrue("Audio file not found for ${d.id}: ${audioFile.path}", audioFile.exists() && audioFile.length() > 4000L)
            }
        }
    }

    @Test
    fun allDailyDuaArabicCodepointsExistInBothBundledFontCmaps() {
        val jsonFile = repoFile("src/main/assets/content/duas/daily_duas.json")
        val treasury = DailyDuaRepository.parseJson(jsonFile.readText(Charsets.UTF_8))

        val indoCmap = readOpenTypeCmap(repoFile("src/main/res/font/indopak_quran.otf"))
        val amiriCmap = readOpenTypeCmap(repoFile("src/main/res/font/amiri_quran.ttf"))

        val missingIndo = mutableListOf<String>()
        val missingAmiri = mutableListOf<String>()

        treasury.duas.forEach { d ->
            val texts = listOf(d.arabicIndopak, d.arabicUthmani) + d.chunks.map { it.arabic }
            texts.forEach { text ->
                text.forEach { ch ->
                    val cp = ch.code
                    if (cp <= 0x7F || ch in "،؛؟ ") return@forEach
                    if (cp !in indoCmap) missingIndo.add("${d.id}:U+%04X".format(cp))
                    if (cp !in amiriCmap) missingAmiri.add("${d.id}:U+%04X".format(cp))
                }
            }
        }

        assertTrue("Missing glyphs in indopak_quran.otf: $missingIndo", missingIndo.isEmpty())
        assertTrue("Missing glyphs in amiri_quran.ttf: $missingAmiri", missingAmiri.isEmpty())
    }

    @Test
    fun leitnerSpacedSchedulerAdvancesAndResetsAccurately() {
        val day0 = 20_800L
        val fresh = DuaReviewRecord()
        assertFalse(DuaSpacedScheduler.isDueForReview(fresh, day0))

        val practiced = DuaSpacedScheduler.onPracticeSession(fresh, repsAdded = 3, todayEpochDay = day0)
        assertEquals(DuaMasteryLevel.PRACTICING, practiced.mastery)
        assertEquals(day0 + 1L, practiced.nextReviewEpochDay)
        assertEquals(3, practiced.totalReps)
        assertFalse(DuaSpacedScheduler.isDueForReview(practiced, day0))
        assertTrue(DuaSpacedScheduler.isDueForReview(practiced, day0 + 1L))

        val mem1 = DuaSpacedScheduler.onRecallSuccess(practiced, todayEpochDay = day0 + 1L)
        assertEquals(DuaMasteryLevel.MEMORIZED, mem1.mastery)
        assertEquals(1, mem1.leitnerBox)
        assertEquals(day0 + 1L + 3L, mem1.nextReviewEpochDay)

        val mem2 = DuaSpacedScheduler.onRecallSuccess(mem1, todayEpochDay = day0 + 4L)
        assertEquals(2, mem2.leitnerBox)
        assertEquals(day0 + 4L + 7L, mem2.nextReviewEpochDay)

        val missed = DuaSpacedScheduler.onRecallNeedsWork(mem2, todayEpochDay = day0 + 11L)
        assertEquals(DuaMasteryLevel.PRACTICING, missed.mastery)
        assertEquals(0, missed.leitnerBox)
        assertEquals(day0 + 12L, missed.nextReviewEpochDay)
    }

    private fun readOpenTypeCmap(fontFile: File): Set<Int> {
        val buf = ByteBuffer.wrap(fontFile.readBytes()).order(ByteOrder.BIG_ENDIAN)
        val numTables = buf.getShort(4).toInt() and 0xFFFF
        var cmapOffset = -1
        for (i in 0 until numTables) {
            val rec = 12 + i * 16
            val tag = String(byteArrayOf(buf.get(rec), buf.get(rec + 1), buf.get(rec + 2), buf.get(rec + 3)))
            if (tag == "cmap") {
                cmapOffset = buf.getInt(rec + 8)
                break
            }
        }
        assertTrue("cmap table not found in ${fontFile.name}", cmapOffset >= 0)
        val numSubtables = buf.getShort(cmapOffset + 2).toInt() and 0xFFFF
        val cps = HashSet<Int>()
        for (i in 0 until numSubtables) {
            val subOffset = buf.getInt(cmapOffset + 4 + i * 8 + 4)
            val st = cmapOffset + subOffset
            when (buf.getShort(st).toInt() and 0xFFFF) {
                4 -> {
                    val segCount = (buf.getShort(st + 6).toInt() and 0xFFFF) / 2
                    val endOff = st + 14
                    val startOff = endOff + segCount * 2 + 2
                    for (s in 0 until segCount) {
                        val startCode = buf.getShort(startOff + s * 2).toInt() and 0xFFFF
                        val endCode = buf.getShort(endOff + s * 2).toInt() and 0xFFFF
                        if (startCode != 0xFFFF) {
                            for (c in startCode..endCode) cps.add(c)
                        }
                    }
                }
                12 -> {
                    val nGroups = buf.getInt(st + 12)
                    for (g in 0 until nGroups) {
                        val go = st + 16 + g * 12
                        val startCode = buf.getInt(go)
                        val endCode = buf.getInt(go + 4)
                        for (c in startCode..endCode) cps.add(c)
                    }
                }
            }
        }
        return cps
    }
}
