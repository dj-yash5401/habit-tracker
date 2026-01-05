package com.example.habittracker1.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import com.example.habittracker1.data.*
import kotlinx.coroutines.launch
import java.time.LocalDate

class HabitViewModel(application: Application) : AndroidViewModel(application) {
    private val preferencesManager = PreferencesManager(application)
    
    private val _habits = MutableStateFlow<List<Habit>>(emptyList())
    val habits: StateFlow<List<Habit>> = _habits.asStateFlow()
    
    private val _completions = MutableStateFlow<List<HabitCompletion>>(emptyList())
    val completions: StateFlow<List<HabitCompletion>> = _completions.asStateFlow()
    
    init {
        loadHabits()
        loadCompletions()
    }
    
    fun loadHabits() {
        _habits.value = preferencesManager.getHabits()
    }
    
    private fun loadCompletions() {
        _completions.value = preferencesManager.getHabitCompletions()
    }
    
    fun addHabit(habit: Habit) {
        viewModelScope.launch {
            val currentHabits = _habits.value?.toMutableList() ?: mutableListOf()
            val newHabit = habit.copy(id = preferencesManager.generateId())
            currentHabits.add(newHabit)
            _habits.value = currentHabits
            preferencesManager.saveHabits(currentHabits)
        }
    }
    
    fun updateHabit(habit: Habit) {
        viewModelScope.launch {
            val currentHabits = _habits.value?.toMutableList() ?: mutableListOf()
            val index = currentHabits.indexOfFirst { it.id == habit.id }
            if (index != -1) {
                currentHabits[index] = habit
                _habits.value = currentHabits
                preferencesManager.saveHabits(currentHabits)
            }
        }
    }
    
    fun deleteHabit(habitId: String) {
        viewModelScope.launch {
            val currentHabits = _habits.value?.toMutableList() ?: mutableListOf()
            currentHabits.removeAll { it.id == habitId }
            _habits.value = currentHabits
            preferencesManager.saveHabits(currentHabits)
            
            // Also remove related completions
            val currentCompletions = _completions.value?.toMutableList() ?: mutableListOf()
            currentCompletions.removeAll { it.habitId == habitId }
            _completions.value = currentCompletions
            preferencesManager.saveHabitCompletions(currentCompletions)
        }
    }
    
    fun toggleHabitCompletion(habitId: String, date: LocalDate = LocalDate.now()) {
        viewModelScope.launch {
            val currentCompletions = _completions.value?.toMutableList() ?: mutableListOf()
            val existingCompletion = currentCompletions.find { 
                it.habitId == habitId && it.date == date 
            }
            
            if (existingCompletion != null) {
                val updatedCompletion = existingCompletion.copy(completed = !existingCompletion.completed)
                val index = currentCompletions.indexOf(existingCompletion)
                currentCompletions[index] = updatedCompletion
            } else {
                val newCompletion = HabitCompletion(
                    habitId = habitId,
                    date = date,
                    completed = true
                )
                currentCompletions.add(newCompletion)
            }
            
            _completions.value = currentCompletions
            preferencesManager.saveHabitCompletions(currentCompletions)
            updateHabitStreak(habitId)
        }
    }
    
    private fun updateHabitStreak(habitId: String) {
        val habit = _habits.value?.find { it.id == habitId } ?: return
        val completions = _completions.value?.filter { it.habitId == habitId && it.completed } ?: emptyList()
        
        var currentStreak = 0
        var bestStreak = habit.bestStreak
        val today = LocalDate.now()
        
        // Calculate current streak
        for (i in 0..30) { // Check last 30 days
            val checkDate = today.minusDays(i.toLong())
            val hasCompletion = completions.any { it.date == checkDate }
            if (hasCompletion) {
                currentStreak++
            } else {
                break
            }
        }
        
        if (currentStreak > bestStreak) {
            bestStreak = currentStreak
        }
        
        val updatedHabit = habit.copy(streak = currentStreak, bestStreak = bestStreak)
        updateHabit(updatedHabit)
    }
    
    fun isHabitCompleted(habitId: String, date: LocalDate = LocalDate.now()): Boolean {
        return _completions.value?.any { 
            it.habitId == habitId && it.date == date && it.completed 
        } ?: false
    }
    
    fun clearAllHabits() {
        viewModelScope.launch {
            _habits.value = emptyList()
            _completions.value = emptyList()
            preferencesManager.saveHabits(emptyList())
            preferencesManager.saveHabitCompletions(emptyList())
        }
    }
}
