package com.ahmedsamy.alzaker.data.local

/** The three polite, non-blocking prompts the app may show. */
enum class SmartPromptType {

    /** Google Play in-app review request. */
    RATING,

    /** Invitation to share the app with others. */
    SHARE,

    /** Invitation to support the app with a small donation. */
    SUPPORT,
}

/**
 * Persisted state of one [SmartPromptType].
 *
 * @param dismissCount how many times the user chose "ليس الآن" or pressed back.
 * @param retired true once the prompt must never be shown again (primary
 *   action taken or "عدم الإظهار مرة أخرى").
 * @param lastShownAtMillis epoch millis of the last time it was shown, or 0.
 */
data class SmartPromptRecord(
    val dismissCount: Int = 0,
    val retired: Boolean = false,
    val lastShownAtMillis: Long = 0L,
)

/**
 * Persistent state for the smart prompts. Kept behind an interface so the
 * timing policy in `SmartPromptManager` can be unit tested on the JVM with an
 * in-memory implementation.
 *
 * All timestamps are epoch milliseconds and are supplied by the caller so the
 * policy stays deterministic under test.
 */
interface SmartPromptStore {

    /**
     * Returns the first-open timestamp, storing [nowMillis] when this is the
     * very first call. The value never moves afterwards.
     */
    fun firstOpenAtMillis(nowMillis: Long): Long

    /** Epoch millis of the last prompt of any type that was shown, or 0. */
    fun lastGlobalPromptAtMillis(): Long

    fun record(type: SmartPromptType): SmartPromptRecord

    /** Marks [type] as shown now, starting the global cooldown. */
    fun markShown(type: SmartPromptType, nowMillis: Long)

    /** Records one "not now" attempt for [type]. */
    fun markDismissed(type: SmartPromptType, nowMillis: Long)

    /** Permanently retires [type]. */
    fun retire(type: SmartPromptType, nowMillis: Long)
}
