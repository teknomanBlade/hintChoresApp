package com.example.myapplication.model.data

import android.content.Context
import androidx.work.Data
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import com.example.myapplication.domain.extensions.toMillis
import com.example.myapplication.domain.model.NotificationSound
import com.example.myapplication.domain.model.Recurrence
import com.example.myapplication.domain.model.ReminderDelay
import java.util.concurrent.TimeUnit

class ReminderScheduler(private val context: Context, private val prefs: ReminderPreferences) {

    fun scheduleReminder(message: String, imagePath: String?, reminderDelay: ReminderDelay,
                         sound: NotificationSound){
        val delayMillis = reminderDelay.toMillis()
        val data = workDataOf(
            ReminderWorker.KEY_MESSAGE to message,
            ReminderWorker.KEY_IMAGE_PATH to imagePath,
            ReminderWorker.KEY_CHANNEL_ID to sound.channelId
        )

        val request = OneTimeWorkRequestBuilder<ReminderWorker>()
            .setInitialDelay(delayMillis, TimeUnit.MILLISECONDS)
            .setInputData(data)
            .build()

        WorkManager.getInstance(context).enqueue(request)
    }
    fun scheduleReminder(message: String, imagePath: String?, reminderDelay: ReminderDelay){
        val delayMillis = reminderDelay.toMillis()

        val data = Data.Builder()
            .putString("imagePath", imagePath)
            .putString("message",message)
            .build()

        val request = OneTimeWorkRequestBuilder<ReminderWorker>()
            .setInitialDelay(delayMillis, TimeUnit.MILLISECONDS)
            .setInputData(data)
            .build()

        WorkManager.getInstance(context).enqueue(request)
    }
    fun scheduleReminder(message:String, imagePath: String? = null) {
        val minutes = prefs.getDelay()
        val delayMillis = (minutes * 60 * 1000).toLong()

        val data = Data.Builder()
            .putString("imagePath", imagePath)
            .putString("message",message)
            .build()

        val request = OneTimeWorkRequestBuilder<ReminderWorker>()
            .setInitialDelay(delayMillis, TimeUnit.MILLISECONDS)
            .setInputData(data)
            .build()

        WorkManager.getInstance(context).enqueue(request)
    }
    fun scheduleReminder(
        messageId: Long,
        message: String,
        imagePath: String?,
        delay: ReminderDelay,
        sound: NotificationSound,
        recurrence: Recurrence
    ) {

        val data = workDataOf(
            ReminderWorker.KEY_MESSAGE_ID to messageId,
            ReminderWorker.KEY_MESSAGE to message,
            ReminderWorker.KEY_IMAGE_PATH to imagePath,
            ReminderWorker.KEY_CHANNEL_ID to sound.channelId
        )

        val initialDelay = delay.toMillis()

        if (recurrence == Recurrence.None) {
            scheduleOneTime(initialDelay, data)
        } else {
            // "Sincronizamos" el tiempo seleccionado (delay) con la recurrencia
            // La primera ejecución será en 'initialDelay' y luego se repetirá cada 'interval'
            val interval = recurrence.toMillis()
            schedulePeriodic(interval, TimeUnit.MILLISECONDS, data, messageId, initialDelay)
        }
    }

    private fun scheduleOneTime(delayMillis: Long, data: Data) {
        val request = OneTimeWorkRequestBuilder<ReminderWorker>()
            .setInitialDelay(delayMillis, TimeUnit.MILLISECONDS)
            .setInputData(data)
            .build()

        WorkManager.getInstance(context).enqueue(request)
    }

    private fun schedulePeriodic(
        repeat: Long,
        unit: TimeUnit,
        data: Data,
        messageId: Long,
        initialDelayMillis: Long
    ) {
        val request = PeriodicWorkRequestBuilder<ReminderWorker>(repeat, unit)
            .setInitialDelay(initialDelayMillis, TimeUnit.MILLISECONDS)
            .setInputData(data)
            .build()

        // 🔑 Unique work evita duplicados
        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            "reminder_$messageId",
            ExistingPeriodicWorkPolicy.UPDATE,
            request
        )
    }
    fun cancelReminder(messageId: Long) {
        WorkManager.getInstance(context).cancelUniqueWork("reminder_$messageId")
    }
}