package com.muqime.app.feature.learn

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.media.MediaPlayer
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

data class AssetAudioTrack(
    val id: String,
    val assetKey: String,
    val labelBn: String,
    val labelEn: String,
)

data class DuaAudioState(
    val activeTrackId: String? = null,
    val isPlaying: Boolean = false,
    val isSequenceMode: Boolean = false,
    val repeatMode: AudioRepeatMode = AudioRepeatMode.ONCE,
    val currentRepeatIteration: Int = 1,
    val speed: Float = 1.0f,
    val errorBn: String? = null,
    val errorEn: String? = null,
)

/**
 * Offline-first bundled M4A audio controller for Duas and inline Arabic lesson phrases.
 */
class DuaAudioController(
    context: Context,
    private val tracks: List<AssetAudioTrack>,
) {
    private val appContext = context.applicationContext
    private val audioManager = appContext.getSystemService(Context.AUDIO_SERVICE) as AudioManager

    var state by mutableStateOf(DuaAudioState())
        private set

    private var player: MediaPlayer? = null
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

    fun toggleTrack(track: AssetAudioTrack) {
        if (state.activeTrackId == track.id) {
            if (state.isPlaying) {
                pauseInternal()
            } else {
                resumeInternal()
            }
            return
        }
        startTrack(track, sequenceMode = false, iteration = 1)
    }

    fun togglePlayAll() {
        val playable = tracks.filter { it.assetKey.isNotBlank() }
        if (playable.isEmpty()) return
        if (state.isPlaying) {
            pauseInternal()
            return
        }
        if (state.activeTrackId != null) {
            state = state.copy(isSequenceMode = true)
            resumeInternal()
            return
        }
        startTrack(playable.first(), sequenceMode = true, iteration = 1)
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
            // Codec fallback applies on next prepare.
        }
    }

    fun cycleRepeatMode() {
        val next = when (state.repeatMode) {
            AudioRepeatMode.ONCE -> AudioRepeatMode.THREE_TIMES
            AudioRepeatMode.THREE_TIMES -> AudioRepeatMode.LOOP_AYAH
            AudioRepeatMode.LOOP_AYAH -> AudioRepeatMode.ONCE
        }
        state = state.copy(repeatMode = next, currentRepeatIteration = 1)
    }

    fun stop() {
        releasePlayerOnly()
        abandonFocus()
        state = state.copy(
            activeTrackId = null,
            isPlaying = false,
            isSequenceMode = false,
            currentRepeatIteration = 1,
            errorBn = null,
            errorEn = null,
        )
    }

    fun release() {
        stop()
    }

    private fun startTrack(track: AssetAudioTrack, sequenceMode: Boolean, iteration: Int) {
        if (track.assetKey.isBlank()) return
        releasePlayerOnly()
        requestFocus()

        val mp = MediaPlayer()
        try {
            appContext.assets.openFd("audio/duas/${track.assetKey}.m4a").use { afd ->
                mp.setAudioAttributes(audioAttributes)
                mp.setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
            }
            mp.prepare()
            if (state.speed != 1.0f) {
                try {
                    mp.playbackParams = mp.playbackParams.setSpeed(state.speed)
                } catch (_: Throwable) {
                    // Fallback to normal speed on unsupported devices.
                }
            }
            mp.setOnCompletionListener { handleTrackCompleted(track) }
            mp.setOnErrorListener { _, _, _ ->
                stop()
                state = state.copy(
                    errorBn = "দোয়ার অডিও চালু করা যায়নি।",
                    errorEn = "Could not play audio clip.",
                )
                true
            }
            player = mp
            mp.start()
            state = state.copy(
                activeTrackId = track.id,
                isPlaying = true,
                isSequenceMode = sequenceMode,
                currentRepeatIteration = iteration,
                errorBn = null,
                errorEn = null,
            )
        } catch (_: Throwable) {
            try {
                mp.release()
            } catch (_: Throwable) {
                // Ignore cleanup failure.
            }
            player = null
            abandonFocus()
            state = state.copy(
                activeTrackId = null,
                isPlaying = false,
                errorBn = "অডিও ফাইল খুঁজে পাওয়া যায়নি।",
                errorEn = "Audio asset not found.",
            )
        }
    }

    private fun handleTrackCompleted(track: AssetAudioTrack) {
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

        if (cur.isSequenceMode) {
            val playable = tracks.filter { it.assetKey.isNotBlank() }
            val idx = playable.indexOfFirst { it.id == track.id }
            val nextTrack = if (idx >= 0 && idx + 1 < playable.size) playable[idx + 1] else null
            if (nextTrack != null) {
                startTrack(nextTrack, sequenceMode = true, iteration = 1)
                return
            }
        }
        stop()
    }

    private fun replayCurrentPlayer() {
        val mp = player ?: return
        runCatching {
            mp.seekTo(0)
            mp.start()
            state = state.copy(isPlaying = true)
        }.onFailure {
            stop()
        }
    }

    private fun pauseInternal() {
        val mp = player
        if (mp != null) {
            try {
                if (mp.isPlaying) mp.pause()
            } catch (_: Throwable) {
                // Ignore invalid state.
            }
        }
        state = state.copy(isPlaying = false)
    }

    private fun resumeInternal() {
        val mp = player
        if (mp != null) {
            requestFocus()
            runCatching {
                mp.start()
                state = state.copy(isPlaying = true)
            }.onFailure {
                val track = tracks.firstOrNull { it.id == state.activeTrackId }
                if (track != null) startTrack(track, state.isSequenceMode, state.currentRepeatIteration)
            }
        }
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

    private fun releasePlayerOnly() {
        val mp = player ?: return
        player = null
        try {
            if (mp.isPlaying) mp.stop()
        } catch (_: Throwable) {
            // Ignore teardown stop error.
        }
        try {
            mp.release()
        } catch (_: Throwable) {
            // Ignore teardown release error.
        }
    }
}
