package com.ahmedsamy.alzaker.reminder

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.ahmedsamy.alzaker.AlzakerApp
import kotlinx.coroutines.flow.first

/**
 * Lightweight safety net for the reminder chains: every 12 hours (see
 * [com.ahmedsamy.alzaker.AlzakerApp]) it re-schedules the enabled Zikr/Hikmah
 * alarms. If the OS killed the background process during deep sleep and the
 * self-rescheduling chain was dropped, this silently restarts it. Rescheduling
 * an already-pending alarm is idempotent (AlarmSchedulerImpl uses
 * FLAG_UPDATE_CURRENT).
 */
class ReminderWatchdogWorker(
    appContext: Context,
    params: WorkerParameters,
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        return try {
            val container = (applicationContext as AlzakerApp).container
            val settings = container.settingsRepository.settings.first()
            val scheduler = AlarmSchedulerImpl(applicationContext)
            if (settings.isTadhkirEnabled) {
                scheduler.scheduleNext(ReminderType.TADHKIR, settings.tadhkirIntervalMinutes)
            }
            if (settings.isHikmahEnabled) {
                scheduler.scheduleNext(ReminderType.HIKMAH, settings.hikmahIntervalMinutes)
            }
            Result.success()
        } catch (error: Throwable) {
            Result.retry()
        }
    }
}