package com.ahmedsamy.alzaker.util

import com.ahmedsamy.alzaker.data.local.SmartPromptRecord
import com.ahmedsamy.alzaker.data.local.SmartPromptStore
import com.ahmedsamy.alzaker.data.local.SmartPromptType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SmartPromptManagerTest {

    private val hour = SmartPromptManager.HOUR_MILLIS
    private val day = SmartPromptManager.DAY_MILLIS
    private val base = 1_000_000L

    @Test
    fun firstOpenIsStampedOnce() {
        val store = FakeSmartPromptStore()

        val first = store.firstOpenAtMillis(nowMillis = 10 * day)
        val second = store.firstOpenAtMillis(nowMillis = 40 * day)

        assertEquals(10 * day, first)
        assertEquals(10 * day, second)
    }

    @Test
    fun nothingIsShownOnFirstLaunch() {
        val store = FakeSmartPromptStore()
        val manager = SmartPromptManager(store)

        assertNull(manager.evaluate(totalTasbih = 0, currentStreak = 0, nowMillis = 5 * day))
    }

    @Test
    fun ratingTriggersAfterTwoDays() {
        val manager = managerAt(base)

        assertNull(manager.evaluate(totalTasbih = 0, currentStreak = 0, nowMillis = base + 2 * day - hour))
        assertEquals(
            SmartPromptType.RATING,
            manager.evaluate(totalTasbih = 0, currentStreak = 0, nowMillis = base + 2 * day),
        )
    }

    @Test
    fun ratingTriggersAt150TasbihBeforeTwoDays() {
        val manager = managerAt(base)

        assertNull(manager.evaluate(totalTasbih = 149, currentStreak = 0, nowMillis = base + hour))
        assertEquals(
            SmartPromptType.RATING,
            manager.evaluate(totalTasbih = 150, currentStreak = 0, nowMillis = base + hour),
        )
    }

    @Test
    fun shareTriggersAt500Tasbih() {
        val manager = managerAt(base)

        // The rating prompt outranks sharing, so retire it first.
        assertEquals(
            SmartPromptType.RATING,
            manager.evaluate(totalTasbih = 500, currentStreak = 0, nowMillis = base + hour),
        )
        manager.retire(SmartPromptType.RATING, nowMillis = base + hour)

        assertNull(manager.evaluate(totalTasbih = 499, currentStreak = 0, nowMillis = base + 49 * hour))
        assertEquals(
            SmartPromptType.SHARE,
            manager.evaluate(totalTasbih = 500, currentStreak = 0, nowMillis = base + 50 * hour),
        )
    }

    @Test
    fun shareTriggersOnThreeDayStreak() {
        assertTrue(
            SmartPromptManager.isTriggered(
                type = SmartPromptType.SHARE,
                nowMillis = 2 * day,
                firstOpenAtMillis = 0L,
                totalTasbih = 0,
                currentStreak = 3,
            ),
        )
        assertFalse(
            SmartPromptManager.isTriggered(
                type = SmartPromptType.SHARE,
                nowMillis = 2 * day,
                firstOpenAtMillis = 0L,
                totalTasbih = 0,
                currentStreak = 2,
            ),
        )
    }

    @Test
    fun supportTriggersAfterSevenDays() {
        val manager = managerAt(base)

        assertEquals(
            SmartPromptType.RATING,
            manager.evaluate(totalTasbih = 0, currentStreak = 0, nowMillis = base + 2 * day),
        )
        manager.retire(SmartPromptType.RATING, nowMillis = base + 2 * day)

        assertNull(manager.evaluate(totalTasbih = 0, currentStreak = 0, nowMillis = base + 7 * day - hour))
        assertEquals(
            SmartPromptType.SUPPORT,
            manager.evaluate(totalTasbih = 0, currentStreak = 0, nowMillis = base + 7 * day),
        )
    }

    @Test
    fun globalCooldownBlocksEveryPromptFor48Hours() {
        val manager = managerAt(base)

        assertEquals(
            SmartPromptType.RATING,
            manager.evaluate(totalTasbih = 500, currentStreak = 3, nowMillis = base + 2 * day),
        )
        assertNull(manager.evaluate(totalTasbih = 500, currentStreak = 3, nowMillis = base + 2 * day + 47 * hour))
        assertEquals(
            SmartPromptType.RATING,
            manager.evaluate(totalTasbih = 500, currentStreak = 3, nowMillis = base + 2 * day + 48 * hour),
        )
    }

    @Test
    fun dismissalIsCappedAtThreeAttempts() {
        val store = FakeSmartPromptStore().apply { firstOpen = base }
        val manager = SmartPromptManager(store)

        repeat(SmartPromptManager.MAX_ATTEMPTS) { attempt ->
            val now = base + 2 * day + attempt * 48 * hour
            assertEquals(
                SmartPromptType.RATING,
                manager.evaluate(totalTasbih = 0, currentStreak = 0, nowMillis = now),
            )
            manager.recordDismissal(SmartPromptType.RATING, nowMillis = now)
        }

        val exhaustedAt = base + 2 * day + SmartPromptManager.MAX_ATTEMPTS * 48 * hour
        assertEquals(SmartPromptManager.MAX_ATTEMPTS, store.record(SmartPromptType.RATING).dismissCount)
        assertFalse(
            SmartPromptManager.isEligible(
                type = SmartPromptType.RATING,
                nowMillis = exhaustedAt,
                firstOpenAtMillis = base,
                lastGlobalPromptAtMillis = store.lastGlobalPromptAtMillis(),
                record = store.record(SmartPromptType.RATING),
                totalTasbih = 0,
                currentStreak = 0,
            ),
        )
    }

    @Test
    fun retiredPromptNeverReturns() {
        val store = FakeSmartPromptStore().apply { firstOpen = base }
        val manager = SmartPromptManager(store)

        assertEquals(
            SmartPromptType.RATING,
            manager.evaluate(totalTasbih = 0, currentStreak = 0, nowMillis = base + 2 * day),
        )
        manager.retire(SmartPromptType.RATING, nowMillis = base + 2 * day)

        assertTrue(store.record(SmartPromptType.RATING).retired)
        assertNotEquals(
            SmartPromptType.RATING,
            manager.evaluate(totalTasbih = 10_000, currentStreak = 100, nowMillis = base + 400 * day),
        )
    }

    @Test
    fun backPressDismissalCountsAsAttempt() {
        val store = FakeSmartPromptStore().apply { firstOpen = base }
        val manager = SmartPromptManager(store)

        manager.evaluate(totalTasbih = 0, currentStreak = 0, nowMillis = base + 2 * day)
        // Back press is routed to the same callback as "ليس الآن".
        manager.recordDismissal(SmartPromptType.RATING, nowMillis = base + 2 * day)

        assertEquals(1, store.record(SmartPromptType.RATING).dismissCount)
    }

    @Test
    fun shareRetriesAfterThreeDays() {
        val shownAt = 10 * day
        val record = SmartPromptRecord(dismissCount = 1, lastShownAtMillis = shownAt)

        assertFalse(
            SmartPromptManager.isEligible(
                type = SmartPromptType.SHARE,
                nowMillis = shownAt + 3 * day - hour,
                firstOpenAtMillis = 0L,
                lastGlobalPromptAtMillis = shownAt,
                record = record,
                totalTasbih = 500,
                currentStreak = 0,
            ),
        )
        assertTrue(
            SmartPromptManager.isEligible(
                type = SmartPromptType.SHARE,
                nowMillis = shownAt + 3 * day,
                firstOpenAtMillis = 0L,
                lastGlobalPromptAtMillis = shownAt,
                record = record,
                totalTasbih = 500,
                currentStreak = 0,
            ),
        )
    }

    @Test
    fun supportRetriesAfterFourDays() {
        val shownAt = 20 * day
        val record = SmartPromptRecord(dismissCount = 1, lastShownAtMillis = shownAt)

        assertFalse(
            SmartPromptManager.isEligible(
                type = SmartPromptType.SUPPORT,
                nowMillis = shownAt + 4 * day - hour,
                firstOpenAtMillis = shownAt - 10 * day,
                lastGlobalPromptAtMillis = shownAt,
                record = record,
                totalTasbih = 0,
                currentStreak = 0,
            ),
        )
        assertTrue(
            SmartPromptManager.isEligible(
                type = SmartPromptType.SUPPORT,
                nowMillis = shownAt + 4 * day,
                firstOpenAtMillis = shownAt - 10 * day,
                lastGlobalPromptAtMillis = shownAt,
                record = record,
                totalTasbih = 0,
                currentStreak = 0,
            ),
        )
    }

    @Test
    fun threeAttemptsExhaustPromptEvenPastRetryDelay() {
        val now = 99 * day
        val record = SmartPromptRecord(dismissCount = 3, lastShownAtMillis = 1 * day)

        assertFalse(
            SmartPromptManager.isEligible(
                type = SmartPromptType.SUPPORT,
                nowMillis = now,
                firstOpenAtMillis = now - 8 * day,
                lastGlobalPromptAtMillis = now - 5 * day,
                record = record,
                totalTasbih = 0,
                currentStreak = 0,
            ),
        )
    }

    @Test
    fun retiredRecordIsNeverEligible() {
        val now = 999 * day
        val record = SmartPromptRecord(retired = true, lastShownAtMillis = 1 * day)

        assertFalse(
            SmartPromptManager.isEligible(
                type = SmartPromptType.RATING,
                nowMillis = now,
                firstOpenAtMillis = now - 30 * day,
                lastGlobalPromptAtMillis = now - 10 * day,
                record = record,
                totalTasbih = 10_000,
                currentStreak = 100,
            ),
        )
    }

    @Test
    fun backwardsClockDoesNotTriggerDayBasedPrompts() {
        val store = FakeSmartPromptStore().apply { firstOpen = base }
        val manager = SmartPromptManager(store)

        assertNull(manager.evaluate(totalTasbih = 0, currentStreak = 0, nowMillis = base - 3 * day))
    }

    @Test
    fun alreadyShownPromptStartsGlobalCooldownEvenWithoutDismissal() {
        val store = FakeSmartPromptStore().apply { firstOpen = base }
        val manager = SmartPromptManager(store)

        manager.evaluate(totalTasbih = 0, currentStreak = 0, nowMillis = base + 2 * day)

        assertEquals(base + 2 * day, store.lastGlobalPromptAtMillis())
        assertNull(manager.evaluate(totalTasbih = 0, currentStreak = 0, nowMillis = base + 2 * day + hour))
    }

    @Test
    fun ratingIsSuppressedWithoutPlayStore() {
        val store = FakeSmartPromptStore().apply { firstOpen = base }
        val manager = SmartPromptManager(store)

        assertNull(
            manager.evaluate(
                totalTasbih = 0,
                currentStreak = 0,
                nowMillis = base + 2 * day,
                playStoreInstalled = false,
            ),
        )
        // Suppressed prompts must not start the global cooldown.
        assertEquals(0L, store.lastGlobalPromptAtMillis())
    }

    @Test
    fun ratingIsSuppressedWithoutPlayStoreAtTasbihMilestone() {
        val manager = managerAt(base)

        assertNull(
            manager.evaluate(
                totalTasbih = SmartPromptManager.RATING_MIN_TASBIH,
                currentStreak = 0,
                nowMillis = base + hour,
                playStoreInstalled = false,
            ),
        )
    }

    @Test
    fun shareIsStillOfferedWithoutPlayStore() {
        val manager = managerAt(base)

        assertEquals(
            SmartPromptType.SHARE,
            manager.evaluate(
                totalTasbih = SmartPromptManager.SHARE_MIN_TASBIH,
                currentStreak = 0,
                nowMillis = base + hour,
                playStoreInstalled = false,
            ),
        )
    }

    @Test
    fun ratingEligibilityDependsOnPlayStore() {
        val now = base + 2 * day
        val record = SmartPromptRecord()

        assertFalse(
            SmartPromptManager.isEligible(
                type = SmartPromptType.RATING,
                nowMillis = now,
                firstOpenAtMillis = base,
                lastGlobalPromptAtMillis = 0L,
                record = record,
                totalTasbih = 0,
                currentStreak = 0,
                playStoreInstalled = false,
            ),
        )
        assertTrue(
            SmartPromptManager.isEligible(
                type = SmartPromptType.RATING,
                nowMillis = now,
                firstOpenAtMillis = base,
                lastGlobalPromptAtMillis = 0L,
                record = record,
                totalTasbih = 0,
                currentStreak = 0,
                playStoreInstalled = true,
            ),
        )
    }

    private fun managerAt(firstOpenAt: Long): SmartPromptManager =
        SmartPromptManager(FakeSmartPromptStore().apply { firstOpen = firstOpenAt })

    private class FakeSmartPromptStore : SmartPromptStore {

        var firstOpen: Long = 0L
        var lastGlobal: Long = 0L
        private val records = mutableMapOf<SmartPromptType, SmartPromptRecord>()

        override fun firstOpenAtMillis(nowMillis: Long): Long {
            if (firstOpen == 0L) firstOpen = nowMillis
            return firstOpen
        }

        override fun lastGlobalPromptAtMillis(): Long = lastGlobal

        override fun record(type: SmartPromptType): SmartPromptRecord =
            records[type] ?: SmartPromptRecord()

        override fun markShown(type: SmartPromptType, nowMillis: Long) {
            lastGlobal = nowMillis
            records[type] = record(type).copy(lastShownAtMillis = nowMillis)
        }

        override fun markDismissed(type: SmartPromptType, nowMillis: Long) {
            val current = record(type)
            records[type] = current.copy(
                dismissCount = current.dismissCount + 1,
                lastShownAtMillis = nowMillis,
            )
        }

        override fun retire(type: SmartPromptType, nowMillis: Long) {
            records[type] = record(type).copy(
                retired = true,
                lastShownAtMillis = nowMillis,
            )
        }
    }
}
