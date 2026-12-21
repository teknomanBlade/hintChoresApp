package com.example.myapplication.domain.messages

import com.example.myapplication.model.data.entities.ReminderMessage
import kotlinx.coroutines.flow.Flow

interface IMessagesRepository {
    suspend fun getMessages(): List<ReminderMessage>
    suspend fun getFavoriteMessage(): ReminderMessage?
    suspend fun getSelectedMessage(): ReminderMessage?
    suspend fun addMessage(text: String)
    suspend fun deleteMessage(id: Long)
    suspend fun deleteSelectedMessage()
    suspend fun updateMessage(id: Long)
    suspend fun updateMessageText(id: Long, newText: String)
    suspend fun saveSelectedMessage(text: String)
    suspend fun saveSelectedSound(sound: String)
    fun getSelectedSound(): Flow<String?>
}