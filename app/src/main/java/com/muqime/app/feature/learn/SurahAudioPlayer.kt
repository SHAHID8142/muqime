package com.muqime.app.feature.learn

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.media.MediaPlayer
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.muqime.app.core.audio.OfflineAudioManager
import com.muqime.app.core.audio.OfflineAudioStorage
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL

enum class AudioRepeatMode {
    ONCE,
    THREE_TIMES,
    LOOP_AYAH,
}

data class SurahAudioState(
    val activeAyahNumber: Int? = null,
    val activeWordIndex: Int? = null,
    val isPlaying: Boolean = false,
    val isLoading: Boolean = false,
    val isFullSurahMode: Boolean = false,
    val repeatMode: AudioRepeatMode = AudioRepeatMode.ONCE,
    val currentRepeatIteration: Int = 1,
    val speed: Float = 1.0f,
    val cachedGlobalNumbers: Set<Int> = emptySet(),
    val downloadingProgress: Pair<Int, Int>? = null,
    val errorBn: String? = null,
    val errorEn: String? = null,
    val isOfflineMissingError: Boolean = false,
)

object SurahAudioCache {
    fun cacheDir(baseFilesDir: File): File = OfflineAudioStorage.offlineSurahDir(baseFilesDir)

    fun fileFor(baseFilesDir: File, globalNumber: Int): File =
        File(cacheDir(baseFilesDir), OfflineAudioStorage.surahFileName(globalNumber))

    fun isCached(baseFilesDir: File, globalNumber: Int): Boolean =
        OfflineAudioStorage.resolveLocalSurahFile(baseFilesDir, globalNumber) != null

    fun cachedGlobalsIn(baseFilesDir: File, ayahs: List<SurahAyah>): Set<Int> =
        ayahs.map { it.globalNumber }.filter { isCached(baseFilesDir, it) }.toSet()

    fun isAllowedUrl(url: String?): Boolean =
        OfflineAudioStorage.isAllowedRemoteUrl(url)

    @Throws(Exception::class)
    fun ensureCachedBlocking(baseFilesDir: File, globalNumber: Int, audioUrl: String): File {
        require(globalNumber in 1..6236) { "Invalid global ayah number: $globalNumber" }
        return OfflineAudioStorage.downloadResumableBlocking(
            baseFilesDir = baseFilesDir,
            remoteUrl = audioUrl,
            relativePath = OfflineAudioStorage.surahRelativePath(globalNumber),
        )
    }
}

class SurahAudioController(
    context: Context,
    private val ayahs: List<SurahAyah>,
    private val scope: CoroutineScope,
) {
    private val appContext = context.applicationContext
    private val filesDir = appContext.filesDir
    private val audioManager = appContext.getSystemService(Context.AUDIO_SERVICE) as AudioManager

    var state by mutableStateOf(
        SurahAudioState(
            cachedGlobalNumbers = SurahAudioCache.cachedGlobalsIn(filesDir, ayahs),
        ),
    )
        private set

    fun refreshCachedState() {
        state = state.copy(
            cachedGlobalNumbers = SurahAudioCache.cachedGlobalsIn(filesDir, ayahs),
        )
    }

    private var player: MediaPlayer? = null
    private var playJob: Job? = null
    private var positionJob: Job? = null
    private var downloadJob: Job? = null
    private var focusRequest: AudioFocusRequest? = null

    private val audioAttributes = AudioAttributes.Builder()
        .setUsage(AudioAttributes.USAGE_MEDIA)
        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
        .build()

    private val focusListener = AudioManager.OnAudioFocusChangeListener { change ->
        when (change) {
            AudioManager.AUDIOFOCUS_LOSS,
            AudioManager.AUDIOFOCUS_LOSS_TRANSIENT,
            -> pauseInternal()
        }
    }

    fun toggleAyah(ayah: SurahAyah) {
        if (state.activeAyahNumber == ayah.number && !state.isLoading) {
            if (state.isPlaying) {
                pauseInternal()
            } else {
                resumeInternal()
            }
            return
        }
        startAyah(ayah, fullSurah = false, iteration = 1)
    }

    fun toggleFullSurah() {
        if (ayahs.isEmpty()) return
        if (state.isPlaying) {
            pauseInternal()
            return
        }
        if (state.activeAyahNumber != null && !state.isLoading) {
            state = state.copy(isFullSurahMode = true)
            resumeInternal()
            return
        }
        startAyah(ayahs.first(), fullSurah = true, iteration = 1)
    }

    fun cycleRepeatMode() {
        val next = when (state.repeatMode) {
            AudioRepeatMode.ONCE -> AudioRepeatMode.THREE_TIMES
            AudioRepeatMode.THREE_TIMES -> AudioRepeatMode.LOOP_AYAH
            AudioRepeatMode.LOOP_AYAH -> AudioRepeatMode.ONCE
        }
        state = state.copy(repeatMode = next, currentRepeatIteration = 1)
    }

    fun toggleSpeed() {
        val nextSpeed = if (state.speed >= 0.95f) 0.75f else 1.0f
        state = state.copy(speed = nextSpeed)
        val mp = player ?: return
        try {
            val wasPlaying = mp.isPlaying
            mp.playbackParams = mp.playbackParams.setSpeed(nextSpeed)
            if (!wasPlaying && mp.isPlaying) mp.pause()
        } catch (_: Throwable) {
            // Some codecs do not support live speed change; applied on next prepare.
        }
    }

    fun downloadAllOffline() {
        if (state.downloadingProgress != null || ayahs.isEmpty()) return
        downloadJob?.cancel()
        downloadJob = scope.launch {
            state = state.copy(
                downloadingProgress = 0 to ayahs.size,
                errorBn = null,
                errorEn = null,
            )
            var failed = false
            ayahs.forEachIndexed { idx, ayah ->
                val url = ayah.audioUrl
                if (SurahAudioCache.isAllowedUrl(url)) {
                    val result = withContext(Dispatchers.IO) {
                        runCatching {
                            SurahAudioCache.ensureCachedBlocking(filesDir, ayah.globalNumber, url!!)
                        }
                    }
                    if (result.isFailure) {
                        failed = true
                    } else {
                        state = state.copy(
                            cachedGlobalNumbers = state.cachedGlobalNumbers + ayah.globalNumber,
                        )
                    }
                }
                state = state.copy(downloadingProgress = (idx + 1) to ayahs.size)
            }
            OfflineAudioManager.notifyCacheUpdated(appContext)
            val offlineNow = failed && !OfflineAudioManager.isNetworkAvailable(appContext)
            state = state.copy(
                downloadingProgress = null,
                cachedGlobalNumbers = SurahAudioCache.cachedGlobalsIn(filesDir, ayahs),
                isOfflineMissingError = offlineNow,
                errorBn = if (failed) {
                    if (offlineNow) {
                        "এই অডিওটি অফলাইনে নেই। ইন্টারনেট চালু করুন অথবা সেটিংস থেকে সব অডিও ডাউনলোড করুন।"
                    } else {
                        "অডিও সেভ করতে ইন্টারনেট সংযোগ প্রয়োজন।"
                    }
                } else {
                    null
                },
                errorEn = if (failed) {
                    if (offlineNow) {
                        "Audio unavailable offline. Turn on internet or download all audio in Settings."
                    } else {
                        "Internet is needed once to save audio offline."
                    }
                } else {
                    null
                },
            )
        }
    }

    fun stop() {
        playJob?.cancel()
        playJob = null
        stopPositionTracking()
        releaseMediaPlayerOnly()
        abandonFocus()
        state = state.copy(
            activeAyahNumber = null,
            activeWordIndex = null,
            isPlaying = false,
            isLoading = false,
            isFullSurahMode = false,
            currentRepeatIteration = 1,
            errorBn = null,
            errorEn = null,
            isOfflineMissingError = false,
        )
    }

    fun release() {
        downloadJob?.cancel()
        downloadJob = null
        stop()
    }

    private fun startAyah(ayah: SurahAyah, fullSurah: Boolean, iteration: Int) {
        val url = ayah.audioUrl
        if (!SurahAudioCache.isAllowedUrl(url)) {
            state = state.copy(
                errorBn = "এই আয়াতের অডিও লিংক পাওয়া যায়নি।",
                errorEn = "Audio link unavailable for this ayah.",
                isOfflineMissingError = false,
            )
            return
        }

        playJob?.cancel()
        releaseMediaPlayerOnly()

        val localCached = OfflineAudioStorage.resolveLocalSurahFile(filesDir, ayah.globalNumber)
        if (localCached == null && !OfflineAudioManager.isNetworkAvailable(appContext)) {
            state = state.copy(
                activeAyahNumber = null,
                isLoading = false,
                isPlaying = false,
                isFullSurahMode = false,
                isOfflineMissingError = true,
                errorBn = "এই অডিওটি অফলাইনে নেই। ইন্টারনেট চালু করুন অথবা সেটিংস থেকে সব অডিও ডাউনলোড করুন।",
                errorEn = "This audio isn't saved offline yet. Connect to internet or download all audio in Settings.",
            )
            return
        }

        state = state.copy(
            activeAyahNumber = ayah.number,
            activeWordIndex = null,
            isPlaying = false,
            isLoading = localCached == null,
            isFullSurahMode = fullSurah,
            currentRepeatIteration = iteration,
            errorBn = null,
            errorEn = null,
            isOfflineMissingError = false,
        )

        playJob = scope.launch {
            val wasUncached = localCached == null
            val audioFile = localCached ?: withContext(Dispatchers.IO) {
                runCatching {
                    SurahAudioCache.ensureCachedBlocking(filesDir, ayah.globalNumber, url!!)
                }.getOrNull()
            }
            if (audioFile == null) {
                val offline = !OfflineAudioManager.isNetworkAvailable(appContext)
                state = state.copy(
                    activeAyahNumber = null,
                    isLoading = false,
                    isPlaying = false,
                    isFullSurahMode = false,
                    isOfflineMissingError = true,
                    errorBn = if (offline) {
                        "এই অডিওটি অফলাইনে নেই। ইন্টারনেট চালু করুন অথবা সেটিংস থেকে সব অডিও ডাউনলোড করুন।"
                    } else {
                        "অডিও চালু করতে পারেনি। ইন্টারনেট সংযোগ পরীক্ষা করুন অথবা সেটিংস থেকে ডাউনলোড করুন।"
                    },
                    errorEn = "Audio unavailable offline. Connect to internet or download all audio in Settings.",
                )
                return@launch
            }

            if (wasUncached) {
                OfflineAudioManager.notifyCacheUpdated(appContext)
            }
            state = state.copy(
                cachedGlobalNumbers = state.cachedGlobalNumbers + ayah.globalNumber,
            )

            requestFocus()
            val mp = MediaPlayer()
            try {
                mp.setAudioAttributes(audioAttributes)
                mp.setDataSource(audioFile.absolutePath)
                mp.prepare()
                if (state.speed != 1.0f) {
                    try {
                        mp.playbackParams = mp.playbackParams.setSpeed(state.speed)
                    } catch (_: Throwable) {
                        // Fall back to 1.0x if device codec rejects custom speed.
                    }
                }
                mp.setOnCompletionListener {
                    handleAyahCompleted(ayah)
                }
                mp.setOnErrorListener { _, _, _ ->
                    stop()
                    state = state.copy(
                        errorBn = "অডিও চালু করা যায়নি, আবার চেষ্টা করুন।",
                        errorEn = "Could not play audio; please try again.",
                    )
                    true
                }
                player = mp
                mp.start()
                state = state.copy(
                    isLoading = false,
                    isPlaying = true,
                    activeWordIndex = ayah.activeWordIndexAt(0),
                )
                startPositionTracking(ayah)
            } catch (_: Throwable) {
                try {
                    mp.release()
                } catch (_: Throwable) {
                    // Ignore release cleanup error.
                }
                player = null
                abandonFocus()
                state = state.copy(
                    isLoading = false,
                    isPlaying = false,
                    errorBn = "অডিও ফাইল প্লে করতে সমস্যা হয়েছে।",
                    errorEn = "Unable to play this audio file.",
                )
            }
        }
    }

    private fun handleAyahCompleted(ayah: SurahAyah) {
        val cur = state
        when (cur.repeatMode) {
            AudioRepeatMode.LOOP_AYAH -> {
                replayCurrentPlayer()
                return
            }
            AudioRepeatMode.THREE_TIMES -> {
                if (cur.currentRepeatIteration < 3) {
                    state = cur.copy(currentRepeatIteration = cur.currentRepeatIteration + 1)
                    replayCurrentPlayer()
                    return
                }
            }
            AudioRepeatMode.ONCE -> Unit
        }

        if (cur.isFullSurahMode) {
            val idx = ayahs.indexOfFirst { it.number == ayah.number }
            val nextAyah = if (idx >= 0 && idx + 1 < ayahs.size) ayahs[idx + 1] else null
            if (nextAyah != null) {
                startAyah(nextAyah, fullSurah = true, iteration = 1)
                return
            }
        }

        stop()
    }

    private fun replayCurrentPlayer() {
        val mp = player ?: return
        val ayah = ayahs.firstOrNull { it.number == state.activeAyahNumber }
        runCatching {
            mp.seekTo(0)
            mp.start()
            state = state.copy(
                isPlaying = true,
                activeWordIndex = ayah?.activeWordIndexAt(0),
            )
            if (ayah != null) startPositionTracking(ayah)
        }.onFailure {
            stop()
        }
    }

    private fun pauseInternal() {
        stopPositionTracking()
        val mp = player
        if (mp != null) {
            try {
                if (mp.isPlaying) mp.pause()
            } catch (_: Throwable) {
                // Ignore invalid state during pause.
            }
        }
        state = state.copy(isPlaying = false)
    }

    private fun resumeInternal() {
        val mp = player
        if (mp != null) {
            requestFocus()
            val ayah = ayahs.firstOrNull { it.number == state.activeAyahNumber }
            runCatching {
                mp.start()
                val pos = runCatching { mp.currentPosition }.getOrDefault(0)
                state = state.copy(
                    isPlaying = true,
                    activeWordIndex = ayah?.activeWordIndexAt(pos) ?: state.activeWordIndex,
                )
                if (ayah != null) startPositionTracking(ayah)
            }.onFailure {
                if (ayah != null) startAyah(ayah, state.isFullSurahMode, state.currentRepeatIteration)
            }
        }
    }

    private fun startPositionTracking(ayah: SurahAyah) {
        positionJob?.cancel()
        if (ayah.wordTimings.isEmpty()) return
        positionJob = scope.launch {
            while (isActive) {
                val mp = player
                if (mp == null || !state.isPlaying || state.activeAyahNumber != ayah.number) {
                    break
                }
                val posMs = runCatching {
                    if (mp.isPlaying) mp.currentPosition else -1
                }.getOrDefault(-1)
                if (posMs >= 0) {
                    val wordIdx = ayah.activeWordIndexAt(posMs)
                    if (wordIdx != state.activeWordIndex) {
                        state = state.copy(activeWordIndex = wordIdx)
                    }
                }
                delay(40L)
            }
        }
    }

    private fun stopPositionTracking() {
        positionJob?.cancel()
        positionJob = null
    }

    private fun requestFocus() {
        val req = focusRequest ?: AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN)
            .setAudioAttributes(audioAttributes)
            .setOnAudioFocusChangeListener(focusListener)
            .build()
            .also { focusRequest = it }
        audioManager.requestAudioFocus(req)
    }

    private fun abandonFocus() {
        focusRequest?.let { audioManager.abandonAudioFocusRequest(it) }
    }

    private fun releaseMediaPlayerOnly() {
        val mp = player ?: return
        player = null
        try {
            if (mp.isPlaying) mp.stop()
        } catch (_: Throwable) {
            // Ignore stop errors during teardown.
        }
        try {
            mp.release()
        } catch (_: Throwable) {
            // Ignore release errors during teardown.
        }
    }
}
