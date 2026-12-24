package com.alaatech.days90

data class Habit(
    val id: Int,
    var name: String,
    var completed: Boolean = false,
    var reminderEnabled: Boolean = false,
    var reminderHour: Int = 20,
    var reminderMinute: Int = 0,
    var reminderDays: Set<Int> = setOf(1, 2, 3, 4, 5, 6, 7)
)
