package com.mymood.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mymood.data.local.MoodEntryEntity
import com.mymood.data.repo.MoodRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MoodViewModel(
    private val repo: MoodRepository
) : ViewModel() {

    val entries: StateFlow<List<MoodEntryEntity>> =
        repo.observeAll().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun add(mood: String, note: String, epochDay: Long) {
        viewModelScope.launch { repo.add(mood, note, epochDay) }
    }

    fun update(id: Long, mood: String, note: String, epochDay: Long) {
        viewModelScope.launch { repo.update(id, mood, note, epochDay) }
    }

    fun delete(id: Long) {
        viewModelScope.launch { repo.delete(id) }
    }
}
