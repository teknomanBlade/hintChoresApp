package com.example.myapplication.domain.messages

import com.example.myapplication.core.messages.MessagesLocalDataSource
import com.example.myapplication.model.data.entities.ReminderMessage
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class MessagesRepository (private val local: MessagesLocalDataSource
) : IMessagesRepository {
    private val mutex = Mutex()

    override suspend fun getMessages(): List<ReminderMessage> =
        local.getMessages()

    override suspend fun getFavoriteMessage(): ReminderMessage? {
        val messages = local.getMessages()
        return messages.firstOrNull { it.isFavorite }
    }

    override suspend fun getSelectedMessage(): ReminderMessage? {
        local.getSelectedMessage().first()?.let {
            return ReminderMessage(System.currentTimeMillis(), it)
        }
        return null
    }

    override suspend fun addMessage(text: String) = mutex.withLock {
        val current = local.getMessages().toMutableList()
        current.add(ReminderMessage(System.currentTimeMillis(), text))
        local.saveMessages(current)
    }

    override suspend fun deleteMessage(id: Long) = mutex.withLock {
        val updated = local.getMessages().filterNot { it.id == id }
        local.saveMessages(updated)
    }

    override suspend fun deleteSelectedMessage() = mutex.withLock {
        local.deleteSelectedMessage()
    }

    override suspend fun updateMessage(id: Long) = mutex.withLock {
        val currentMessages = local.getMessages()
        val updatedList = currentMessages.map { message ->
            if (message.id == id) {
                message.copy(isFavorite = !message.isFavorite)
            } else {
                message
            }
        }
        local.saveMessages(updatedList)
    }

    override suspend fun updateMessageText(id: Long, newText: String) = mutex.withLock {
        val currentMessages = local.getMessages()
        val updatedList = currentMessages.map { message ->
            if (message.id == id) {
                message.copy(text = newText)
            } else {
                message
            }
        }
        local.saveMessages(updatedList)
    }

    override suspend fun saveSelectedMessage(text: String) {
        local.saveSelectedMessage(text)
    }

    override suspend fun saveSelectedSound(sound: String) {
        local.saveSelectedSound(sound)
    }

    override fun getSelectedSound() : Flow<String?> {
        return local.getSelectedSound()
    }
}