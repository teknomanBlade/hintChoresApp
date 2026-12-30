package com.example.myapplication.domain.usecase

import com.example.myapplication.domain.model.NotificationSound
import com.example.myapplication.domain.model.Recurrence
import com.example.myapplication.domain.model.ReminderDelay
import com.example.myapplication.model.data.repository.ReminderRepository

class CreateReminderWithSFXUseCase(private val repository: ReminderRepository) {
    suspend operator fun invoke(
        messageId: Long,
        message: String,
        imagePath: String? = null,
        reminderDelay: ReminderDelay,
        sound: NotificationSound,
        recurrence: Recurrence
    ) {
        repository.scheduleReminder(messageId, message, imagePath, reminderDelay, sound, recurrence)
    }
}