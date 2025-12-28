package com.mymood.settings

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.settingsDataStore by preferencesDataStore(name = "settings_store")

class SettingsStore(private val context: Context) {

    private val KEY_DARK = booleanPreferencesKey("dark_theme")
    private val KEY_REMINDER = booleanPreferencesKey("reminder_enabled")

    val isDark: Flow<Boolean> = context.settingsDataStore.data.map { it[KEY_DARK] ?: false }
    val reminderEnabled: Flow<Boolean> = context.settingsDataStore.data.map { it[KEY_REMINDER] ?: true }

    suspend fun setDark(enabled: Boolean) {
        context.settingsDataStore.edit { it[KEY_DARK] = enabled }
    }

    suspend fun setReminderEnabled(enabled: Boolean) {
        context.settingsDataStore.edit { it[KEY_REMINDER] = enabled }
    }
}
