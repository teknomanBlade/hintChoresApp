package com.example.myapplication.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class ScheduledReminder(
    val id: Long,
    val message: String,
    val recurrence: String,
    val scheduledTime: Long,
    val imagePath: String? = null,
    val workId: String? = null,
    val isLegacyWorker: Boolean = false
)