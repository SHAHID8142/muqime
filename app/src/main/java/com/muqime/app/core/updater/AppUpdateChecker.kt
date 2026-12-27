package com.muqime.app.core.updater

import android.content.Context

sealed interface UpdateCheckResult {
    data object UpToDate : UpdateCheckResult
    data object UnsupportedInRelease : UpdateCheckResult
    data class Available(
        val versionName: String,
        val versionCode: Int,
        val apkUrl: String,
        val notes: String,
    ) : UpdateCheckResult
    data class Error(val message: String) : UpdateCheckResult
}

interface AppUpdateChecker {
    val isSupported: Boolean
    suspend fun checkForUpdate(context: Context): UpdateCheckResult
    suspend fun downloadAndInstall(context: Context, apkUrl: String): Result<Unit>
}
