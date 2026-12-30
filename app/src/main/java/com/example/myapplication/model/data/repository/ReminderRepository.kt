package com.example.myapplication.model.data.repository

import androidx.work.WorkInfo
import com.example.myapplication.core.data.ReminderLocalDataSource
import com.example.myapplication.domain.extensions.toMillis
import com.example.myapplication.domain.model.NotificationSound
import com.example.myapplication.domain.model.Recurrence
import com.example.myapplication.domain.model.ReminderDelay
import com.example.myapplication.domain.model.ScheduledReminder
import com.example.myapplication.model.data.ReminderPreferences
import com.example.myapplication.model.data.ReminderScheduler
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.withContext
import java.util.concurrent.TimeUnit

class ReminderRepository(private val prefs : ReminderPreferences,
                         private val scheduler : ReminderScheduler,
                         private val localDataSource: ReminderLocalDataSource) {

    fun saveDelay(minutes: Double) = prefs.saveDelay(minutes)

    fun getDelay(): Double = prefs.getDelay()

    fun getScheduledReminders(): Flow<List<ScheduledReminder>> = combine(
        localDataSource.getRemindersFlow(),
        scheduler.getActivePeriodicWorkInfosFlow()
    ) { savedReminders, activePeriodicWorkers ->
        val knownWorkIds = withContext(Dispatchers.IO) {
            buildSet {
                savedReminders.forEach { reminder ->
                    if (reminder.workId != null) {
                        add(reminder.workId)
                    } else if (reminder.recurrence != "Ninguna") {
                        addAll(scheduler.getWorkIdsForUniqueWork(reminder.id))
                    }
                }
            }
        }
        val knownIdTags = savedReminders.map { ReminderScheduler.uniqueIdTag(it.id) }.toSet()

        val legacyReminders = activePeriodicWorkers
            .filter { workInfo ->
                workInfo.id.toString() !in knownWorkIds &&
                    workInfo.tags.none { it in knownIdTags }
            }
            .map { workInfo -> workInfo.toLegacyScheduledReminder() }

        savedReminders + legacyReminders
    }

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

        val workId = scheduler.scheduleReminder(messageId, message, imagePath, delay, sound, recurrence)

        localDataSource.saveReminder(
            ScheduledReminder(
                id = messageId,
                message = message,
                recurrence = recurrenceLabel,
                scheduledTime = scheduledTime,
                imagePath = imagePath,
                workId = workId
            )
        )
    }

    suspend fun cancelReminder(messageId: Long) {
        localDataSource.removeReminder(messageId)
        scheduler.cancelReminder(messageId)
    }

    suspend fun cancelReminder(reminder: ScheduledReminder) {
        if (reminder.isLegacyWorker && reminder.workId != null) {
            scheduler.cancelWorkById(reminder.workId)
        } else {
            localDataSource.removeReminder(reminder.id)
            scheduler.cancelReminder(reminder.id)
            reminder.workId?.let { scheduler.cancelWorkById(it) }
        }
    }

    private fun WorkInfo.toLegacyScheduledReminder(): ScheduledReminder {
        val nextTime = if (nextScheduleTimeMillis in 1 until Long.MAX_VALUE) {
            nextScheduleTimeMillis
        } else {
            0L
        }
        return ScheduledReminder(
            id = id.mostSignificantBits,
            message = "Tarea recurrente programada",
            recurrence = formatRepeatInterval(periodicityInfo?.repeatIntervalMillis),
            scheduledTime = nextTime,
            workId = id.toString(),
            isLegacyWorker = true
        )
    }

    private fun formatRepeatInterval(intervalMillis: Long?): String {
        if (intervalMillis == null || intervalMillis <= 0L) return "Recurrente"
        return when (intervalMillis) {
            Recurrence.Daily.toMillis() -> "Diaria"
            Recurrence.Weekly.toMillis() -> "Semanal"
            Recurrence.Monthly.toMillis() -> "Mensual"
            else -> {
                val days = TimeUnit.MILLISECONDS.toDays(intervalMillis)
                val hours = TimeUnit.MILLISECONDS.toHours(intervalMillis)
                val minutes = TimeUnit.MILLISECONDS.toMinutes(intervalMillis)
                when {
                    days >= 1 -> if (days == 1L) "Cada 1 día" else "Cada $days días"
                    hours >= 1 -> if (hours == 1L) "Cada 1 hora" else "Cada $hours horas"
                    else -> if (minutes == 1L) "Cada 1 minuto" else "Cada $minutes minutos"
                }
            }
        }
    }
}