package com.example.habittracker1.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.derivedStateOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.res.painterResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.habittracker1.R
import com.example.habittracker1.data.Habit
import com.example.habittracker1.data.MoodEntry
import com.example.habittracker1.data.MoodType
import com.example.habittracker1.data.HydrationEntry
import com.example.habittracker1.ui.theme.*
import com.example.habittracker1.viewmodel.HabitViewModel
import com.example.habittracker1.viewmodel.MoodViewModel
import com.example.habittracker1.viewmodel.HydrationViewModel
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@Composable
fun HomeScreen(
    habitViewModel: HabitViewModel,
    moodViewModel: MoodViewModel,
    hydrationViewModel: HydrationViewModel
) {
    val habits by habitViewModel.habits.collectAsStateWithLifecycle()
    val moodEntries by moodViewModel.moodEntries.collectAsStateWithLifecycle()
    val hydrationEntries by hydrationViewModel.hydrationEntries.collectAsStateWithLifecycle()
    
    // Debug logging
    LaunchedEffect(habits, moodEntries, hydrationEntries) {
        println("DEBUG HomeScreen - Habits: ${habits.size}, Mood: ${moodEntries.size}, Hydration: ${hydrationEntries.size}")
    }

    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        // Dark Blue Header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                    .background(
                        brush = Brush.horizontalGradient(
                            colors = listOf(Color(0xFF1E293B), Color(0xFF0F172A))
                        )
                    )
                .padding(24.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(bottom = 8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .background(
                                    Color.White,
                                    shape = RoundedCornerShape(8.dp)
                                )
                                .padding(4.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.app_logo),
                                contentDescription = "App Logo",
                                modifier = Modifier.size(40.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = "Habitease",
                            style = MaterialTheme.typography.headlineLarge,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                    Text(
                        text = "Your wellness journey starts here",
                        style = MaterialTheme.typography.bodyLarge,
                        color = Color.White.copy(alpha = 0.9f)
                    )
                }
                
                // Refresh button
                IconButton(
                    onClick = {
                        // Force refresh all ViewModels
                        habitViewModel.loadHabits()
                        moodViewModel.loadMoodEntries()
                        hydrationViewModel.refreshHydrationEntries()
                    }
                ) {
                    Icon(
                        Icons.Default.Refresh,
                        contentDescription = "Refresh Data",
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }
        
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

        // Habit completion stats
        item {
            HabitStatsCard(habits = habits)
        }

        // Mood trend
        item {
            MoodTrendCard(moodEntries = moodEntries)
        }

        // Hydration progress
        item {
            HydrationProgressCard(
                hydrationEntries = hydrationEntries,
                hydrationViewModel = hydrationViewModel
            )
        }

        // Weekly summary
        item {
            WeeklySummaryCard(
                habits = habits,
                moodEntries = moodEntries,
                hydrationEntries = hydrationEntries
            )
        }
        
        }
    }
}

@Composable
fun HabitStatsCard(habits: List<Habit>) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
        colors = CardDefaults.cardColors(
            containerColor = VibrantTeal.copy(alpha = 0.1f)
        )
    ) {
        Column(
            modifier = Modifier.padding(20.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Default.CheckCircle,
                    contentDescription = null,
                    tint = VibrantTeal,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Habit Statistics",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = VibrantTeal
                )
            }
            Spacer(modifier = Modifier.height(20.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                StatItem(
                    label = "Total Habits",
                    value = habits.size.toString(),
                    color = VibrantTeal
                )
                StatItem(
                    label = "Active Streaks",
                    value = habits.count { it.streak > 0 }.toString(),
                    color = VibrantOrange
                )
                StatItem(
                    label = "Best Streak",
                    value = habits.maxOfOrNull { it.bestStreak }?.toString() ?: "0",
                    color = VibrantTeal
                )
            }
        }
    }
}

@Composable
fun MoodTrendCard(moodEntries: List<MoodEntry>) {
    val recentEntries = moodEntries.takeLast(7)
    val averageMood = if (recentEntries.isNotEmpty()) {
        recentEntries.map { it.mood.value }.average()
    } else 0.0

    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
        colors = CardDefaults.cardColors(
            containerColor = VibrantPink.copy(alpha = 0.1f)
        )
    ) {
        Column(
            modifier = Modifier.padding(20.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "😊",
                    fontSize = 24.sp
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Mood Trend",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = VibrantPink
                )
            }
            Spacer(modifier = Modifier.height(20.dp))
            
            if (recentEntries.isEmpty()) {
                Text(
                    text = "No mood entries yet",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                Text(
                    text = "Average mood (last 7 days): ${String.format("%.1f", averageMood)}/5",
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Bold,
                    color = VibrantPink
                )
                Spacer(modifier = Modifier.height(16.dp))
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    recentEntries.takeLast(7).forEach { entry ->
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(
                                        when (entry.mood) {
                                            MoodType.VERY_HAPPY -> VibrantYellow.copy(alpha = 0.2f)
                                            MoodType.HAPPY -> VibrantGreen.copy(alpha = 0.2f)
                                            MoodType.NEUTRAL -> NeutralColor.copy(alpha = 0.2f)
                                            MoodType.SAD -> VibrantOrange.copy(alpha = 0.2f)
                                            MoodType.VERY_SAD -> VibrantRed.copy(alpha = 0.2f)
                                            MoodType.ANGRY -> VibrantRed.copy(alpha = 0.2f)
                                        }
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = entry.emoji,
                                    style = MaterialTheme.typography.titleMedium
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = entry.date.format(DateTimeFormatter.ofPattern("MM/dd")),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun HydrationProgressCard(
    hydrationEntries: List<HydrationEntry>,
    hydrationViewModel: HydrationViewModel
) {
    var showDeleteDialog by remember { mutableStateOf(false) }
    val today = LocalDate.now()
    
    // Debug: Log all hydration entries
    LaunchedEffect(hydrationEntries) {
        println("DEBUG: All hydration entries: ${hydrationEntries.size} entries")
        hydrationEntries.forEach { entry ->
            println("DEBUG: Entry - Date: ${entry.date}, Amount: ${entry.amount}ml, Type: ${entry.type}")
        }
    }
    
    // Calculate values directly from hydration entries for better reactivity
    val todayTotal = hydrationEntries.filter { it.date == today }.sumOf { it.amount }
    val goal = hydrationViewModel.hydrationGoal.value?.dailyGoal ?: 2000
    val progress = if (goal > 0) {
        (todayTotal.toFloat() / goal.toFloat()).coerceAtMost(1f)
    } else {
        0f
    }
    
    // Debug logging
    LaunchedEffect(todayTotal, goal, progress) {
        println("DEBUG: Progress calculation - Total: $todayTotal, Goal: $goal, Progress: $progress")
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
        colors = CardDefaults.cardColors(
            containerColor = VibrantTeal.copy(alpha = 0.1f)
        )
    ) {
        Column(
            modifier = Modifier.padding(20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "💧",
                        fontSize = 24.sp
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Hydration Progress",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = VibrantTeal
                    )
                }
                
                // Action buttons
                Row {
                    // Refresh button
                    IconButton(
                        onClick = { hydrationViewModel.refreshHydrationEntries() },
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            Icons.Default.Refresh,
                            contentDescription = "Refresh hydration data",
                            tint = VibrantBlue,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    
                    Spacer(modifier = Modifier.width(8.dp))
                    
                    // Delete button
                    IconButton(
                        onClick = { showDeleteDialog = true },
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            Icons.Default.Delete,
                            contentDescription = "Delete all hydration entries",
                            tint = VibrantRed,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(20.dp))
            
            Text(
                text = "Today: $todayTotal ml / $goal ml",
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Bold,
                color = VibrantTeal
            )
            Spacer(modifier = Modifier.height(12.dp))
            
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp)),
                color = VibrantTeal,
                trackColor = VibrantTeal.copy(alpha = 0.3f)
            )
            Spacer(modifier = Modifier.height(8.dp))
            
            Text(
                text = "${(progress * 100).toInt()}% of daily goal",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
    
    // Delete confirmation dialog
    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { 
                Text(
                    "Delete All Hydration Entries",
                    color = VibrantRed
                ) 
            },
            text = { 
                Text("Are you sure you want to delete all hydration entries? This action cannot be undone.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        hydrationViewModel.deleteAllHydrationEntries()
                        showDeleteDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = VibrantRed
                    )
                ) {
                    Text("Delete All", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showDeleteDialog = false },
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = VibrantBlue
                    )
                ) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
fun WeeklySummaryCard(
    habits: List<Habit>,
    moodEntries: List<MoodEntry>,
    hydrationEntries: List<HydrationEntry>
) {
    val today = LocalDate.now()
    val weekStart = today.minusDays(6)
    
    val weeklyHabitCompletions = habits.size * 7 // Assuming daily habits
    val weeklyMoodEntries = moodEntries.count { it.date.isAfter(weekStart.minusDays(1)) }
    val weeklyHydrationTotal = hydrationEntries
        .filter { it.date.isAfter(weekStart.minusDays(1)) }
        .sumOf { it.amount }

    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
        colors = CardDefaults.cardColors(
            containerColor = VibrantTeal.copy(alpha = 0.1f)
        ),
        shape = RoundedCornerShape(20.dp)
    ) {
        Column(
            modifier = Modifier.padding(24.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(bottom = 20.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(VibrantTeal.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "📊",
                        fontSize = 20.sp
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = "Weekly Summary",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = VibrantTeal
                )
            }
            
            // Enhanced stats layout with better spacing
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                EnhancedStatItem(
                    label = "Mood Entries",
                    value = weeklyMoodEntries.toString(),
                    color = VibrantTeal,
                    icon = "😊"
                )
                EnhancedStatItem(
                    label = "Hydration",
                    value = "${weeklyHydrationTotal}ml",
                    color = VibrantTeal,
                    icon = "💧"
                )
                EnhancedStatItem(
                    label = "Active Habits",
                    value = habits.count { it.isActive }.toString(),
                    color = VibrantTeal,
                    icon = "✅"
                )
            }
        }
    }
}

@Composable
fun EnhancedStatItem(
    label: String,
    value: String,
    color: Color,
    icon: String
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.width(80.dp)
    ) {
        Box(
            modifier = Modifier
                .size(60.dp)
                .clip(CircleShape)
                .background(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            color.copy(alpha = 0.3f),
                            color.copy(alpha = 0.1f)
                        )
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = icon,
                    fontSize = 16.sp
                )
                Text(
                    text = value,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = color,
                    fontSize = 12.sp,
                    maxLines = 1
                )
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontWeight = FontWeight.Medium,
            fontSize = 10.sp,
            maxLines = 2,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )
    }
}

@Composable
fun StatItem(
    label: String,
    value: String,
    color: Color = MaterialTheme.colorScheme.primary
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(color.copy(alpha = 0.2f)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = color
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontWeight = FontWeight.Medium
        )
    }
}
