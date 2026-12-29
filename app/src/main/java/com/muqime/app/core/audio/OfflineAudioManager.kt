package com.muqime.app.core.audio

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import androidx.work.Constraints
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkInfo
import androidx.work.WorkManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

enum class OfflineDownloadStatus {
    IDLE,
    WAITING_FOR_WIFI,
    DOWNLOADING,
    COMPLETED,
    ERROR,
}

data class OfflineAudioSnapshot(
    val loaded: Boolean = false,
    val totalCount: Int = 0,
    val readyCount: Int = 0,
    val downloadableTotalCount: Int = 0,
    val downloadableReadyCount: Int = 0,
    val remainingBytes: Long = 0L,
    val usedDownloadBytes: Long = 0L,
    val availableFreeBytes: Long = Long.MAX_VALUE,
    val packSummaries: List<AudioPackSummary> = emptyList(),
    val status: OfflineDownloadStatus = OfflineDownloadStatus.IDLE,
    val activeProgressDone: Int = 0,
    val activeProgressTotal: Int = 0,
    val errorBn: String? = null,
    val errorEn: String? = null,
) {
    val isFullyDownloaded: Boolean
        get() = loaded && totalCount > 0 && downloadableReadyCount >= downloadableTotalCount

    val isDownloadingOrQueued: Boolean
        get() = status == OfflineDownloadStatus.DOWNLOADING || status == OfflineDownloadStatus.WAITING_FOR_WIFI
}

object OfflineAudioManager {
    const val UNIQUE_WORK_NAME = "muqime_offline_audio_download"
    const val KEY_DONE_COUNT = "done_count"
    const val KEY_TOTAL_COUNT = "total_count"
    const val KEY_ERROR_BN = "error_bn"
    const val KEY_ERROR_EN = "error_en"
    const val KEY_WIFI_ONLY = "wifi_only"

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    @Volatile
    private var observingWork = false

    private val _snapshot = MutableStateFlow(OfflineAudioSnapshot())
    val snapshot: StateFlow<OfflineAudioSnapshot> = _snapshot.asStateFlow()

    private val _cacheVersion = MutableStateFlow(0L)
    val cacheVersion: StateFlow<Long> = _cacheVersion.asStateFlow()

    private var lastWorkInfo: WorkInfo? = null
    private var wifiOnlyConstraintActive = true
    private var localErrorBn: String? = null
    private var localErrorEn: String? = null

    fun initializeObserver(context: Context) {
        val appContext = context.applicationContext
        if (!observingWork) {
            observingWork = true
            scope.launch {
                OfflineAudioStorage.offlineSurahDir(appContext.filesDir)
                refresh(appContext)
                WorkManager.getInstance(appContext)
                    .getWorkInfosForUniqueWorkFlow(UNIQUE_WORK_NAME)
                    .collect { infos ->
                        lastWorkInfo = infos.firstOrNull()
                        if (lastWorkInfo?.state == WorkInfo.State.RUNNING || lastWorkInfo?.state == WorkInfo.State.SUCCEEDED) {
                            localErrorBn = null
                            localErrorEn = null
                        }
                        refresh(appContext)
                    }
            }
        } else {
            scope.launch { refresh(appContext) }
        }
    }

    fun notifyCacheUpdated(context: Context) {
        _cacheVersion.value = _cacheVersion.value + 1L
        val appContext = context.applicationContext
        scope.launch { refresh(appContext) }
    }

    fun refresh(context: Context) {
        val appContext = context.applicationContext
        val manifest = UnifiedAudioManifest.loadFromContext(appContext)
        val filesDir = appContext.filesDir
        OfflineAudioStorage.offlineSurahDir(filesDir)

        var readyTotal = 0
        var downloadableTotal = 0
        var downloadableReady = 0
        var remainingBytes = 0L

        val summaries = AudioPackId.entries.map { packId ->
            val packItems = manifest.filter { it.packId == packId }
            var packReady = 0
            var packTotalBytes = 0L
            var packDownloadedBytes = 0L

            packItems.forEach { item ->
                packTotalBytes += item.expectedSizeBytes
                when (item.storageKind) {
                    AudioStorageKind.BUNDLED_ASSET -> {
                        readyTotal++
                        packReady++
                        packDownloadedBytes += item.expectedSizeBytes
                    }
                    AudioStorageKind.REMOTE_CACHEABLE -> {
                        downloadableTotal++
                        val file = OfflineAudioStorage.resolveTargetFile(filesDir, item.localRelativePath)
                        if (OfflineAudioStorage.isValidAudioFile(file)) {
                            readyTotal++
                            downloadableReady++
                            packReady++
                            packDownloadedBytes += file.length().coerceAtLeast(item.expectedSizeBytes)
                        } else {
                            remainingBytes += item.expectedSizeBytes
                        }
                    }
                }
            }

            val (titleBn, titleEn) = when (packId) {
                AudioPackId.WUDU_SALAH_ESSENTIALS -> "ওযু ও নামাজ পাঠ" to "Wudu & Salah Lessons"
                AudioPackId.DUA_LIBRARY -> "দোয়া ও তাসবিহ লাইব্রেরি" to "Dua & Adhkar Library"
                AudioPackId.SURAH_LIBRARY -> "সূরা ও তিলাওয়াত লাইব্রেরি" to "Surah Recitation Library"
            }

            AudioPackSummary(
                packId = packId,
                titleBn = titleBn,
                titleEn = titleEn,
                totalCount = packItems.size,
                readyCount = packReady,
                totalBytes = packTotalBytes,
                downloadedBytes = packDownloadedBytes,
                isBundled = packItems.all { it.storageKind == AudioStorageKind.BUNDLED_ASSET },
            )
        }

        val info = lastWorkInfo
        val allDone = downloadableTotal > 0 && downloadableReady >= downloadableTotal

        var status = when {
            allDone -> OfflineDownloadStatus.COMPLETED
            info?.state == WorkInfo.State.RUNNING -> OfflineDownloadStatus.DOWNLOADING
            info?.state == WorkInfo.State.ENQUEUED -> {
                if (wifiOnlyConstraintActive && !isUnmeteredConnection(appContext)) {
                    OfflineDownloadStatus.WAITING_FOR_WIFI
                } else {
                    OfflineDownloadStatus.DOWNLOADING
                }
            }
            info?.state == WorkInfo.State.BLOCKED -> OfflineDownloadStatus.WAITING_FOR_WIFI
            info?.state == WorkInfo.State.FAILED || localErrorBn != null -> OfflineDownloadStatus.ERROR
            else -> OfflineDownloadStatus.IDLE
        }

        val progressDone = when (info?.state) {
            WorkInfo.State.RUNNING -> info.progress.getInt(KEY_DONE_COUNT, downloadableReady)
            else -> downloadableReady
        }.coerceIn(0, downloadableTotal.coerceAtLeast(1))

        val errorBn = localErrorBn ?: info?.outputData?.getString(KEY_ERROR_BN)?.takeIf {
            status == OfflineDownloadStatus.ERROR && !allDone
        }
        val errorEn = localErrorEn ?: info?.outputData?.getString(KEY_ERROR_EN)?.takeIf {
            status == OfflineDownloadStatus.ERROR && !allDone
        }
        if (errorBn != null && !allDone && info?.state != WorkInfo.State.RUNNING && info?.state != WorkInfo.State.ENQUEUED) {
            status = OfflineDownloadStatus.ERROR
        }

        _snapshot.value = OfflineAudioSnapshot(
            loaded = true,
            totalCount = manifest.size,
            readyCount = readyTotal,
            downloadableTotalCount = downloadableTotal,
            downloadableReadyCount = downloadableReady,
            remainingBytes = remainingBytes,
            usedDownloadBytes = OfflineAudioStorage.downloadedBytesUsed(filesDir),
            availableFreeBytes = OfflineAudioStorage.availableFreeBytes(filesDir),
            packSummaries = summaries,
            status = status,
            activeProgressDone = progressDone,
            activeProgressTotal = downloadableTotal,
            errorBn = errorBn,
            errorEn = errorEn,
        )
    }

    /**
     * Checks free disk space via StatFs and starts or resumes WorkManager download
     * using ExistingWorkPolicy.KEEP.
     */
    fun startDownloadAll(context: Context, wifiOnly: Boolean): Boolean {
        val appContext = context.applicationContext
        initializeObserver(appContext)
        refresh(appContext)

        val current = _snapshot.value
        if (current.isFullyDownloaded) {
            localErrorBn = null
            localErrorEn = null
            return true
        }

        val requiredWithBuffer = current.remainingBytes + OfflineAudioStorage.MIN_FREE_SPACE_BUFFER_BYTES
        val freeBytes = OfflineAudioStorage.availableFreeBytes(appContext.filesDir)
        if (freeBytes < requiredWithBuffer) {
            val neededMb = formatMb((requiredWithBuffer / (1024.0 * 1024.0)), bn = true)
            val neededMbEn = formatMb((requiredWithBuffer / (1024.0 * 1024.0)), bn = false)
            localErrorBn = "ফোনে পর্যাপ্ত খালি স্টোরেজ নেই (অন্তত $neededMb MB খালি জায়গা প্রয়োজন)।"
            localErrorEn = "Not enough free storage space (at least $neededMbEn MB needed)."
            scope.launch { refresh(appContext) }
            return false
        }

        localErrorBn = null
        localErrorEn = null
        wifiOnlyConstraintActive = wifiOnly

        val constraints = Constraints.Builder()
            .setRequiredNetworkType(if (wifiOnly) NetworkType.UNMETERED else NetworkType.CONNECTED)
            .build()

        val request = OneTimeWorkRequestBuilder<AudioDownloadWorker>()
            .setConstraints(constraints)
            .setInputData(androidx.work.workDataOf(KEY_WIFI_ONLY to wifiOnly))
            .build()

        WorkManager.getInstance(appContext).enqueueUniqueWork(
            UNIQUE_WORK_NAME,
            ExistingWorkPolicy.KEEP,
            request,
        )
        scope.launch { refresh(appContext) }
        return true
    }

    fun cancelDownload(context: Context) {
        val appContext = context.applicationContext
        localErrorBn = null
        localErrorEn = null
        WorkManager.getInstance(appContext).cancelUniqueWork(UNIQUE_WORK_NAME)
        scope.launch { refresh(appContext) }
    }

    fun deleteAllDownloaded(context: Context) {
        val appContext = context.applicationContext
        localErrorBn = null
        localErrorEn = null
        WorkManager.getInstance(appContext).cancelUniqueWork(UNIQUE_WORK_NAME)
        scope.launch {
            OfflineAudioStorage.clearDownloadedAudio(appContext.filesDir)
            _cacheVersion.value = _cacheVersion.value + 1L
            refresh(appContext)
        }
    }

    fun isNetworkAvailable(context: Context): Boolean {
        val cm = context.applicationContext.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
            ?: return false
        val active = cm.activeNetwork ?: return false
        val caps = cm.getNetworkCapabilities(active) ?: return false
        return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
            (caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED) ||
                caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) ||
                caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) ||
                caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET))
    }

    fun isUnmeteredConnection(context: Context): Boolean {
        val cm = context.applicationContext.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
            ?: return false
        val active = cm.activeNetwork ?: return false
        val caps = cm.getNetworkCapabilities(active) ?: return false
        return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_NOT_METERED) ||
            caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) ||
            caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET)
    }

    fun isMeteredConnection(context: Context): Boolean =
        isNetworkAvailable(context) && !isUnmeteredConnection(context)

    fun formatBnDigits(value: Int): String = toBnDigits(value.toString())

    fun formatMb(mb: Double, bn: Boolean): String {
        val rounded = String.format(java.util.Locale.US, "%.1f", mb.coerceAtLeast(0.0))
        return if (bn) toBnDigits(rounded) else rounded
    }

    fun formatBytesAsMb(bytes: Long, bn: Boolean): String =
        formatMb(bytes / (1024.0 * 1024.0), bn = bn)

    private val bnDigits = charArrayOf('০', '১', '২', '৩', '৪', '৫', '৬', '৭', '৮', '৯')

    fun toBnDigits(input: String): String = buildString(input.length) {
        input.forEach { ch ->
            if (ch in '0'..'9') append(bnDigits[ch - '0']) else append(ch)
        }
    }
}
