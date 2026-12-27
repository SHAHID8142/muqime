package com.muqime.app.feature.prayertimes

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.RingtoneManager
import android.net.Uri
import com.muqime.app.R

object RingtoneHelper {
    private var activePlayer: MediaPlayer? = null

    fun resolveUri(context: Context, mode: RingtoneMode, customUri: String?): Uri? = when (mode) {
        RingtoneMode.DEFAULT_ALARM ->
            RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
                ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
        RingtoneMode.GENTLE_CHIME -> rawUri(context, R.raw.tone_calm_chime)
        RingtoneMode.FAJR_DAWN -> rawUri(context, R.raw.tone_fajr_dawn)
        RingtoneMode.MASJID_BELL -> rawUri(context, R.raw.tone_masjid_bell)
        RingtoneMode.CUSTOM_URI -> customUri?.let { runCatching { Uri.parse(it) }.getOrNull() }
            ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
        RingtoneMode.VIBRATE_ONLY, RingtoneMode.SILENT -> null
    }

    private fun rawUri(context: Context, resId: Int): Uri =
        Uri.parse("android.resource://${context.packageName}/$resId")

    fun startPreview(
        context: Context,
        mode: RingtoneMode,
        customUri: String?,
        onFinished: () -> Unit,
    ): Boolean {
        stopPreview()
        val uri = resolveUri(context, mode, customUri) ?: return false
        return runCatching {
            val player = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_ALARM)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                setDataSource(context, uri)
                setOnCompletionListener {
                    stopPreview()
                    onFinished()
                }
                prepare()
                start()
            }
            activePlayer = player
            true
        }.getOrElse {
            stopPreview()
            false
        }
    }

    fun stopPreview() {
        runCatching {
            activePlayer?.let {
                if (it.isPlaying) it.stop()
                it.release()
            }
        }
        activePlayer = null
    }
}
