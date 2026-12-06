package com.ahmedsamy.alzaker.util

import android.content.Context
import android.content.pm.PackageManager
import android.os.Build

/**
 * Store awareness for the rating flow.
 *
 * The rating prompt only makes sense on devices that can reach Google Play.
 * FOSS builds published through IzzyOnDroid or F-Droid may run on de-Googled
 * devices without the Play Store client, where the prompt would send users to
 * a dead end, so it must be suppressed there.
 */
object StoreAvailability {

    /** Package name of the Google Play Store client. */
    const val PLAY_STORE_PACKAGE = "com.android.vending"

    /**
     * Whether the Google Play Store is installed for the current user.
     *
     * Any lookup failure (including [PackageManager.NameNotFoundException]) is
     * reported as "not installed": that is the safe default for FOSS
     * distributions, where a missing store must never surface a rating prompt.
     */
    fun isPlayStoreInstalled(context: Context): Boolean = runCatching {
        val packageManager = context.packageManager
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            packageManager.getPackageInfo(
                PLAY_STORE_PACKAGE,
                PackageManager.PackageInfoFlags.of(0L),
            )
        } else {
            @Suppress("DEPRECATION")
            packageManager.getPackageInfo(PLAY_STORE_PACKAGE, 0)
        }
        true
    }.getOrDefault(false)
}
