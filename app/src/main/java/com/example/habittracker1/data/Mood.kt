package com.example.habittracker1.data

import java.time.LocalDate
import java.time.LocalDateTime

data class MoodEntry(
    val id: String = "",
    val date: LocalDate = LocalDate.now(),
    val time: LocalDateTime = LocalDateTime.now(),
    val mood: MoodType = MoodType.NEUTRAL,
    val emoji: String = "😐",
    val notes: String = "",
    val tags: List<String> = emptyList()
)

enum class MoodType(val emoji: String, val value: Int) {
    VERY_HAPPY("😄", 5),
    HAPPY("😊", 4),
    NEUTRAL("😐", 3),
    SAD("😢", 2),
    VERY_SAD("😭", 1),
    ANGRY("😠", 0)
}
