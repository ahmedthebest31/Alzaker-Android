package com.ahmedsamy.alzaker.data.local

import android.content.Context

/**
 * SharedPreferences-backed [SmartPromptStore]. The state is tiny and read
 * synchronously on app open, so SharedPreferences is a better fit than
 * DataStore here (no coroutine setup before the first prompt check).
 */
class SharedPreferencesSmartPromptStore(context: Context) : SmartPromptStore {

    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    override fun firstOpenAtMillis(nowMillis: Long): Long {
        val stored = prefs.getLong(KEY_FIRST_OPEN_AT, 0L)
        if (stored > 0L) return stored
        prefs.edit().putLong(KEY_FIRST_OPEN_AT, nowMillis).apply()
        return nowMillis
    }

    override fun lastGlobalPromptAtMillis(): Long = prefs.getLong(KEY_LAST_GLOBAL_PROMPT_AT, 0L)

    override fun record(type: SmartPromptType): SmartPromptRecord = SmartPromptRecord(
        dismissCount = prefs.getInt(key(type, KEY_SUFFIX_DISMISS_COUNT), 0),
        retired = prefs.getBoolean(key(type, KEY_SUFFIX_RETIRED), false),
        lastShownAtMillis = prefs.getLong(key(type, KEY_SUFFIX_LAST_SHOWN_AT), 0L),
    )

    override fun markShown(type: SmartPromptType, nowMillis: Long) {
        prefs.edit()
            .putLong(KEY_LAST_GLOBAL_PROMPT_AT, nowMillis)
            .putLong(key(type, KEY_SUFFIX_LAST_SHOWN_AT), nowMillis)
            .apply()
    }

    override fun markDismissed(type: SmartPromptType, nowMillis: Long) {
        val dismissCount = record(type).dismissCount + 1
        prefs.edit()
            .putInt(key(type, KEY_SUFFIX_DISMISS_COUNT), dismissCount)
            .putLong(key(type, KEY_SUFFIX_LAST_SHOWN_AT), nowMillis)
            .apply()
    }

    override fun retire(type: SmartPromptType, nowMillis: Long) {
        prefs.edit()
            .putBoolean(key(type, KEY_SUFFIX_RETIRED), true)
            .putLong(key(type, KEY_SUFFIX_LAST_SHOWN_AT), nowMillis)
            .apply()
    }

    private fun key(type: SmartPromptType, suffix: String): String =
        "prompt_${type.name.lowercase()}_$suffix"

    private companion object {
        const val PREFS_NAME = "smart_prompt_store"
        const val KEY_FIRST_OPEN_AT = "first_open_at"
        const val KEY_LAST_GLOBAL_PROMPT_AT = "last_global_prompt_at"
        const val KEY_SUFFIX_DISMISS_COUNT = "dismiss_count"
        const val KEY_SUFFIX_RETIRED = "retired"
        const val KEY_SUFFIX_LAST_SHOWN_AT = "last_shown_at"
    }
}
