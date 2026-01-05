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

class MoodViewModel(application: Application) : AndroidViewModel(application) {
    private val preferencesManager = PreferencesManager(application)
    
    private val _moodEntries = MutableStateFlow<List<MoodEntry>>(emptyList())
    val moodEntries: StateFlow<List<MoodEntry>> = _moodEntries.asStateFlow()
    
    init {
        loadMoodEntries()
    }
    
    fun loadMoodEntries() {
        _moodEntries.value = preferencesManager.getMoodEntries()
    }
    
    fun addMoodEntry(moodEntry: MoodEntry) {
        viewModelScope.launch {
            val currentEntries = _moodEntries.value?.toMutableList() ?: mutableListOf()
            val newEntry = moodEntry.copy(id = preferencesManager.generateId())
            currentEntries.add(newEntry)
            _moodEntries.value = currentEntries
            preferencesManager.saveMoodEntries(currentEntries)
        }
    }
    
    fun updateMoodEntry(moodEntry: MoodEntry) {
        viewModelScope.launch {
            val currentEntries = _moodEntries.value?.toMutableList() ?: mutableListOf()
            val index = currentEntries.indexOfFirst { it.id == moodEntry.id }
            if (index != -1) {
                currentEntries[index] = moodEntry
                _moodEntries.value = currentEntries
                preferencesManager.saveMoodEntries(currentEntries)
            }
        }
    }
    
    fun deleteMoodEntry(entryId: String) {
        viewModelScope.launch {
            val currentEntries = _moodEntries.value?.toMutableList() ?: mutableListOf()
            currentEntries.removeAll { it.id == entryId }
            _moodEntries.value = currentEntries
            preferencesManager.saveMoodEntries(currentEntries)
        }
    }
    
    fun getMoodEntriesForDate(date: LocalDate): List<MoodEntry> {
        return _moodEntries.value?.filter { it.date == date } ?: emptyList()
    }
    
    fun getAverageMoodForDate(date: LocalDate): Float {
        val entries = getMoodEntriesForDate(date)
        return if (entries.isNotEmpty()) {
            entries.map { it.mood.value }.average().toFloat()
        } else {
            0f
        }
    }
    
    fun getMoodHistory(days: Int = 7): List<Pair<LocalDate, Float>> {
        val today = LocalDate.now()
        return (0 until days).map { i ->
            val date = today.minusDays(i.toLong())
            val avgMood = getAverageMoodForDate(date)
            Pair(date, avgMood)
        }.reversed()
    }
    
    fun clearAllMoodEntries() {
        viewModelScope.launch {
            _moodEntries.value = emptyList()
            preferencesManager.saveMoodEntries(emptyList())
        }
    }
}
