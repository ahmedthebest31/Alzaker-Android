package com.ahmedsamy.alzaker.data.repository

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.emptyPreferences
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * In-memory [DataStore] so the repository's key mapping and persistence can be
 * verified on the JVM without Android's DataStore file plumbing.
 */
private class InMemoryPreferencesDataStore : DataStore<Preferences> {
    val state = MutableStateFlow<Preferences>(emptyPreferences())

    override val data: Flow<Preferences> = state

    override suspend fun updateData(transform: suspend (t: Preferences) -> Preferences): Preferences {
        val updated = transform(state.value)
        state.value = updated
        return updated
    }
}

class SettingsRepositoryImplTest {

    @Test
    fun tasbihClickSoundIsEnabledByDefault() = runBlocking {
        val repository = SettingsRepositoryImpl(InMemoryPreferencesDataStore())
        assertTrue(repository.settings.first().tasbihClickSoundEnabled)
    }

    @Test
    fun tasbihClickSoundSettingPersistsUnderStableKey() = runBlocking {
        val dataStore = InMemoryPreferencesDataStore()
        val repository = SettingsRepositoryImpl(dataStore)

        repository.setTasbihClickSoundEnabled(false)

        assertFalse(repository.settings.first().tasbihClickSoundEnabled)
        assertFalse(
            dataStore.state.value[booleanPreferencesKey("tasbih_click_sound_enabled")] ?: true,
        )

        // A fresh repository over the same backing store reads the persisted value.
        assertFalse(SettingsRepositoryImpl(dataStore).settings.first().tasbihClickSoundEnabled)
    }
}
