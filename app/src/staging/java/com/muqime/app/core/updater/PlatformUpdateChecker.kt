package com.muqime.app.core.updater

import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import com.muqime.app.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

@Serializable
private data class RemoteVersionManifest(
    val versionCode: Int,
    val versionName: String,
    val apkUrl: String,
    val notes: String = "",
)

/**
 * Dev / Friend-Audit APK Updater (ONLY compiled in debug & staging variants).
 * Checks GitHub Releases `version.json` and launches Android's native APK installer.
 * Completely excluded from Play Store `release` builds.
 */
object PlatformUpdateChecker : AppUpdateChecker {
    override val isSupported: Boolean = BuildConfig.ENABLE_DEV_UPDATER

    private val json = Json { ignoreUnknownKeys = true }

    override suspend fun checkForUpdate(context: Context): UpdateCheckResult = withContext(Dispatchers.IO) {
        val owner = BuildConfig.GITHUB_RELEASES_OWNER
        val repo = BuildConfig.GITHUB_RELEASES_REPO
        if (owner.isBlank() || repo.isBlank()) {
            return@withContext UpdateCheckResult.Error("GitHub রিলিজ কনফিগার করা হয়নি")
        }
        try {
            val manifestUrl =
                "https://github.com/$owner/$repo/releases/latest/download/version.json"
            val conn = (URL(manifestUrl).openConnection() as HttpURLConnection).apply {
                connectTimeout = 8_000
                readTimeout = 8_000
                instanceFollowRedirects = true
            }
            val code = conn.responseCode
            if (code != HttpURLConnection.HTTP_OK) {
                return@withContext UpdateCheckResult.Error("আপডেট পাওয়া যায়নি (HTTP $code)")
            }
            val body = conn.inputStream.bufferedReader().use { it.readText() }
            val remote = json.decodeFromString<RemoteVersionManifest>(body)
            if (remote.versionCode > BuildConfig.VERSION_CODE) {
                UpdateCheckResult.Available(
                    versionName = remote.versionName,
                    versionCode = remote.versionCode,
                    apkUrl = remote.apkUrl,
                    notes = remote.notes,
                )
            } else {
                UpdateCheckResult.UpToDate
            }
        } catch (_: java.net.UnknownHostException) {
            UpdateCheckResult.Error("ইন্টারনেট বা DNS সংযোগ পাওয়া যায়নি। Wi-Fi / Mobile Data চালু করে আবার চেষ্টা করুন।")
        } catch (e: Exception) {
            UpdateCheckResult.Error(e.localizedMessage ?: "ইন্টারনেট সংযোগ পরীক্ষা করুন")
        }
    }

    override suspend fun downloadAndInstall(context: Context, apkUrl: String): Result<Unit> =
        withContext(Dispatchers.IO) {
            runCatching {
                val updatesDir = File(context.cacheDir, "updates").apply { mkdirs() }
                val apkFile = File(updatesDir, "muqime-update.apk")
                val conn = (URL(apkUrl).openConnection() as HttpURLConnection).apply {
                    connectTimeout = 12_000
                    readTimeout = 30_000
                    instanceFollowRedirects = true
                }
                require(conn.responseCode == HttpURLConnection.HTTP_OK) {
                    "APK ডাউনলোড ব্যর্থ হয়েছে (HTTP ${conn.responseCode})"
                }
                conn.inputStream.use { input ->
                    apkFile.outputStream().use { output -> input.copyTo(output) }
                }

                val contentUri = FileProvider.getUriForFile(
                    context,
                    "${context.packageName}.fileprovider",
                    apkFile,
                )
                val installIntent = Intent(Intent.ACTION_VIEW).apply {
                    setDataAndType(contentUri, "application/vnd.android.package-archive")
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                withContext(Dispatchers.Main) {
                    context.startActivity(installIntent)
                }
            }
        }
}
