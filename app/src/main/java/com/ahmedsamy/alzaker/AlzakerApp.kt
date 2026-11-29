package com.ahmedsamy.alzaker

import android.app.Application
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.ahmedsamy.alzaker.data.di.AppContainer
import com.ahmedsamy.alzaker.reminder.NotificationChannels
import com.ahmedsamy.alzaker.reminder.ReminderWatchdogWorker
import java.util.concurrent.TimeUnit

/**
 * Application entry point. Holds the single [AppContainer] instance shared by
 * the UI, broadcast receivers and the background audio service, creates the
 * notification channels once at startup, and registers a periodic WorkManager
 * watchdog that re-arms the reminder chains if the OS killed them.
 */
class AlzakerApp : Application() {

    val container: AppContainer by lazy { AppContainer(this) }

    override fun onCreate() {
        super.onCreate()
        NotificationChannels.create(this)
        val watchdog = PeriodicWorkRequestBuilder<ReminderWatchdogWorker>(12, TimeUnit.HOURS).build()
        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
            WATCHDOG_WORK_NAME,
            ExistingPeriodicWorkPolicy.KEEP,
            watchdog,
        )
    }

    companion object {
        const val WATCHDOG_WORK_NAME = "alzaker_reminder_watchdog"
    }
}
