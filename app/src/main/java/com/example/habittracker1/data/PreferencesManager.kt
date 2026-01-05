package com.example.habittracker1.data

import android.content.Context
import android.content.SharedPreferences
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.util.UUID

class PreferencesManager(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("habit_tracker_prefs", Context.MODE_PRIVATE)
    private val gson = Gson()

    // Habit Management
    fun saveHabits(habits: List<Habit>) {
        val json = gson.toJson(habits)
        prefs.edit().putString("habits", json).apply()
    }

    fun getHabits(): List<Habit> {
        val json = prefs.getString("habits", null)
        return if (json != null) {
            val type = object : TypeToken<List<Habit>>() {}.type
            gson.fromJson(json, type) ?: emptyList()
        } else {
            emptyList()
        }
    }

    fun saveHabitCompletions(completions: List<HabitCompletion>) {
        val json = gson.toJson(completions)
        prefs.edit().putString("habit_completions", json).apply()
    }

    fun getHabitCompletions(): List<HabitCompletion> {
        val json = prefs.getString("habit_completions", null)
        return if (json != null) {
            val type = object : TypeToken<List<HabitCompletion>>() {}.type
            gson.fromJson(json, type) ?: emptyList()
        } else {
            emptyList()
        }
    }

    // Mood Management
    fun saveMoodEntries(entries: List<MoodEntry>) {
        val json = gson.toJson(entries)
        prefs.edit().putString("mood_entries", json).apply()
    }

    fun getMoodEntries(): List<MoodEntry> {
        val json = prefs.getString("mood_entries", null)
        return if (json != null) {
            val type = object : TypeToken<List<MoodEntry>>() {}.type
            gson.fromJson(json, type) ?: emptyList()
        } else {
            emptyList()
        }
    }

    // Hydration Management
    fun saveHydrationEntries(entries: List<HydrationEntry>) {
        val json = gson.toJson(entries)
        prefs.edit().putString("hydration_entries", json).apply()
    }

    fun getHydrationEntries(): List<HydrationEntry> {
        val json = prefs.getString("hydration_entries", null)
        return if (json != null) {
            val type = object : TypeToken<List<HydrationEntry>>() {}.type
            gson.fromJson(json, type) ?: emptyList()
        } else {
            emptyList()
        }
    }

    fun saveHydrationGoal(goal: HydrationGoal) {
        val json = gson.toJson(goal)
        prefs.edit().putString("hydration_goal", json).apply()
    }

    fun getHydrationGoal(): HydrationGoal {
        val json = prefs.getString("hydration_goal", null)
        return if (json != null) {
            gson.fromJson(json, HydrationGoal::class.java) ?: HydrationGoal()
        } else {
            HydrationGoal()
        }
    }

    // Settings
    fun saveNotificationEnabled(enabled: Boolean) {
        prefs.edit().putBoolean("notifications_enabled", enabled).apply()
    }

    fun isNotificationEnabled(): Boolean {
        return prefs.getBoolean("notifications_enabled", true)
    }

    fun saveTheme(theme: String) {
        prefs.edit().putString("theme", theme).apply()
    }

    fun getTheme(): String {
        return prefs.getString("theme", "system") ?: "system"
    }

    // Helper methods
    fun generateId(): String {
        return UUID.randomUUID().toString()
    }

    fun clearAllData() {
        prefs.edit().clear().apply()
    }
}
