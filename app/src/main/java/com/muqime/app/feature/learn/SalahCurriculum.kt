package com.muqime.app.feature.learn

import android.content.Context
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

@Serializable
data class SalahCurriculum(
    @SerialName("schema_version") val schemaVersion: Int,
    @SerialName("content_status") val contentStatus: String,
    @SerialName("scholar_verified") val scholarVerified: Boolean,
    val units: List<SalahUnit>,
)

@Serializable
data class SalahUnit(
    val id: String,
    val number: Int,
    @SerialName("title_bn") val titleBn: String,
    @SerialName("title_en") val titleEn: String,
    @SerialName("subtitle_bn") val subtitleBn: String,
    @SerialName("subtitle_en") val subtitleEn: String,
    val lessons: List<SalahLesson>,
    val quiz: List<SalahQuizQuestion> = emptyList(),
)

@Serializable
data class SalahLesson(
    val id: String,
    @SerialName("title_bn") val titleBn: String,
    @SerialName("title_en") val titleEn: String,
    @SerialName("duration_min") val durationMin: Int,
    @SerialName("layout_mode") val layoutMode: String = "paged",
    @SerialName("summary_title_bn") val summaryTitleBn: String? = null,
    @SerialName("summary_title_en") val summaryTitleEn: String? = null,
    @SerialName("summary_highlight_bn") val summaryHighlightBn: String? = null,
    @SerialName("summary_highlight_en") val summaryHighlightEn: String? = null,
    @SerialName("summary_points_bn") val summaryPointsBn: List<String> = emptyList(),
    @SerialName("summary_points_en") val summaryPointsEn: List<String> = emptyList(),
    val steps: List<SalahStep>,
)

enum class QuranScriptStyle {
    INDOPAK,
    UTHMANI,
}

@Serializable
data class SurahAyah(
    val number: Int,
    val arabic: String,
    @SerialName("arabic_indopak") val arabicIndopak: String = "",
    @SerialName("global_number") val globalNumber: Int = 0,
    @SerialName("audio_url") val audioUrl: String? = null,
    @SerialName("transliteration_bn") val transliterationBn: String? = null,
    @SerialName("transliteration_en") val transliterationEn: String? = null,
    val bn: String,
    val en: String,
    @SerialName("word_timings") val wordTimings: List<List<Int>> = emptyList(),
)

/**
 * Pure, deterministic resolver for the 1-based spoken word index at [positionMs].
 * Uses verified Al-Husary millisecond segments `[[wordIndex1Based, startMs, endMs], ...]`.
 * Bridges brief micro-pauses (< 260ms) between adjacent words so the highlight never flickers.
 */
fun SurahAyah.activeWordIndexAt(positionMs: Int): Int? {
    if (wordTimings.isEmpty() || positionMs < 0) return null
    var lastStartedWord: Int? = null
    var lastStartedEnd = -1
    for (seg in wordTimings) {
        if (seg.size < 3) continue
        val wordIdx = seg[0]
        val startMs = seg[1]
        val endMs = seg[2]
        if (positionMs in startMs until endMs) {
            return wordIdx
        }
        if (startMs <= positionMs) {
            lastStartedWord = wordIdx
            lastStartedEnd = endMs
        }
    }
    if (lastStartedWord != null && positionMs <= lastStartedEnd + 260) {
        return lastStartedWord
    }
    return null
}

/**
 * Maps a 1-based spoken word index to its exact character `[start, endExclusive)` range
 * inside [arabicText], skipping standalone Quranic waqf/pause tokens so both Indo-Pak and
 * Uthmani strings align 1:1 with Al-Husary word timing segments without breaking cursive shaping.
 */
fun findQuranWordRange(arabicText: String, wordIndex1Based: Int): IntRange? {
    if (wordIndex1Based <= 0 || arabicText.isBlank()) return null
    val len = arabicText.length
    var i = 0
    var wordCount = 0
    while (i < len) {
        while (i < len && arabicText[i].isWhitespace()) i++
        if (i >= len) break
        val start = i
        while (i < len && !arabicText[i].isWhitespace()) i++
        val token = arabicText.substring(start, i)
        if (!isStandaloneWaqfToken(token)) {
            wordCount++
            if (wordCount == wordIndex1Based) {
                return start until i
            }
        }
    }
    return null
}

fun countSpokenQuranWords(arabicText: String): Int {
    val len = arabicText.length
    var i = 0
    var count = 0
    while (i < len) {
        while (i < len && arabicText[i].isWhitespace()) i++
        if (i >= len) break
        val start = i
        while (i < len && !arabicText[i].isWhitespace()) i++
        if (!isStandaloneWaqfToken(arabicText.substring(start, i))) {
            count++
        }
    }
    return count
}

private fun isStandaloneWaqfToken(token: String): Boolean {
    if (token.isEmpty()) return true
    return token.all { ch ->
        val c = ch.code
        c in 0x06D6..0x06ED || c in 0x0615..0x061A || c == 0x06DD || c == 0x06DE || c == 0x06E9
    }
}

@Serializable
data class DuaItem(
    val id: String,
    @SerialName("label_bn") val labelBn: String,
    @SerialName("label_en") val labelEn: String,
    val arabic: String,
    @SerialName("arabic_indopak") val arabicIndopak: String = "",
    @SerialName("transliteration_bn") val transliterationBn: String = "",
    @SerialName("transliteration_en") val transliterationEn: String = "",
    val bn: String,
    val en: String,
    @SerialName("audio_asset") val audioAsset: String? = null,
    @SerialName("repeat_hint_bn") val repeatHintBn: String? = null,
    @SerialName("repeat_hint_en") val repeatHintEn: String? = null,
    @SerialName("reference_bn") val referenceBn: String? = null,
    @SerialName("reference_en") val referenceEn: String? = null,
)

@Serializable
data class InlineArabicPhrase(
    val id: String,
    @SerialName("label_bn") val labelBn: String,
    @SerialName("label_en") val labelEn: String,
    val arabic: String,
    @SerialName("arabic_indopak") val arabicIndopak: String = "",
    @SerialName("transliteration_bn") val transliterationBn: String = "",
    @SerialName("transliteration_en") val transliterationEn: String = "",
    val bn: String,
    val en: String,
    @SerialName("audio_asset") val audioAsset: String? = null,
    @SerialName("reference_bn") val referenceBn: String? = null,
    @SerialName("reference_en") val referenceEn: String? = null,
)

@Serializable
data class SalahActionStage(
    @SerialName("title_bn") val titleBn: String,
    @SerialName("title_en") val titleEn: String,
    @SerialName("detail_bn") val detailBn: String,
    @SerialName("detail_en") val detailEn: String,
    @SerialName("cue_tag_bn") val cueTagBn: String? = null,
    @SerialName("cue_tag_en") val cueTagEn: String? = null,
)

@Serializable
data class MasbuqRakahStep(
    @SerialName("title_bn") val titleBn: String,
    @SerialName("title_en") val titleEn: String,
    @SerialName("qiraat_bn") val qiraatBn: String,
    @SerialName("qiraat_en") val qiraatEn: String,
    @SerialName("qadah_bn") val qadahBn: String,
    @SerialName("qadah_en") val qadahEn: String,
    @SerialName("primary_label_bn") val primaryLabelBn: String? = null,
    @SerialName("primary_label_en") val primaryLabelEn: String? = null,
    @SerialName("badge_label_bn") val badgeLabelBn: String? = null,
    @SerialName("badge_label_en") val badgeLabelEn: String? = null,
    @SerialName("must_sit") val mustSit: Boolean = false,
)

@Serializable
data class MasbuqScenario(
    val id: String,
    @SerialName("tab_bn") val tabBn: String,
    @SerialName("tab_en") val tabEn: String,
    @SerialName("summary_bn") val summaryBn: String,
    @SerialName("summary_en") val summaryEn: String,
    @SerialName("wait_rule_bn") val waitRuleBn: String,
    @SerialName("wait_rule_en") val waitRuleEn: String,
    val steps: List<MasbuqRakahStep> = emptyList(),
)

@Serializable
data class SurahTafsir(
    @SerialName("classification_bn") val classificationBn: String,
    @SerialName("classification_en") val classificationEn: String,
    @SerialName("intro_bn") val introBn: String,
    @SerialName("intro_en") val introEn: String,
    @SerialName("shaan_e_nuzul_bn") val shaanENuzulBn: String,
    @SerialName("shaan_e_nuzul_en") val shaanENuzulEn: String,
    @SerialName("summary_bn") val summaryBn: String,
    @SerialName("summary_en") val summaryEn: String,
    @SerialName("virtues_bn") val virtuesBn: String,
    @SerialName("virtues_en") val virtuesEn: String,
    @SerialName("sources_bn") val sourcesBn: String,
    @SerialName("sources_en") val sourcesEn: String,
)

@Serializable
data class SalahStep(
    val id: String,
    @SerialName("heading_bn") val headingBn: String,
    @SerialName("heading_en") val headingEn: String,
    @SerialName("arabic_title") val arabicTitle: String? = null,
    @SerialName("rule_badge_bn") val ruleBadgeBn: String? = null,
    @SerialName("rule_badge_en") val ruleBadgeEn: String? = null,
    @SerialName("rule_badge_tone") val ruleBadgeTone: String? = null,
    @SerialName("section_group") val sectionGroup: String? = null,
    @SerialName("illustration_asset") val illustrationAsset: String? = null,
    @SerialName("woman_illustration_asset") val womanIllustrationAsset: String? = null,
    @SerialName("body_bn") val bodyBn: String,
    @SerialName("body_en") val bodyEn: String,
    @SerialName("key_points_bn") val keyPointsBn: List<String> = emptyList(),
    @SerialName("key_points_en") val keyPointsEn: List<String> = emptyList(),
    @SerialName("woman_note_title_bn") val womanNoteTitleBn: String? = null,
    @SerialName("woman_note_title_en") val womanNoteTitleEn: String? = null,
    @SerialName("woman_note_bn") val womanNoteBn: String? = null,
    @SerialName("woman_note_en") val womanNoteEn: String? = null,
    @SerialName("woman_key_points_bn") val womanKeyPointsBn: List<String> = emptyList(),
    @SerialName("woman_key_points_en") val womanKeyPointsEn: List<String> = emptyList(),
    @SerialName("action_stages") val actionStages: List<SalahActionStage> = emptyList(),
    @SerialName("masbuq_scenarios") val masbuqScenarios: List<MasbuqScenario> = emptyList(),
    @SerialName("inline_surah_step_id") val inlineSurahStepId: String? = null,
    @SerialName("arabic_placeholder") val arabicPlaceholder: String? = null,
    @SerialName("audio_asset") val audioAsset: String? = null,
    @SerialName("inline_phrases") val inlinePhrases: List<InlineArabicPhrase> = emptyList(),
    @SerialName("bismillah_arabic") val bismillahArabic: String? = null,
    @SerialName("bismillah_indopak") val bismillahIndopak: String? = null,
    val ayahs: List<SurahAyah> = emptyList(),
    @SerialName("surah_tafsir") val surahTafsir: SurahTafsir? = null,
    val duas: List<DuaItem> = emptyList(),
    @SerialName("ikhtilaf_bn") val ikhtilafBn: String? = null,
    @SerialName("ikhtilaf_en") val ikhtilafEn: String? = null,
    @SerialName("source_edition") val sourceEdition: String? = null,
)

@Serializable
data class SalahQuizQuestion(
    val id: String,
    @SerialName("question_bn") val questionBn: String,
    @SerialName("question_en") val questionEn: String,
    @SerialName("options_bn") val optionsBn: List<String>,
    @SerialName("options_en") val optionsEn: List<String>,
    @SerialName("correct_index") val correctIndex: Int,
    @SerialName("explanation_bn") val explanationBn: String,
    @SerialName("explanation_en") val explanationEn: String,
)

object SalahContentRepository {
    private val json = Json { ignoreUnknownKeys = false }

    fun parse(rawJson: String): SalahCurriculum = json.decodeFromString(rawJson)

    fun loadFromAssets(context: Context): SalahCurriculum {
        val raw = context.assets.open("content/salah/lessons.json")
            .bufferedReader()
            .use { it.readText() }
        return parse(raw)
    }
}

class LearnProgressStore(context: Context) {
    private val prefs = context.getSharedPreferences("muqime_learn_progress", Context.MODE_PRIVATE)

    fun completedLessonIds(): Set<String> =
        prefs.getStringSet(KEY_COMPLETED, emptySet())?.toSet() ?: emptySet()

    fun markCompleted(lessonId: String): Set<String> {
        val updated = completedLessonIds() + lessonId
        prefs.edit().putStringSet(KEY_COMPLETED, updated).apply()
        return updated
    }

    fun completedQuizUnitIds(): Set<String> =
        prefs.getStringSet(KEY_QUIZ_COMPLETED, emptySet())?.toSet() ?: emptySet()

    fun markQuizCompleted(unitId: String): Set<String> {
        val updated = completedQuizUnitIds() + unitId
        prefs.edit().putStringSet(KEY_QUIZ_COMPLETED, updated).apply()
        return updated
    }

    fun memorizedAyahKeys(): Set<String> =
        prefs.getStringSet(KEY_MEMORIZED_AYAHS, emptySet())?.toSet() ?: emptySet()

    fun toggleAyahMemorized(key: String): Set<String> {
        val cur = memorizedAyahKeys()
        val updated = if (key in cur) cur - key else cur + key
        prefs.edit().putStringSet(KEY_MEMORIZED_AYAHS, updated).apply()
        return updated
    }

    fun quranScriptStyle(): QuranScriptStyle {
        val raw = prefs.getString(KEY_QURAN_SCRIPT, QuranScriptStyle.INDOPAK.name)
        return runCatching { QuranScriptStyle.valueOf(raw ?: QuranScriptStyle.INDOPAK.name) }
            .getOrDefault(QuranScriptStyle.INDOPAK)
    }

    fun setQuranScriptStyle(style: QuranScriptStyle): QuranScriptStyle {
        prefs.edit().putString(KEY_QURAN_SCRIPT, style.name).apply()
        return style
    }

    fun showPronunciation(): Boolean = prefs.getBoolean(KEY_SHOW_PRONUNCIATION, true)

    fun setShowPronunciation(show: Boolean): Boolean {
        prefs.edit().putBoolean(KEY_SHOW_PRONUNCIATION, show).apply()
        return show
    }

    fun clearAll(): Set<String> {
        prefs.edit()
            .remove(KEY_COMPLETED)
            .remove(KEY_QUIZ_COMPLETED)
            .remove(KEY_MEMORIZED_AYAHS)
            .apply()
        return emptySet()
    }

    private companion object {
        const val KEY_COMPLETED = "completed_lesson_ids"
        const val KEY_QUIZ_COMPLETED = "completed_quiz_unit_ids"
        const val KEY_MEMORIZED_AYAHS = "memorized_ayah_keys"
        const val KEY_QURAN_SCRIPT = "quran_script_style"
        const val KEY_SHOW_PRONUNCIATION = "show_pronunciation"
    }
}
