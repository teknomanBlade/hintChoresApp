package com.example.myapplication.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.domain.model.ScheduledReminder
import com.example.myapplication.model.data.repository.ReminderRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class HistoryViewModel(
    private val repository: ReminderRepository
) : ViewModel() {

    val reminders: StateFlow<List<ScheduledReminder>> = repository.getScheduledReminders()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun cancelReminder(id: Long) {
        viewModelScope.launch {
            repository.cancelReminder(id)
        }
    }

    fun cancelReminder(reminder: ScheduledReminder) {
        viewModelScope.launch {
            repository.cancelReminder(reminder)
        }
    }
}