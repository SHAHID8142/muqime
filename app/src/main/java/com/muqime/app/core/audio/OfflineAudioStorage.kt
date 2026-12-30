package com.muqime.app.core.audio

import android.os.StatFs
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL

/**
 * Pure JVM-testable offline storage engine for downloaded & cached audio.
 * Stores all user-downloaded audio strictly under `filesDir/offline_audio/` with `.nomedia`
 * so Android media scanners never leak recitation clips into music/gallery apps.
 */
object OfflineAudioStorage {
    const val ROOT_DIR_NAME = "offline_audio"
    const val SURAH_SUBDIR = "surah"
    const val DAILY_DUA_SUBDIR = "daily_duas"
    const val LEGACY_QURAN_DIR = "quran_audio"
    const val NOMEDIA_FILE = ".nomedia"
    const val ALLOWED_REMOTE_PREFIX = "https://cdn.islamic.network/quran/audio/"
    const val ALLOWED_DUA_REMOTE_PREFIX = "https://raw.githubusercontent.com/YousefAsalya/Islamic-Pro-azkar-API/main/audio/"
    const val MIN_VALID_BYTES = 1024L
    const val MIN_FREE_SPACE_BUFFER_BYTES = 10L * 1024L * 1024L

    fun isAllowedRemoteUrl(url: String?): Boolean =
        !url.isNullOrBlank() &&
            url.endsWith(".mp3") &&
            (url.startsWith(ALLOWED_REMOTE_PREFIX) || url.startsWith(ALLOWED_DUA_REMOTE_PREFIX))

    fun surahFileName(globalNumber: Int): String = "husary_$globalNumber.mp3"

    fun surahRelativePath(globalNumber: Int): String = "$SURAH_SUBDIR/${surahFileName(globalNumber)}"

    fun dailyDuaRelativePath(duaId: String): String = "$DAILY_DUA_SUBDIR/${duaId}.mp3"

    fun offlineRootDir(baseFilesDir: File): File {
        val root = File(baseFilesDir, ROOT_DIR_NAME)
        if (!root.exists()) root.mkdirs()
        ensureNomedia(root)
        return root
    }

    fun offlineSurahDir(baseFilesDir: File): File {
        val root = offlineRootDir(baseFilesDir)
        val surahDir = File(root, SURAH_SUBDIR)
        if (!surahDir.exists()) surahDir.mkdirs()
        ensureNomedia(surahDir)
        migrateLegacyQuranAudioIfNeeded(baseFilesDir, surahDir)
        return surahDir
    }

    fun ensureNomedia(dir: File): File {
        if (!dir.exists()) dir.mkdirs()
        val nomedia = File(dir, NOMEDIA_FILE)
        if (!nomedia.exists()) {
            try {
                nomedia.createNewFile()
            } catch (_: Throwable) {
                // Ignore if parent filesystem rejects empty marker.
            }
        }
        return nomedia
    }

    fun resolveTargetFile(baseFilesDir: File, relativePath: String): File {
        val root = offlineRootDir(baseFilesDir)
        if (relativePath.startsWith("$SURAH_SUBDIR/")) {
            offlineSurahDir(baseFilesDir)
        }
        return File(root, relativePath).also { target ->
            target.parentFile?.let { ensureNomedia(it) }
        }
    }

    fun resolveLocalSurahFile(baseFilesDir: File, globalNumber: Int): File? {
        if (globalNumber !in 1..6236) return null
        val file = File(offlineSurahDir(baseFilesDir), surahFileName(globalNumber))
        return if (isValidAudioFile(file)) file else null
    }

    fun isRemoteCached(baseFilesDir: File, relativePath: String): Boolean =
        isValidAudioFile(resolveTargetFile(baseFilesDir, relativePath))

    fun isValidAudioFile(file: File): Boolean = file.exists() && file.length() > MIN_VALID_BYTES

    fun availableFreeBytes(baseFilesDir: File): Long {
        val dir = offlineRootDir(baseFilesDir)
        return runCatching { StatFs(dir.absolutePath).availableBytes }.getOrDefault(Long.MAX_VALUE)
    }

    fun downloadedBytesUsed(baseFilesDir: File): Long {
        val root = offlineRootDir(baseFilesDir)
        return root.walkTopDown()
            .filter { it.isFile && it.name != NOMEDIA_FILE }
            .sumOf { it.length() }
    }

    /**
     * Deletes all downloaded audio files and partial temp files under `offline_audio/`,
     * leaving `.nomedia` files and directory structure intact.
     */
    fun clearDownloadedAudio(baseFilesDir: File): Long {
        val root = offlineRootDir(baseFilesDir)
        var freed = 0L
        root.walkTopDown()
            .filter { it.isFile && it.name != NOMEDIA_FILE }
            .forEach { file ->
                val len = file.length()
                if (file.delete()) {
                    freed += len
                }
            }
        // Also remove any leftover legacy directory if present.
        val legacyDir = File(baseFilesDir, LEGACY_QURAN_DIR)
        if (legacyDir.exists()) {
            legacyDir.walkTopDown()
                .filter { it.isFile }
                .forEach { file ->
                    freed += file.length()
                    file.delete()
                }
        }
        ensureNomedia(root)
        ensureNomedia(File(root, SURAH_SUBDIR))
        return freed
    }

    /**
     * Resumable file downloader supporting HTTP 206 byte-range continuation into `.part`
     * temp files and atomic promotion onto [relativePath] once verified.
     */
    @Throws(Exception::class)
    fun downloadResumableBlocking(
        baseFilesDir: File,
        remoteUrl: String,
        relativePath: String,
        expectedSizeBytes: Long = 0L,
        isCancelled: () -> Boolean = { false },
    ): File {
        require(isAllowedRemoteUrl(remoteUrl)) { "Disallowed audio URL: $remoteUrl" }
        val target = resolveTargetFile(baseFilesDir, relativePath)
        if (isValidAudioFile(target)) {
            return target
        }

        val partFile = File(target.parentFile, "${target.name}.part")
        val existingPartLen = if (partFile.exists()) partFile.length() else 0L
        if (expectedSizeBytes > MIN_VALID_BYTES && existingPartLen > expectedSizeBytes) {
            partFile.delete()
        }
        val resumeOffset = if (partFile.exists()) partFile.length() else 0L

        val conn = (URL(remoteUrl).openConnection() as HttpURLConnection).apply {
            connectTimeout = 10_000
            readTimeout = 15_000
            requestMethod = "GET"
            instanceFollowRedirects = true
            if (resumeOffset > 0L) {
                setRequestProperty("Range", "bytes=$resumeOffset-")
            }
        }

        try {
            val code = conn.responseCode
            val appending = code == HttpURLConnection.HTTP_PARTIAL && resumeOffset > 0L
            if (code != HttpURLConnection.HTTP_OK && !appending) {
                if (code == 416 && resumeOffset > MIN_VALID_BYTES) {
                    // Range already complete; promote directly if valid.
                    if (partFile.renameTo(target) || runCatching {
                            partFile.copyTo(target, overwrite = true); partFile.delete(); true
                        }.getOrDefault(false)
                    ) {
                        if (isValidAudioFile(target)) return target
                    }
                }
                throw IllegalStateException("HTTP $code")
            }

            if (!appending && partFile.exists()) {
                partFile.delete()
            }

            var totalWritten = if (appending) resumeOffset else 0L
            conn.inputStream.use { input ->
                FileOutputStream(partFile, appending).use { output ->
                    val buf = ByteArray(8192)
                    while (true) {
                        if (isCancelled()) {
                            output.flush()
                            throw InterruptedException("Download cancelled")
                        }
                        val read = input.read(buf)
                        if (read <= 0) break
                        output.write(buf, 0, read)
                        totalWritten += read
                    }
                    output.flush()
                }
            }

            if (totalWritten <= MIN_VALID_BYTES) {
                partFile.delete()
                throw IllegalStateException("Downloaded audio too small ($totalWritten bytes)")
            }

            if (target.exists()) target.delete()
            if (!partFile.renameTo(target)) {
                partFile.copyTo(target, overwrite = true)
                partFile.delete()
            }
            return target
        } finally {
            conn.disconnect()
        }
    }

    private fun migrateLegacyQuranAudioIfNeeded(baseFilesDir: File, newSurahDir: File) {
        val legacyDir = File(baseFilesDir, LEGACY_QURAN_DIR)
        if (!legacyDir.exists() || !legacyDir.isDirectory) return
        val children = legacyDir.listFiles() ?: return
        children.forEach { src ->
            if (src.isFile && src.name.endsWith(".mp3") && isValidAudioFile(src)) {
                val dest = File(newSurahDir, src.name)
                if (!isValidAudioFile(dest)) {
                    if (!src.renameTo(dest)) {
                        try {
                            src.copyTo(dest, overwrite = true)
                            src.delete()
                        } catch (_: Throwable) {
                            // Leave legacy file intact if copy fails.
                        }
                    }
                } else {
                    src.delete()
                }
            } else if (src.isFile && src.name.endsWith(".tmp")) {
                src.delete()
            }
        }
        if (legacyDir.listFiles()?.isEmpty() == true) {
            legacyDir.delete()
        }
    }
}
