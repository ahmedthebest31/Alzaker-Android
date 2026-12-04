package com.ahmedsamy.alzaker.data.local

import android.content.Context
import android.content.SharedPreferences
import java.time.LocalDate

/**
 * Persistent store for the "الإحصائيات" (Statistics) screen: lifetime and
 * today's tasbih counts, the daily streak (consecutive active days) and its
 * best value, and the total number of completed azkar/wirds.
 *
 * Backed by a dedicated SharedPreferences file so reads stay synchronous (the
 * widget receiver runs in the app process and may update it). In-process
 * observers are notified via [registerListener].
 */
interface ZikrStatsStore {

    val totalTasbih: Int

    val todayTasbih: Int

    val currentStreak: Int

    val bestStreak: Int

    val completedAzkar: Int

    /** Records a single tasbih increment coming from the app or the widget. */
    fun recordTasbihIncrement()

    /** Records a completed dhikr/wird (goal reached in DhikrDetails). */
    fun recordDhikrCompleted()

    /** Clears every statistic (irreversible). */
    fun reset()

    fun registerListener(listener: SharedPreferences.OnSharedPreferenceChangeListener)

    fun unregisterListener(listener: SharedPreferences.OnSharedPreferenceChangeListener)
}

class SharedPreferencesZikrStatsStore(context: Context) : ZikrStatsStore {

    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private fun today(): String = LocalDate.now().toString()

    private fun yesterday(): String = LocalDate.now().minusDays(1).toString()

    override val totalTasbih: Int
        get() = prefs.getInt(KEY_TOTAL_TASBIH, 0)

    override val todayTasbih: Int
        get() {
            if (prefs.getString(KEY_TODAY_DATE, null) != today()) return 0
            return prefs.getInt(KEY_TODAY_COUNT, 0)
        }

    override val currentStreak: Int
        get() {
            val last = prefs.getString(KEY_LAST_ACTIVE_DATE, null) ?: return 0
            val today = today()
            if (last != today && last != yesterday()) return 0
            return prefs.getInt(KEY_CURRENT_STREAK, 0)
        }

    override val bestStreak: Int
        get() = prefs.getInt(KEY_BEST_STREAK, 0)

    override val completedAzkar: Int
        get() = prefs.getInt(KEY_COMPLETED_AZKAR, 0)

    override fun recordTasbihIncrement() {
        val editor = prefs.edit()
        editor.putInt(KEY_TOTAL_TASBIH, totalTasbih + 1)

        val today = today()
        val storedDate = prefs.getString(KEY_TODAY_DATE, null)
        val newTodayCount = if (storedDate == today) prefs.getInt(KEY_TODAY_COUNT, 0) + 1 else 1
        editor.putString(KEY_TODAY_DATE, today)
        editor.putInt(KEY_TODAY_COUNT, newTodayCount)

        updateStreak(editor, today)
        editor.apply()
    }

    override fun recordDhikrCompleted() {
        val editor = prefs.edit()
        editor.putInt(KEY_COMPLETED_AZKAR, completedAzkar + 1)

        val today = today()
        val storedDate = prefs.getString(KEY_TODAY_DATE, null)
        if (storedDate != today) {
            editor.putString(KEY_TODAY_DATE, today)
            // keep today's tasbih count as-is (0 effective) but stamp the date
            if (!prefs.contains(KEY_TODAY_COUNT)) editor.putInt(KEY_TODAY_COUNT, 0)
        }

        updateStreak(editor, today)
        editor.apply()
    }

    override fun reset() {
        prefs.edit().clear().apply()
    }

    override fun registerListener(listener: SharedPreferences.OnSharedPreferenceChangeListener) {
        prefs.registerOnSharedPreferenceChangeListener(listener)
    }

    override fun unregisterListener(listener: SharedPreferences.OnSharedPreferenceChangeListener) {
        prefs.unregisterOnSharedPreferenceChangeListener(listener)
    }

    private fun updateStreak(editor: SharedPreferences.Editor, today: String) {
        val last = prefs.getString(KEY_LAST_ACTIVE_DATE, null)
        val current = prefs.getInt(KEY_CURRENT_STREAK, 0)
        val newStreak = when {
            last == today -> current.coerceAtLeast(1)
            last == yesterday() -> current + 1
            else -> 1
        }
        editor.putString(KEY_LAST_ACTIVE_DATE, today)
        editor.putInt(KEY_CURRENT_STREAK, newStreak)
        val best = prefs.getInt(KEY_BEST_STREAK, 0)
        if (newStreak > best) editor.putInt(KEY_BEST_STREAK, newStreak)
    }

    private companion object {
        const val PREFS_NAME = "zikr_stats_store"
        const val KEY_TOTAL_TASBIH = "total_tasbih"
        const val KEY_TODAY_DATE = "today_date"
        const val KEY_TODAY_COUNT = "today_count"
        const val KEY_LAST_ACTIVE_DATE = "last_active_date"
        const val KEY_CURRENT_STREAK = "current_streak"
        const val KEY_BEST_STREAK = "best_streak"
        const val KEY_COMPLETED_AZKAR = "completed_azkar"
    }
}