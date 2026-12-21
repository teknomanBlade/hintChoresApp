package com.example.myapplication.domain.usecase

import com.example.myapplication.domain.messages.IMessagesRepository

class UpdateMessageUseCase(private val repo: IMessagesRepository) {
    suspend fun toggleFavorite(id: Long) = repo.updateMessage(id)
    suspend fun updateText(id: Long, newText: String) = repo.updateMessageText(id, newText)
}