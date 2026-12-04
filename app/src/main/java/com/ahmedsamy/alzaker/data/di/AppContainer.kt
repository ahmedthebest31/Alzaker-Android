package com.ahmedsamy.alzaker.data.di

import android.content.Context
import com.ahmedsamy.alzaker.data.local.LocalDhikrDataSource
import com.ahmedsamy.alzaker.data.local.SharedPreferencesSmartPromptStore
import com.ahmedsamy.alzaker.data.local.SharedPreferencesTasbihStore
import com.ahmedsamy.alzaker.data.local.SharedPreferencesZikrStatsStore
import com.ahmedsamy.alzaker.data.local.SmartPromptStore
import com.ahmedsamy.alzaker.data.local.TasbihStore
import com.ahmedsamy.alzaker.data.local.ZikrStatsStore
import com.ahmedsamy.alzaker.data.local.alzakerDataStore
import com.ahmedsamy.alzaker.data.repository.DhikrRepository
import com.ahmedsamy.alzaker.data.repository.DhikrRepositoryImpl
import com.ahmedsamy.alzaker.data.repository.FavoritesRepository
import com.ahmedsamy.alzaker.data.repository.FavoritesRepositoryImpl
import com.ahmedsamy.alzaker.data.repository.SettingsRepository
import com.ahmedsamy.alzaker.data.repository.SettingsRepositoryImpl
import com.ahmedsamy.alzaker.reminder.AlarmScheduler
import com.ahmedsamy.alzaker.reminder.AlarmSchedulerImpl

/**
 * Manual dependency container (no DI framework, keeping the build offline-safe).
 * A single instance is held by the Application class.
 */
class AppContainer(context: Context) {

    private val appContext = context.applicationContext
    private val dataSource = LocalDhikrDataSource(appContext)

    val settingsRepository: SettingsRepository by lazy {
        SettingsRepositoryImpl(appContext.alzakerDataStore)
    }

    val favoritesRepository: FavoritesRepository by lazy {
        FavoritesRepositoryImpl(appContext.alzakerDataStore)
    }

    val dhikrRepository: DhikrRepository by lazy {
        DhikrRepositoryImpl(
            dhikrList = dataSource.loadDhikrList(),
            audioDropTexts = dataSource.loadAudioDropTexts(),
        )
    }

    val alarmScheduler: AlarmScheduler by lazy {
        AlarmSchedulerImpl(appContext)
    }

    val tasbihStore: TasbihStore by lazy {
        SharedPreferencesTasbihStore(appContext)
    }

    val zikrStatsStore: ZikrStatsStore by lazy {
        SharedPreferencesZikrStatsStore(appContext)
    }

    val smartPromptStore: SmartPromptStore by lazy {
        SharedPreferencesSmartPromptStore(appContext)
    }
}
