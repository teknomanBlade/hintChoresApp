package com.example.myapplication.domain.model

sealed class Recurrence {
    object None : Recurrence()
    object Daily : Recurrence()
    object Weekly : Recurrence()
    object Monthly : Recurrence()
}