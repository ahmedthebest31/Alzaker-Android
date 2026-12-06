package com.ahmedsamy.alzaker.util

import android.content.Context
import android.content.Intent
import android.net.Uri

/**
 * Single source of truth for the app's external links and share message.
 * Previously duplicated in `SettingsScreen`; now shared with the prompts so
 * the store, donation and share targets can never drift apart.
 */
object AppLinks {

    const val APP_ID = "com.ahmedsamy.alzaker"

    /** Deep link handled by the Play Store app itself. */
    const val MARKET_URL = "market://details?id=$APP_ID"

    /** Web fallback for devices without a Play Store client. */
    const val ANDROID_STORE_URL = "https://play.google.com/store/apps/details?id=$APP_ID"

    const val PAYPAL_URL = "https://www.paypal.com/paypalme/ahmedthebest31"
    const val INSTAPAY_URL = "https://ipn.eg/S/ahmedsamyelkhouly/instapay/1KWwcR"

    const val SHARE_MESSAGE = "✨ تطبيق \"الذاكر\" يساعدك على ذكر الله، حمله الآن! ✨\n" +
        ANDROID_STORE_URL

    /**
     * Opens the Play Store listing of this app.
     *
     * The `market://` intent is tried first so the user lands directly on the
     * store page where the five-star rating is one tap away. The HTTPS listing
     * is the fallback for devices with no Play Store client. This is used
     * instead of the Play In-App Review flow, which silently completes without
     * any UI on sideloaded builds or when Play quota suppresses it.
     */
    fun openStoreListing(context: Context): Boolean =
        open(context, MARKET_URL) || open(context, ANDROID_STORE_URL)

    /** Opens [url] in a browser or the matching app. Returns false on failure. */
    fun open(context: Context, url: String): Boolean = runCatching {
        context.startActivity(
            Intent(Intent.ACTION_VIEW, Uri.parse(url))
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
        )
        true
    }.getOrDefault(false)
}
