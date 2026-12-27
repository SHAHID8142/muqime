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
                        assertTrue("Ayah ${a.number} must have Bangla & English meaning", a.bn.isNotBlank() && a.en.isNotBlank())
                    }
                }
            }
        }
    }
}
