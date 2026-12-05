package com.ahmedsamy.alzaker.data.repository

import com.ahmedsamy.alzaker.data.local.AppSettings
import kotlinx.coroutines.flow.Flow

/**
 * Persists and exposes all user settings as a single AppSettings snapshot.
 */
interface SettingsRepository {

    val settings: Flow<AppSettings>

    /** Marks the onboarding wizard as completed (legacy 'hasLaunched' key). */
    suspend fun setHasLaunched(value: Boolean)

    suspend fun setThemeName(name: String)

    suspend fun setFontSizeMultiplier(multiplier: Float)

    suspend fun setHapticsEnabled(enabled: Boolean)

    /** Enables the soft bead click played on every valid tasbih increment. */
    suspend fun setTasbihClickSoundEnabled(enabled: Boolean)

    suspend fun setAudioVolume(volume: Float)

    /** Routes Zikr reminder audio over the media stream instead of notification audio. */
    suspend fun setPlayReminderViaMediaStream(enabled: Boolean)

    suspend fun setIsTadhkirEnabled(enabled: Boolean)

    suspend fun setTadhkirIntervalMinutes(minutes: Int)

    suspend fun setIsHikmahEnabled(enabled: Boolean)

    suspend fun setHikmahIntervalMinutes(minutes: Int)

    suspend fun setQuietHoursEnabled(enabled: Boolean)

    suspend fun setQuietStart(hhmm: String)

    suspend fun setQuietEnd(hhmm: String)
}
