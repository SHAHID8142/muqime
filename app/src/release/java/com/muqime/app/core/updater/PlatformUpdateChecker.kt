package com.muqime.app.core.updater

import android.content.Context

/**
 * Play Store release variant: updater is completely disabled per Google Play policy.
 */
object PlatformUpdateChecker : AppUpdateChecker {
    override val isSupported: Boolean = false

    override suspend fun checkForUpdate(context: Context): UpdateCheckResult =
        UpdateCheckResult.UnsupportedInRelease

    override suspend fun downloadAndInstall(context: Context, apkUrl: String): Result<Unit> =
        Result.failure(UnsupportedOperationException("Not supported in Play Store release"))
}
