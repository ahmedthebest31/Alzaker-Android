package com.ahmedsamy.alzaker.ui.widget

import android.app.Activity
import android.app.AlertDialog
import android.graphics.Color
import android.os.Bundle
import android.widget.TextView
import com.ahmedsamy.alzaker.AlzakerApp
import com.ahmedsamy.alzaker.data.local.TasbihStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/**
 * Small dialog activity opened by the tasbih widget's reset button. RemoteViews
 * cannot capture a long-press (the launcher owns it), so reset goes through
 * this confirmation dialog: 'تصفير العداد؟' with إلغاء / تصفير. Confirming
 * zeroes the shared store and re-renders every widget instance. Non-exported
 * (only the app's own PendingIntent reaches it) and excluded from recents.
 */
class TasbihResetActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val appContext = applicationContext as AlzakerApp
        val store = appContext.container.tasbihStore

        // Read the app-wide accessibility font multiplier off the main thread,
        // then show the dialog with the same enlarged white typography as the
        // Compose dialogs.
        CoroutineScope(Dispatchers.IO).launch {
            val multiplier = runCatching {
                appContext.container.settingsRepository.settings.first().fontSizeMultiplier
            }.getOrDefault(1f)
            runOnUiThread {
                if (isFinishing || isDestroyed) return@runOnUiThread
                showResetDialog(store, multiplier)
            }
        }
    }

    private fun showResetDialog(
        store: TasbihStore,
        multiplier: Float,
    ) {
        val dialog = AlertDialog.Builder(this)
            .setTitle("تصفير العداد؟")
            .setMessage("سيتم إعادة ضبط عدد التسبيحات إلى 0.")
            .setNegativeButton("إلغاء") { _, _ -> finish() }
            .setPositiveButton("تصفير") { _, _ ->
                store.setCount(0)
                TasbihWidgetRenderer.renderAll(applicationContext)
                finish()
            }
            .setOnCancelListener { finish() }
            .create()

        dialog.setOnShowListener {
            // The platform dialog stores its title in the framework's
            // alertTitle id (not exposed as a public R field on every SDK),
            // so resolve it by name; android.R.id.title covers OEM variants.
            val alertTitleId = resources.getIdentifier("alertTitle", "id", "android")
            listOf(alertTitleId, android.R.id.title).forEach { id ->
                if (id != 0) {
                    dialog.findViewById<TextView>(id)?.apply {
                        setTextColor(Color.WHITE)
                        textSize = 22f * multiplier
                    }
                }
            }
            dialog.findViewById<TextView>(android.R.id.message)?.apply {
                setTextColor(Color.WHITE)
                textSize = 17f * multiplier
            }
            dialog.getButton(AlertDialog.BUTTON_POSITIVE)?.apply {
                setTextColor(Color.WHITE)
                textSize = 16f * multiplier
            }
            dialog.getButton(AlertDialog.BUTTON_NEGATIVE)?.apply {
                setTextColor(Color.WHITE)
                textSize = 16f * multiplier
            }
        }
        dialog.show()
    }
}
