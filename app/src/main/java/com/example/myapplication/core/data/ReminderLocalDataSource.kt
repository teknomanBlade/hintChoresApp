package com.example.myapplication.core.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.myapplication.domain.model.ScheduledReminder
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

private val Context.dataStore by preferencesDataStore("reminders_store")

class ReminderLocalDataSource(private val context: Context) {

    private val key = stringPreferencesKey("scheduled_reminders_json")

    suspend fun getReminders(): List<ScheduledReminder> {
        val prefs = context.dataStore.data.first()
        val json = prefs[key] ?: return emptyList()
        return try {
            Json.decodeFromString(json)
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun getRemindersFlow(): Flow<List<ScheduledReminder>> = context.dataStore.data.map { prefs ->
        val json = prefs[key] ?: return@map emptyList<ScheduledReminder>()
        try {
            Json.decodeFromString<List<ScheduledReminder>>(json)
        } catch (e: Exception) {
            emptyList()
        }
    }

    suspend fun saveReminder(reminder: ScheduledReminder) {
        val current = getReminders().toMutableList()
        // Remove if exists to update
        current.removeAll { it.id == reminder.id }
        current.add(reminder)
        context.dataStore.edit { prefs ->
            prefs[key] = Json.encodeToString(current)
        }
    }

    suspend fun removeReminder(id: Long) {
        val current = getReminders().toMutableList()
        if (current.removeAll { it.id == id }) {
            context.dataStore.edit { prefs ->
                prefs[key] = Json.encodeToString(current)
            }
        }
    }
}