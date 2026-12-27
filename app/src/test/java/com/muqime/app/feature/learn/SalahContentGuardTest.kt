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
        assertEquals("placeholder", curriculum.contentStatus)
        assertFalse("Must remain false until human scholar signs off", curriculum.scholarVerified)
        assertEquals(3, curriculum.units.size)

        curriculum.units.forEach { unit ->
            assertTrue("Unit ${unit.number} must have quiz questions", unit.quiz.isNotEmpty())
        }

        val allLessons = curriculum.units.flatMap { it.lessons }
        assertEquals(12, allLessons.size)
        allLessons.forEach { lesson ->
            assertTrue("Lesson ${lesson.id} must have steps", lesson.steps.isNotEmpty())
            lesson.steps.forEach { step ->
                if (step.sourceEdition == null) {
                    assertTrue(
                        "Unverified non-API step ${step.id} must carry [PLACEHOLDER] prefix",
                        step.bodyBn.startsWith("[PLACEHOLDER]") && step.bodyEn.startsWith("[PLACEHOLDER]"),
                    )
                } else {
                    assertTrue(
                        "API-imported Quran step ${step.id} must include structured ayahs",
                        step.ayahs.isNotEmpty(),
                    )
                    step.ayahs.forEach { a ->
                        assertFalse("Ayah arabic must not contain BOM", a.arabic.startsWith("\ufeff"))
                        assertTrue("Ayah ${a.number} must have Indo-Pak Arabic script", a.arabicIndopak.isNotBlank())
                        assertTrue("Ayah ${a.number} must have valid globalNumber", a.globalNumber in 1..6236)
                        assertTrue("Ayah ${a.number} must have allowlisted HTTPS audioUrl", SurahAudioCache.isAllowedUrl(a.audioUrl))
                        assertTrue("Ayah ${a.number} must have verified English transliteration", !a.transliterationEn.isNullOrBlank())
                        assertTrue(
                            "Unverified Bangla pronunciation must keep [PLACEHOLDER] until scholar signs off",
                            a.transliterationBn.orEmpty().startsWith("[PLACEHOLDER]"),
                        )
                        assertTrue("Ayah ${a.number} must have Bangla & English meaning", a.bn.isNotBlank() && a.en.isNotBlank())
                    }
                }
            }
        }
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
