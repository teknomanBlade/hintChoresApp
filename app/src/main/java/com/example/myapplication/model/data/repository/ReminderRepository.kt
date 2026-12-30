package com.example.myapplication.model.data.repository

import com.example.myapplication.core.data.ReminderLocalDataSource
import com.example.myapplication.domain.extensions.toMillis
import com.example.myapplication.domain.model.NotificationSound
import com.example.myapplication.domain.model.Recurrence
import com.example.myapplication.domain.model.ReminderDelay
import com.example.myapplication.domain.model.ScheduledReminder
import com.example.myapplication.model.data.ReminderPreferences
import com.example.myapplication.model.data.ReminderScheduler
import kotlinx.coroutines.flow.Flow

class ReminderRepository(private val prefs : ReminderPreferences,
                         private val scheduler : ReminderScheduler,
                         private val localDataSource: ReminderLocalDataSource) {

    fun saveDelay(minutes: Double) = prefs.saveDelay(minutes)

    fun getDelay(): Double = prefs.getDelay()

    fun getScheduledReminders(): Flow<List<ScheduledReminder>> = localDataSource.getRemindersFlow()

    fun scheduleReminder(message:String,imagePath: String? = null) {
        scheduler.scheduleReminder(message,imagePath)
    }
    fun scheduleReminder(message:String,imagePath: String? = null, reminderDelay: ReminderDelay){
        scheduler.scheduleReminder(message,imagePath,reminderDelay)
    }
    fun scheduleReminder(message:String,imagePath: String? = null, reminderDelay: ReminderDelay, sound: NotificationSound){
        scheduler.scheduleReminder(message,imagePath,reminderDelay,sound)
    }

    suspend fun scheduleReminder(
        messageId: Long,
        message: String,
        imagePath: String?,
        delay: ReminderDelay,
        sound: NotificationSound,
        recurrence: Recurrence
    ) {
        val scheduledTime = System.currentTimeMillis() + delay.toMillis()
        val recurrenceLabel = when(recurrence) {
            Recurrence.None -> "Ninguna"
            Recurrence.Daily -> "Diaria"
            Recurrence.Weekly -> "Semanal"
            Recurrence.Monthly -> "Mensual"
        }

        localDataSource.saveReminder(
            ScheduledReminder(messageId, message, recurrenceLabel, scheduledTime, imagePath)
        )

        scheduler.scheduleReminder(messageId, message, imagePath, delay, sound, recurrence)
    }

    suspend fun cancelReminder(messageId: Long) {
        localDataSource.removeReminder(messageId)
        scheduler.cancelReminder(messageId)
    }
}