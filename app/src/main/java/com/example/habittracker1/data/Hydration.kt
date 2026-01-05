package com.example.habittracker1.data

import java.time.LocalDate
import java.time.LocalDateTime

data class HydrationEntry(
    val id: String = "",
    val date: LocalDate = LocalDate.now(),
    val time: LocalDateTime = LocalDateTime.now(),
    val amount: Int = 0, // in ml
    val type: HydrationType = HydrationType.WATER
)

data class HydrationGoal(
    val dailyGoal: Int = 2000, // in ml
    val reminderInterval: Int = 60, // in minutes
    val isEnabled: Boolean = true,
    val startTime: String = "08:00",
    val endTime: String = "22:00"
)

enum class HydrationType(val displayName: String) {
    WATER("Water"),
    TEA("Tea"),
    COFFEE("Coffee"),
    JUICE("Juice"),
    OTHER("Other")
}
