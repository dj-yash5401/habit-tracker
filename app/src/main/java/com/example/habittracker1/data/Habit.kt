package com.example.habittracker1.data

import java.time.LocalDate
import java.time.LocalTime

data class Habit(
    val id: String = "",
    val title: String = "",
    val description: String = "",
    val category: String = "",
    val frequency: HabitFrequency = HabitFrequency.DAILY,
    val reminderTime: LocalTime? = null,
    val isActive: Boolean = true,
    val createdAt: LocalDate = LocalDate.now(),
    val streak: Int = 0,
    val bestStreak: Int = 0
)

data class HabitCompletion(
    val habitId: String,
    val date: LocalDate,
    val completed: Boolean = false,
    val notes: String = ""
)

enum class HabitFrequency {
    DAILY, WEEKLY, MONTHLY
}

enum class HabitCategory {
    HEALTH, FITNESS, LEARNING, WORK, PERSONAL, OTHER
}
