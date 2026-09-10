package com.example.myapplication.model.data

import android.content.Context
import androidx.core.content.edit

class ReminderPreferences(private val context: Context) {

    private val prefs =
        context.getSharedPreferences("reminder_prefs", Context.MODE_PRIVATE)

    fun saveDelay(minutes: Double) {
        prefs.edit { putFloat("delay_minutes", minutes.toFloat()) }
    }

    fun getDelay(): Double {
        val value = prefs.all["delay_minutes"]
        return when (value) {
            is Float -> value.toDouble()
            is Int -> value.toDouble()
            is Long -> value.toDouble()
            is Double -> value
            else -> 60.0
        }
    }
}