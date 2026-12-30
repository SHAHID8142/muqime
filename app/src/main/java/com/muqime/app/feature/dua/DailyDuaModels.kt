package com.muqime.app.feature.dua

import android.content.Context
import android.media.MediaPlayer
import android.media.PlaybackParams
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.muqime.app.core.audio.OfflineAudioManager
import com.muqime.app.core.audio.OfflineAudioStorage
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.io.File
import java.time.LocalDate

@Serializable
data class DailyDuaTreasury(
    @SerialName("schema_version") val schemaVersion: String = "1.0.0",
    val phase: String = "",
    @SerialName("content_status") val contentStatus: String = "draft_curated",
    @SerialName("scholar_verified") val scholarVerified: Boolean = false,
    val categories: List<DailyDuaCategory> = emptyList(),
    val duas: List<DailyDuaItem> = emptyList(),
)

@Serializable
data class DailyDuaCategory(
    val id: String,
    @SerialName("title_bn") val titleBn: String,
    @SerialName("title_en") val titleEn: String,
    @SerialName("subtitle_bn") val subtitleBn: String,
    @SerialName("subtitle_en") val subtitleEn: String,
    @SerialName("icon_key") val iconKey: String = "book",
    @SerialName("accent_tone") val accentTone: String = "pine",
)

@Serializable
data class DailyDuaChunk(
    val arabic: String,
    @SerialName("pron_bn") val pronBn: String = "",
    val bn: String = "",
)

@Serializable
data class DailyDuaItem(
    val id: String,
    @SerialName("category_id") val categoryId: String,
    @SerialName("hisn_number") val hisnNumber: Int = 0,
    @SerialName("title_bn") val titleBn: String,
    @SerialName("title_en") val titleEn: String,
    @SerialName("occasion_bn") val occasionBn: String,
    @SerialName("occasion_en") val occasionEn: String,
    @SerialName("arabic_indopak") val arabicIndopak: String,
    @SerialName("arabic_uthmani") val arabicUthmani: String,
    @SerialName("transliteration_bn") val transliterationBn: String,
    @SerialName("transliteration_en") val transliterationEn: String,
    @SerialName("translation_bn") val translationBn: String,
    @SerialName("translation_en") val translationEn: String,
    @SerialName("virtue_bn") val virtueBn: String = "",
    @SerialName("virtue_en") val virtueEn: String = "",
    @SerialName("reference_bn") val referenceBn: String,
    @SerialName("reference_en") val referenceEn: String,
    val grading: String = "sahih",
    @SerialName("sources_compared") val sourcesCompared: List<String> = emptyList(),
    @SerialName("repeat_count") val repeatCount: Int = 1,
    @SerialName("audio_asset") val audioAsset: String? = null,
    @SerialName("remote_audio_url") val remoteAudioUrl: String? = null,
    val chunks: List<DailyDuaChunk> = emptyList(),
    @SerialName("fiqh_note_bn") val fiqhNoteBn: String? = null,
    @SerialName("fiqh_note_en") val fiqhNoteEn: String? = null,
    @SerialName("content_status") val contentStatus: String = "draft_curated",
    @SerialName("scholar_verified") val scholarVerified: Boolean = false,
)

enum class DuaMasteryLevel {
    NEW,
    PRACTICING,
    MEMORIZED,
}

data class DuaReviewRecord(
    val mastery: DuaMasteryLevel = DuaMasteryLevel.NEW,
    val leitnerBox: Int = 0,
    val nextReviewEpochDay: Long = 0L,
    val totalReps: Int = 0,
)

/**
 * Pure Leitner spaced-repetition scheduler (unit-tested independently of Android Context).
 * Intervals in days: Box 0 -> 1d, Box 1 -> 3d, Box 2 -> 7d, Box 3 -> 14d, Box 4+ -> 30d.
 */
object DuaSpacedScheduler {
    private val INTERVALS_DAYS = intArrayOf(1, 3, 7, 14, 30)

    fun intervalForBox(box: Int): Long = INTERVALS_DAYS[box.coerceIn(0, INTERVALS_DAYS.lastIndex)].toLong()

    fun onPracticeSession(current: DuaReviewRecord, repsAdded: Int, todayEpochDay: Long): DuaReviewRecord {
        val nextMastery = if (current.mastery == DuaMasteryLevel.MEMORIZED) {
            DuaMasteryLevel.MEMORIZED
        } else {
            DuaMasteryLevel.PRACTICING
        }
        val nextReview = if (current.nextReviewEpochDay <= todayEpochDay) {
            todayEpochDay + 1L
        } else {
            current.nextReviewEpochDay
        }
        return current.copy(
            mastery = nextMastery,
            nextReviewEpochDay = nextReview,
            totalReps = current.totalReps + repsAdded.coerceAtLeast(1),
        )
    }

    fun onRecallSuccess(current: DuaReviewRecord, todayEpochDay: Long): DuaReviewRecord {
        val nextBox = (current.leitnerBox + 1).coerceAtMost(INTERVALS_DAYS.lastIndex)
        val interval = intervalForBox(nextBox)
        return current.copy(
            mastery = DuaMasteryLevel.MEMORIZED,
            leitnerBox = nextBox,
            nextReviewEpochDay = todayEpochDay + interval,
            totalReps = current.totalReps + 1,
        )
    }

    fun onRecallNeedsWork(current: DuaReviewRecord, todayEpochDay: Long): DuaReviewRecord {
        return current.copy(
            mastery = DuaMasteryLevel.PRACTICING,
            leitnerBox = 0,
            nextReviewEpochDay = todayEpochDay + 1L,
        )
    }

    fun isDueForReview(record: DuaReviewRecord, todayEpochDay: Long): Boolean {
        return record.mastery != DuaMasteryLevel.NEW &&
            record.nextReviewEpochDay > 0L &&
            record.nextReviewEpochDay <= todayEpochDay
    }
}

object DailyDuaRepository {
    private val json = Json { ignoreUnknownKeys = true }

    @Volatile
    private var cached: DailyDuaTreasury? = null

    fun loadFromAssets(context: Context): DailyDuaTreasury {
        cached?.let { return it }
        val raw = context.assets.open("content/duas/daily_duas.json").bufferedReader().use { it.readText() }
        return parseJson(raw).also { cached = it }
    }

    fun parseJson(raw: String): DailyDuaTreasury = json.decodeFromString(DailyDuaTreasury.serializer(), raw)
}

class DuaTrainerStore(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences("muqime_dua_trainer", Context.MODE_PRIVATE)

    fun todayEpochDay(): Long = LocalDate.now().toEpochDay()

    fun getRecord(duaId: String): DuaReviewRecord {
        val masteryName = prefs.getString("${duaId}_mastery", null) ?: return DuaReviewRecord()
        val mastery = runCatching { DuaMasteryLevel.valueOf(masteryName) }.getOrDefault(DuaMasteryLevel.NEW)
        return DuaReviewRecord(
            mastery = mastery,
            leitnerBox = prefs.getInt("${duaId}_box", 0),
            nextReviewEpochDay = prefs.getLong("${duaId}_next_day", 0L),
            totalReps = prefs.getInt("${duaId}_reps", 0),
        )
    }

    private fun saveRecord(duaId: String, record: DuaReviewRecord) {
        prefs.edit()
            .putString("${duaId}_mastery", record.mastery.name)
            .putInt("${duaId}_box", record.leitnerBox)
            .putLong("${duaId}_next_day", record.nextReviewEpochDay)
            .putInt("${duaId}_reps", record.totalReps)
            .apply()
    }

    fun recordPractice(duaId: String, repsAdded: Int = 1): DuaReviewRecord {
        val updated = DuaSpacedScheduler.onPracticeSession(getRecord(duaId), repsAdded, todayEpochDay())
        saveRecord(duaId, updated)
        return updated
    }

    fun markMemorized(duaId: String): DuaReviewRecord {
        val updated = DuaSpacedScheduler.onRecallSuccess(getRecord(duaId), todayEpochDay())
        saveRecord(duaId, updated)
        return updated
    }

    fun markNeedsReview(duaId: String): DuaReviewRecord {
        val updated = DuaSpacedScheduler.onRecallNeedsWork(getRecord(duaId), todayEpochDay())
        saveRecord(duaId, updated)
        return updated
    }

    fun allRecords(duaIds: List<String>): Map<String, DuaReviewRecord> {
        return duaIds.associateWith { getRecord(it) }
    }

    fun dueForReviewIds(duaIds: List<String>): List<String> {
        val today = todayEpochDay()
        return duaIds.filter { DuaSpacedScheduler.isDueForReview(getRecord(it), today) }
    }
}

/**
 * Local-first MediaPlayer controller for Daily Dua Treasury audio clips.
 * - Bundled Phase 1 clips play directly from `assets/audio/`.
 * - Phase 2/3 remote clips check `filesDir/offline_audio/daily_duas/<id>.mp3` first (100% offline),
 *   and auto-cache cleanly when streamed online, with calm offline fallback if uncached.
 * Supports 0.75x / 1.0x speed and 1x / 3x / infinite loop modes.
 */
class DailyDuaAudioController(
    private val context: Context,
    private val scope: CoroutineScope,
) {
    private var player: MediaPlayer? = null
    private var fetchJob: Job? = null

    var isPlaying by mutableStateOf(false)
        private set
    var isLoading by mutableStateOf(false)
        private set
    var activeDuaId by mutableStateOf<String?>(null)
        private set
    var errorBn by mutableStateOf<String?>(null)
        private set
    var errorEn by mutableStateOf<String?>(null)
        private set
    var playbackSpeed by mutableFloatStateOf(1.0f)
        private set
    var repeatTarget by mutableIntStateOf(1) // 1 = once, 3 = 3x drill, 0 = infinite loop
        private set
    var currentLoop by mutableIntStateOf(1)
        private set

    fun toggleSpeed() {
        playbackSpeed = if (playbackSpeed > 0.9f) 0.75f else 1.0f
        player?.let { mp ->
            try {
                mp.playbackParams = PlaybackParams().setSpeed(playbackSpeed)
            } catch (_: Throwable) {
                // Ignore unsupported speed changes on legacy OEM codecs.
            }
        }
    }

    fun cycleRepeatMode() {
        repeatTarget = when (repeatTarget) {
            1 -> 3
            3 -> 0
            else -> 1
        }
    }

    fun togglePlay(dua: DailyDuaItem) {
        if (activeDuaId == dua.id && (isPlaying || isLoading)) {
            stop()
            return
        }
        errorBn = null
        errorEn = null
        startForDua(dua, loopIndex = 1)
    }

    private fun startForDua(dua: DailyDuaItem, loopIndex: Int) {
        stopInternal()
        val bundled = dua.audioAsset?.takeIf { it.isNotBlank() }
        if (bundled != null) {
            playAsset(dua, bundled, loopIndex)
            return
        }
        val remote = dua.remoteAudioUrl?.takeIf { OfflineAudioStorage.isAllowedRemoteUrl(it) } ?: return
        val relPath = OfflineAudioStorage.dailyDuaRelativePath(dua.id)
        val localFile = OfflineAudioStorage.resolveTargetFile(context.filesDir, relPath)
        if (OfflineAudioStorage.isValidAudioFile(localFile)) {
            playLocalFile(dua, localFile, loopIndex)
            return
        }

        // Download & auto-cache resumably on IO dispatcher, then play locally!
        activeDuaId = dua.id
        isLoading = true
        fetchJob = scope.launch {
            val cached = withContext(Dispatchers.IO) {
                runCatching {
                    OfflineAudioStorage.downloadResumableBlocking(
                        baseFilesDir = context.filesDir,
                        remoteUrl = remote,
                        relativePath = relPath,
                    )
                }.getOrNull()
            }
            if (cached != null && OfflineAudioStorage.isValidAudioFile(cached)) {
                OfflineAudioManager.notifyCacheUpdated(context)
                isLoading = false
                playLocalFile(dua, cached, loopIndex)
            } else {
                isLoading = false
                activeDuaId = null
                errorBn = "এই অডিওটি অফলাইনে নেই। ইন্টারনেট চালু করুন অথবা সেটিংস থেকে সব অডিও ডাউনলোড করুন।"
                errorEn = "Audio not cached offline. Connect to the internet or download all audio in Settings."
            }
        }
    }

    private fun playAsset(dua: DailyDuaItem, assetRelativePath: String, loopIndex: Int) {
        try {
            val afd = context.assets.openFd("audio/$assetRelativePath")
            val mp = MediaPlayer()
            mp.setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
            afd.close()
            configureAndStart(mp, dua, loopIndex)
        } catch (_: Throwable) {
            stop()
        }
    }

    private fun playLocalFile(dua: DailyDuaItem, file: File, loopIndex: Int) {
        try {
            val mp = MediaPlayer()
            mp.setDataSource(file.absolutePath)
            configureAndStart(mp, dua, loopIndex)
        } catch (_: Throwable) {
            stop()
        }
    }

    private fun configureAndStart(mp: MediaPlayer, dua: DailyDuaItem, loopIndex: Int) {
        mp.prepare()
        if (playbackSpeed != 1.0f) {
            try {
                mp.playbackParams = PlaybackParams().setSpeed(playbackSpeed)
            } catch (_: Throwable) {
                // Ignore unsupported speed params.
            }
        }
        mp.setOnCompletionListener {
            val shouldRepeat = repeatTarget == 0 || loopIndex < repeatTarget
            if (shouldRepeat) {
                startForDua(dua, loopIndex + 1)
            } else {
                stop()
            }
        }
        mp.setOnErrorListener { _, _, _ ->
            stop()
            true
        }
        player = mp
        activeDuaId = dua.id
        currentLoop = loopIndex
        isLoading = false
        isPlaying = true
        mp.start()
    }

    private fun stopInternal() {
        fetchJob?.cancel()
        fetchJob = null
        try {
            player?.setOnCompletionListener(null)
            player?.stop()
        } catch (_: Throwable) {
        }
        try {
            player?.release()
        } catch (_: Throwable) {
        }
        player = null
    }

    fun stop() {
        stopInternal()
        isPlaying = false
        isLoading = false
        activeDuaId = null
        currentLoop = 1
    }

    fun release() {
        stop()
    }
}

internal fun toBnDigitsDua(n: Int): String = n.toString().map { ch ->
    when (ch) {
        '0' -> '০'
        '1' -> '১'
        '2' -> '২'
        '3' -> '৩'
        '4' -> '৪'
        '5' -> '৫'
        '6' -> '৬'
        '7' -> '৭'
        '8' -> '৮'
        '9' -> '৯'
        else -> ch
    }
}.joinToString("")
