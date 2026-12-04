package com.ahmedsamy.alzaker.util

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.util.Log
import com.google.android.play.core.review.ReviewManagerFactory

/**
 * Thin wrapper around Google Play's In-App Review API.
 *
 * The flow is best-effort: Play may decide not to show the review dialog at
 * all (quota), and the API is unavailable on devices without Play Services.
 * In both cases [onUnavailable] is invoked so the caller can fall back to the
 * Play Store listing page.
 */
object InAppReview {

    private const val TAG = "InAppReview"

    /**
     * Requests and launches the in-app review flow. [onUnavailable] runs only
     * when the flow cannot even be started (no Activity, Play Services missing,
     * or the request task fails); it is never called after a successful launch.
     */
    fun launch(context: Context, onUnavailable: () -> Unit) {
        val activity = context.findActivity()
        if (activity == null || activity.isFinishing || activity.isDestroyed) {
            onUnavailable()
            return
        }

        val manager = runCatching { ReviewManagerFactory.create(activity) }
            .onFailure { Log.w(TAG, "Play In-App Review unavailable.", it) }
            .getOrNull()
        if (manager == null) {
            onUnavailable()
            return
        }

        runCatching {
            manager.requestReviewFlow().addOnCompleteListener { task ->
                if (!task.isSuccessful) {
                    Log.w(TAG, "Review request failed.", task.exception)
                    onUnavailable()
                    return@addOnCompleteListener
                }
                runCatching { manager.launchReviewFlow(activity, task.result) }
                    .onFailure {
                        Log.w(TAG, "Review flow could not be launched.", it)
                        onUnavailable()
                    }
            }
        }.onFailure {
            Log.w(TAG, "Review request could not be started.", it)
            onUnavailable()
        }
    }

    private fun Context.findActivity(): Activity? {
        var current: Context? = this
        while (current is ContextWrapper) {
            if (current is Activity) return current
            current = current.baseContext
        }
        return current as? Activity
    }
}
