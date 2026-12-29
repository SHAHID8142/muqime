package com.muqime.app.core.audio

import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.work.CoroutineWorker
import androidx.work.ForegroundInfo
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import com.muqime.app.MainActivity
import com.muqime.app.MuqimeApp
import com.muqime.app.R
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Resumable WorkManager worker that downloads every remote audio track from UnifiedAudioManifest
 * into `filesDir/offline_audio/` using `.part` atomic writes and skips already-valid files.
 */
class AudioDownloadWorker(
    appContext: Context,
    workerParams: WorkerParameters,
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        val filesDir = applicationContext.filesDir
        val items = UnifiedAudioManifest.loadFromContext(applicationContext)
            .filter { it.storageKind == AudioStorageKind.REMOTE_CACHEABLE && !it.remoteUrl.isNullOrBlank() }

        val totalCount = items.size
        if (totalCount == 0) {
            return@withContext Result.success()
        }

        OfflineAudioStorage.offlineSurahDir(filesDir)

        var doneCount = items.count {
            OfflineAudioStorage.isRemoteCached(filesDir, it.localRelativePath)
        }

        trySetForeground(doneCount, totalCount)
        setProgress(
            workDataOf(
                OfflineAudioManager.KEY_DONE_COUNT to doneCount,
                OfflineAudioManager.KEY_TOTAL_COUNT to totalCount,
            ),
        )

        items.forEach { item ->
            if (isStopped) {
                return@withContext Result.success()
            }
            val alreadyCached = OfflineAudioStorage.isRemoteCached(filesDir, item.localRelativePath)
            if (!alreadyCached) {
                val url = item.remoteUrl ?: return@forEach
                val result = runCatching {
                    OfflineAudioStorage.downloadResumableBlocking(
                        baseFilesDir = filesDir,
                        remoteUrl = url,
                        relativePath = item.localRelativePath,
                        expectedSizeBytes = item.expectedSizeBytes,
                        isCancelled = { isStopped },
                    )
                }
                if (result.isFailure) {
                    if (isStopped || result.exceptionOrNull() is InterruptedException) {
                        return@withContext Result.success()
                    }
                    OfflineAudioManager.notifyCacheUpdated(applicationContext)
                    return@withContext if (runAttemptCount < 2) {
                        Result.retry()
                    } else {
                        Result.failure(
                            workDataOf(
                                OfflineAudioManager.KEY_ERROR_BN to
                                    "ইন্টারনেট সংযোগ বিচ্ছিন্ন হওয়ায় ডাউনলোড থেমেছে। সংযোগ চালু হলে আবার চেষ্টা করুন।",
                                OfflineAudioManager.KEY_ERROR_EN to
                                    "Download paused due to network error. Please try again when connected.",
                            ),
                        )
                    }
                }
                doneCount++
                OfflineAudioManager.notifyCacheUpdated(applicationContext)
                trySetForeground(doneCount, totalCount)
                setProgress(
                    workDataOf(
                        OfflineAudioManager.KEY_DONE_COUNT to doneCount,
                        OfflineAudioManager.KEY_TOTAL_COUNT to totalCount,
                    ),
                )
            }
        }

        OfflineAudioManager.notifyCacheUpdated(applicationContext)
        Result.success()
    }

    private suspend fun trySetForeground(done: Int, total: Int) {
        try {
            setForeground(createForegroundInfo(done, total))
        } catch (_: Throwable) {
            // Foreground service promotion can be restricted on background retry; continue silently.
        }
    }

    private fun createForegroundInfo(done: Int, total: Int): ForegroundInfo {
        val pct = if (total > 0) ((done * 100) / total).coerceIn(0, 100) else 0
        val title = "অফলাইন অডিও ডাউনলোড হচ্ছে"
        val body = "${OfflineAudioManager.formatBnDigits(pct)}% সম্পন্ন (${OfflineAudioManager.formatBnDigits(done)}/${OfflineAudioManager.formatBnDigits(total)})"

        val launchIntent = Intent(applicationContext, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pi = PendingIntent.getActivity(
            applicationContext,
            NOTIFICATION_ID,
            launchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val notif = NotificationCompat.Builder(applicationContext, MuqimeApp.CHANNEL_OFFLINE_AUDIO_DOWNLOAD)
            .setSmallIcon(R.drawable.ic_notif_muqime)
            .setContentTitle(title)
            .setContentText(body)
            .setOnlyAlertOnce(true)
            .setOngoing(true)
            .setSilent(true)
            .setProgress(total.coerceAtLeast(1), done.coerceIn(0, total), false)
            .setContentIntent(pi)
            .build()

        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            ForegroundInfo(NOTIFICATION_ID, notif, ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC)
        } else {
            ForegroundInfo(NOTIFICATION_ID, notif)
        }
    }

    private companion object {
        const val NOTIFICATION_ID = 7402
    }
}
