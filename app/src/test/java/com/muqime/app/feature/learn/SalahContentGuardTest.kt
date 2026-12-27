package com.muqime.app.feature.learn

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class SalahContentGuardTest {

    @Test
    fun lessonsJsonParsesCleanlyAndEnforcesPlaceholderSafety() {
        val candidates = listOf(
            File("src/main/assets/content/salah/lessons.json"),
            File("app/src/main/assets/content/salah/lessons.json"),
        )
        val file = candidates.firstOrNull { it.exists() }
            ?: error("Could not locate lessons.json in ${candidates.map { it.absolutePath }}")

        val curriculum = SalahContentRepository.parse(file.readText())
        assertEquals("placeholder", curriculum.contentStatus)
        assertFalse(curriculum.scholarVerified)
        assertEquals(3, curriculum.units.size)

        val allLessons = curriculum.units.flatMap { it.lessons }
        assertEquals(12, allLessons.size)
        allLessons.forEach { lesson ->
            assertTrue("Lesson ${lesson.id} must have steps", lesson.steps.isNotEmpty())
            lesson.steps.forEach { step ->
                assertTrue(
                    "Unverified step ${step.id} must carry [PLACEHOLDER] prefix",
                    step.bodyBn.startsWith("[PLACEHOLDER]") && step.bodyEn.startsWith("[PLACEHOLDER]"),
                )
            }
        }
    }
}
