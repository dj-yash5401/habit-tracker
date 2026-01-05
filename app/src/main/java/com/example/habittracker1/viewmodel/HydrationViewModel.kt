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

class HydrationViewModel(application: Application) : AndroidViewModel(application) {
    private val preferencesManager = PreferencesManager(application)
    
    private val _hydrationEntries = MutableStateFlow<List<HydrationEntry>>(emptyList())
    val hydrationEntries: StateFlow<List<HydrationEntry>> = _hydrationEntries.asStateFlow()
    
    private val _hydrationGoal = MutableStateFlow<HydrationGoal>(HydrationGoal())
    val hydrationGoal: StateFlow<HydrationGoal> = _hydrationGoal.asStateFlow()
    
    init {
        loadHydrationEntries()
        loadHydrationGoal()
    }
    
    private fun loadHydrationEntries() {
        _hydrationEntries.value = preferencesManager.getHydrationEntries()
    }
    
    private fun loadHydrationGoal() {
        _hydrationGoal.value = preferencesManager.getHydrationGoal()
    }
    
    fun addHydrationEntry(entry: HydrationEntry) {
        viewModelScope.launch {
            val currentEntries = _hydrationEntries.value?.toMutableList() ?: mutableListOf()
            val newEntry = entry.copy(id = preferencesManager.generateId())
            currentEntries.add(newEntry)
            _hydrationEntries.value = currentEntries
            preferencesManager.saveHydrationEntries(currentEntries)
            
            // Debug: Log the entry being added
            println("DEBUG: Added hydration entry: ${newEntry.amount}ml on ${newEntry.date}")
            println("DEBUG: Total entries now: ${currentEntries.size}")
        }
    }
    
    fun updateHydrationGoal(goal: HydrationGoal) {
        viewModelScope.launch {
            _hydrationGoal.value = goal
            preferencesManager.saveHydrationGoal(goal)
        }
    }
    
    fun getTotalHydrationForDate(date: LocalDate): Int {
        val entries = _hydrationEntries.value?.filter { it.date == date } ?: emptyList()
        val total = entries.sumOf { it.amount }
        
        // Debug: Log the calculation
        println("DEBUG: Getting hydration for date: $date")
        println("DEBUG: Found ${entries.size} entries for this date")
        println("DEBUG: Total amount: ${total}ml")
        
        return total
    }
    
    fun getHydrationProgressForDate(date: LocalDate): Float {
        val total = getTotalHydrationForDate(date)
        val goal = _hydrationGoal.value?.dailyGoal ?: 2000
        return if (goal > 0) {
            (total.toFloat() / goal.toFloat()).coerceAtMost(1f)
        } else {
            0f
        }
    }
    
    fun getHydrationHistory(days: Int = 7): List<Pair<LocalDate, Int>> {
        val today = LocalDate.now()
        return (0 until days).map { i ->
            val date = today.minusDays(i.toLong())
            val total = getTotalHydrationForDate(date)
            Pair(date, total)
        }.reversed()
    }
    
    fun isGoalReachedForDate(date: LocalDate): Boolean {
        val total = getTotalHydrationForDate(date)
        val goal = _hydrationGoal.value?.dailyGoal ?: 2000
        return total >= goal
    }
    
    fun deleteHydrationEntry(entryId: String) {
        viewModelScope.launch {
            val currentEntries = _hydrationEntries.value?.toMutableList() ?: mutableListOf()
            currentEntries.removeAll { it.id == entryId }
            _hydrationEntries.value = currentEntries
            preferencesManager.saveHydrationEntries(currentEntries)
        }
    }
    
    fun deleteAllHydrationEntries() {
        viewModelScope.launch {
            _hydrationEntries.value = emptyList()
            preferencesManager.saveHydrationEntries(emptyList())
        }
    }
    
    fun clearAllHydrationData() {
        viewModelScope.launch {
            _hydrationEntries.value = emptyList()
            _hydrationGoal.value = HydrationGoal()
            preferencesManager.saveHydrationEntries(emptyList())
            preferencesManager.saveHydrationGoal(HydrationGoal())
        }
    }
    
    fun refreshHydrationEntries() {
        viewModelScope.launch {
            loadHydrationEntries()
            println("DEBUG: Refreshed hydration entries: ${_hydrationEntries.value?.size ?: 0} entries")
        }
    }
}
