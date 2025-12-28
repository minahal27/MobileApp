package com.mymood.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mymood.reminder.ReminderScheduler
import com.mymood.settings.SettingsStore
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SettingsViewModel(
    private val store: SettingsStore
) : ViewModel() {

    val isDark: StateFlow<Boolean> =
        store.isDark.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), false)

    val reminderEnabled: StateFlow<Boolean> =
        store.reminderEnabled.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), true)

    fun setDark(enabled: Boolean) {
        viewModelScope.launch { store.setDark(enabled) }
    }

    fun setReminderEnabled(context: Context, enabled: Boolean) {
        viewModelScope.launch {
            store.setReminderEnabled(enabled)
            if (enabled) ReminderScheduler.scheduleDaily(context, hour = 21, minute = 0)
            else ReminderScheduler.cancel(context)
        }
    }
}
