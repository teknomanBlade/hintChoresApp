package com.example.myapplication.model.data.repository

import com.example.myapplication.domain.model.NotificationSound
import com.example.myapplication.domain.model.Recurrence
import com.example.myapplication.domain.model.ReminderDelay
import com.example.myapplication.model.data.ReminderPreferences
import com.example.myapplication.model.data.ReminderScheduler

class ReminderRepository(private val prefs : ReminderPreferences,
                         private val scheduler : ReminderScheduler) {

    fun saveDelay(minutes: Double) = prefs.saveDelay(minutes)

    fun getDelay(): Double = prefs.getDelay()

    fun scheduleReminder(message:String,imagePath: String? = null) {
        scheduler.scheduleReminder(message,imagePath)
    }
    fun scheduleReminder(message:String,imagePath: String? = null, reminderDelay: ReminderDelay){
        scheduler.scheduleReminder(message,imagePath,reminderDelay)
    }
    fun scheduleReminder(message:String,imagePath: String? = null, reminderDelay: ReminderDelay, sound: NotificationSound){
        scheduler.scheduleReminder(message,imagePath,reminderDelay,sound)
    }

    fun scheduleReminder(
        messageId: Long,
        message: String,
        imagePath: String?,
        delay: ReminderDelay,
        sound: NotificationSound,
        recurrence: Recurrence
    ) {
        scheduler.scheduleReminder(messageId, message, imagePath, delay, sound, recurrence)
    }

    fun cancelReminder(messageId: Long) {
        scheduler.cancelReminder(messageId)
    }
}