package com.muqime.app.core.designsystem

import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * Automated compact-device regression guard (AGENTS.md Do-Not-Repeat #4):
 * Ensures no feature screen places 2+ Material Button/OutlinedButton siblings directly inside
 * a plain horizontal Row(...) where narrow 360dp viewports or OS font scaling crush text vertically.
 * Dual-button groups MUST use MuqimeActionButtonRow (or FlowRow).
 */
class CompactLayoutGuardTest {

    @Test
    fun noPlainHorizontalRowContainsMultipleButtons() {
        val featureRoot = resolveFeatureDir()
        assertTrue("Feature directory should exist at ${featureRoot.absolutePath}", featureRoot.isDirectory)

        val violations = mutableListOf<String>()
        val rowStartRegex = Regex("""\bRow\s*\(""")
        val buttonCallRegex = Regex("""\b(OutlinedButton|FilledTonalButton|ElevatedButton|Button)\s*\(""")

        featureRoot.walkTopDown()
            .filter { it.isFile && it.extension == "kt" }
            .forEach { file ->
                val text = file.readText()
                rowStartRegex.findAll(text).forEach { match ->
                    val blockBody = extractBalancedBlockAfterCall(text, match.range.first)
                    if (blockBody != null) {
                        val buttonCount = buttonCallRegex.findAll(blockBody).count()
                        if (buttonCount >= 2) {
                            val lineNum = text.substring(0, match.range.first).count { it == '\n' } + 1
                            violations += "${file.name}:$lineNum contains $buttonCount buttons inside a plain Row() — use MuqimeActionButtonRow instead"
                        }
                    }
                }
            }

        assertTrue(
            "Found plain Row() blocks with 2+ Buttons that crush on 360dp screens:\n${violations.joinToString("\n")}",
            violations.isEmpty(),
        )
    }

    private fun resolveFeatureDir(): File {
        val candidates = listOf(
            File("src/main/java/com/muqime/app/feature"),
            File("app/src/main/java/com/muqime/app/feature"),
        )
        return candidates.firstOrNull { it.isDirectory } ?: candidates.first()
    }

    private fun extractBalancedBlockAfterCall(source: String, callStart: Int): String? {
        // Walk past balanced (...) of Row(...) then find its trailing { ... } lambda block
        var i = source.indexOf('(', callStart)
        if (i < 0) return null
        var parenDepth = 0
        while (i < source.length) {
            when (source[i]) {
                '(' -> parenDepth++
                ')' -> {
                    parenDepth--
                    if (parenDepth == 0) {
                        i++
                        break
                    }
                }
            }
            i++
        }
        while (i < source.length && source[i].isWhitespace()) i++
        if (i >= source.length || source[i] != '{') return null
        val braceStart = i
        var braceDepth = 0
        while (i < source.length) {
            when (source[i]) {
                '{' -> braceDepth++
                '}' -> {
                    braceDepth--
                    if (braceDepth == 0) {
                        return source.substring(braceStart + 1, i)
                    }
                }
            }
            i++
        }
        return null
    }
}
