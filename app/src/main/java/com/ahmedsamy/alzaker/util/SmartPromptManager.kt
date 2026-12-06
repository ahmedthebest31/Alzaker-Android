package com.ahmedsamy.alzaker.util

import com.ahmedsamy.alzaker.data.local.SmartPromptRecord
import com.ahmedsamy.alzaker.data.local.SmartPromptStore
import com.ahmedsamy.alzaker.data.local.SmartPromptType

/**
 * Decides whether a polite prompt may be shown and records the outcome.
 *
 * The policy is intentionally conservative:
 * - a prompt is evaluated once per app launch (the caller enforces this),
 * - at most one prompt per launch, chosen in [SmartPromptType] declaration order,
 * - a global cooldown of 48 hours between any two prompts,
 * - at most [MAX_ATTEMPTS] "not now" attempts per prompt,
 * - a primary action or "don't show again" retires the prompt forever.
 *
 * All methods take [nowMillis] so the behaviour is fully deterministic in unit
 * tests; production callers pass [System.currentTimeMillis].
 *
 * The rating prompt is additionally gated on [playStoreInstalled]: FOSS builds
 * distributed outside Google Play may run on de-Googled devices, where asking
 * the user to rate the app on a store that is not installed is pure noise.
 */
class SmartPromptManager(private val store: SmartPromptStore) {

    /**
     * Returns the prompt to show now, or null. Marks the chosen prompt as
     * shown, which starts the global cooldown.
     */
    fun evaluate(
        totalTasbih: Int,
        currentStreak: Int,
        nowMillis: Long = System.currentTimeMillis(),
        playStoreInstalled: Boolean = true,
    ): SmartPromptType? {
        val firstOpenAtMillis = store.firstOpenAtMillis(nowMillis)
        val lastGlobalPromptAtMillis = store.lastGlobalPromptAtMillis()

        val prompt = SmartPromptType.entries.firstOrNull { type ->
            isEligible(
                type = type,
                nowMillis = nowMillis,
                firstOpenAtMillis = firstOpenAtMillis,
                lastGlobalPromptAtMillis = lastGlobalPromptAtMillis,
                record = store.record(type),
                totalTasbih = totalTasbih,
                currentStreak = currentStreak,
                playStoreInstalled = playStoreInstalled,
            )
        }

        if (prompt != null) store.markShown(prompt, nowMillis)
        return prompt
    }

    /** Records one "ليس الآن" attempt (also used for back press). */
    fun recordDismissal(type: SmartPromptType, nowMillis: Long = System.currentTimeMillis()) {
        store.markDismissed(type, nowMillis)
    }

    /** Permanently retires [type] (primary action or "عدم الإظهار مرة أخرى"). */
    fun retire(type: SmartPromptType, nowMillis: Long = System.currentTimeMillis()) {
        store.retire(type, nowMillis)
    }

    companion object {

        const val HOUR_MILLIS = 60L * 60L * 1000L
        const val DAY_MILLIS = 24L * HOUR_MILLIS

        /** 48-hour global cooldown between any two prompts. */
        const val GLOBAL_COOLDOWN_MILLIS = 48L * HOUR_MILLIS

        /** Maximum number of "not now" attempts per prompt. */
        const val MAX_ATTEMPTS = 3

        const val RATING_MIN_DAYS = 2
        const val RATING_MIN_TASBIH = 150
        const val SHARE_MIN_TASBIH = 500
        const val SHARE_MIN_STREAK_DAYS = 3
        const val SUPPORT_MIN_DAYS = 7

        /** Delay before a dismissed share prompt may be offered again. */
        const val SHARE_RETRY_MILLIS = 3L * DAY_MILLIS

        /** Delay before a dismissed support prompt may be offered again. */
        const val SUPPORT_RETRY_MILLIS = 4L * DAY_MILLIS

        /**
         * Delay before [type] may be offered again after a dismissal. The
         * rating prompt has no extra delay: the global 48-hour cooldown is its
         * retry gate.
         */
        fun retryDelayMillis(type: SmartPromptType): Long = when (type) {
            SmartPromptType.RATING -> GLOBAL_COOLDOWN_MILLIS
            SmartPromptType.SHARE -> SHARE_RETRY_MILLIS
            SmartPromptType.SUPPORT -> SUPPORT_RETRY_MILLIS
        }

        /**
         * Whether the milestone for [type] has been reached. This ignores the
         * cooldown/cap/retirement rules; see [isEligible] for the full check.
         */
        fun isTriggered(
            type: SmartPromptType,
            nowMillis: Long,
            firstOpenAtMillis: Long,
            totalTasbih: Int,
            currentStreak: Int,
        ): Boolean = when (type) {
            SmartPromptType.RATING ->
                hasElapsed(firstOpenAtMillis, nowMillis, RATING_MIN_DAYS * DAY_MILLIS) ||
                    totalTasbih >= RATING_MIN_TASBIH
            SmartPromptType.SHARE ->
                totalTasbih >= SHARE_MIN_TASBIH || currentStreak >= SHARE_MIN_STREAK_DAYS
            SmartPromptType.SUPPORT ->
                hasElapsed(firstOpenAtMillis, nowMillis, SUPPORT_MIN_DAYS * DAY_MILLIS)
        }

        /**
         * Full eligibility check: store availability, retired, attempt cap,
         * global cooldown, per-prompt retry delay and the trigger milestone.
         *
         * [playStoreInstalled] defaults to true so existing behaviour is
         * unchanged on Play devices; pass false on de-Googled devices to
         * suppress the rating prompt entirely.
         */
        fun isEligible(
            type: SmartPromptType,
            nowMillis: Long,
            firstOpenAtMillis: Long,
            lastGlobalPromptAtMillis: Long,
            record: SmartPromptRecord,
            totalTasbih: Int,
            currentStreak: Int,
            playStoreInstalled: Boolean = true,
        ): Boolean {
            if (type == SmartPromptType.RATING && !playStoreInstalled) return false
            if (record.retired) return false
            if (record.dismissCount >= MAX_ATTEMPTS) return false
            if (lastGlobalPromptAtMillis > 0L &&
                nowMillis - lastGlobalPromptAtMillis < GLOBAL_COOLDOWN_MILLIS
            ) {
                return false
            }
            if (record.lastShownAtMillis > 0L &&
                nowMillis - record.lastShownAtMillis < retryDelayMillis(type)
            ) {
                return false
            }
            return isTriggered(type, nowMillis, firstOpenAtMillis, totalTasbih, currentStreak)
        }

        private fun hasElapsed(fromMillis: Long, nowMillis: Long, durationMillis: Long): Boolean =
            fromMillis > 0L && nowMillis - fromMillis >= durationMillis
    }
}
