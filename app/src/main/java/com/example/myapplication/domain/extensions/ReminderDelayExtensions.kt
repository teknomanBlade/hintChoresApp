package com.example.myapplication.domain.extensions

import com.example.myapplication.domain.model.ReminderDelay
import com.example.myapplication.domain.model.TimeUnitType

fun ReminderDelay.toMillis(): Long {
    val minutes = when (unit) {
        TimeUnitType.MINUTES -> amount
        TimeUnitType.HOURS -> amount * 60
        TimeUnitType.DAYS -> amount * 60 * 24
        TimeUnitType.MONTHS -> amount * 60 * 24 * 30 // simplificación OK
    }

    return (minutes * 60_000).toLong()
}