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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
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
import com.example.habittracker1.data.HydrationEntry
import com.example.habittracker1.data.HydrationType
import com.example.habittracker1.ui.theme.*
import com.example.habittracker1.viewmodel.HydrationViewModel
import java.time.LocalDate

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HydrationScreen(
    viewModel: HydrationViewModel
) {
    val hydrationEntries by viewModel.hydrationEntries.collectAsStateWithLifecycle()
    val hydrationGoal by viewModel.hydrationGoal.collectAsStateWithLifecycle()
    var showAddDialog by remember { mutableStateOf(false) }
    var showGoalDialog by remember { mutableStateOf(false) }

    // Calculate progress reactively based on current state
    val todayTotal = remember(hydrationEntries) {
        hydrationEntries.filter { it.date == LocalDate.now() }.sumOf { it.amount }
    }
    val goal = hydrationGoal?.dailyGoal ?: 2000
    val progress = remember(todayTotal, goal) {
        if (goal > 0) {
            (todayTotal.toFloat() / goal.toFloat()).coerceAtMost(1f)
        } else {
            0f
        }
    }

    Box(
        modifier = Modifier.fillMaxSize()
    ) {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            // Colorful Header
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
                            text = "Hydration Tracker",
                            style = MaterialTheme.typography.headlineLarge,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                    Text(
                        text = "Stay hydrated, stay healthy",
                        style = MaterialTheme.typography.bodyLarge,
                        color = Color.White.copy(alpha = 0.9f)
                    )
                }
            }
            
            // Scrollable Content
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Progress card
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = VibrantBlue.copy(alpha = 0.1f)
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
                                        text = "Today's Progress",
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = VibrantBlue
                                    )
                                }
                                IconButton(onClick = { showGoalDialog = true }) {
                                    Icon(
                                        Icons.Default.Settings, 
                                        contentDescription = "Settings",
                                        tint = VibrantBlue
                                    )
                                }
                            }
                            
                            Spacer(modifier = Modifier.height(16.dp))
                            
                            Text(
                                text = "$todayTotal ml / $goal ml",
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Bold,
                                color = VibrantBlue
                            )
                            
                            Spacer(modifier = Modifier.height(12.dp))
                            
                            LinearProgressIndicator(
                                progress = { progress },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                                    .clip(RoundedCornerShape(4.dp)),
                                color = VibrantBlue,
                                trackColor = VibrantBlue.copy(alpha = 0.3f)
                            )
                            
                            Spacer(modifier = Modifier.height(8.dp))
                            
                            Text(
                                text = "${(progress * 100).toInt()}% of daily goal",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                // Quick add buttons
                item {
                    Column {
                        Text(
                            text = "Quick Add",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(bottom = 8.dp),
                            color = VibrantBlue
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf(250, 500, 750, 1000).forEach { amount ->
                                Button(
                                    onClick = {
                                        val entry = HydrationEntry(
                                            amount = amount,
                                            type = HydrationType.WATER
                                        )
                                        viewModel.addHydrationEntry(entry)
                                    },
                                    modifier = Modifier.weight(1f),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = VibrantBlue.copy(alpha = 0.2f),
                                        contentColor = VibrantBlue
                                    ),
                                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp)
                                ) {
                                    Text(
                                        "${amount}ml",
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }

                // Today's entries
                item {
                    Column {
                        Text(
                            text = "Today's Entries",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )

                        val todayEntries = remember(hydrationEntries) {
                            hydrationEntries.filter { it.date == LocalDate.now() }
                        }

                        if (todayEntries.isEmpty()) {
                            Box(
                                modifier = Modifier.fillMaxWidth(),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "No entries today",
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        } else {
                            Column(
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                todayEntries.reversed().forEach { entry ->
                                    HydrationEntryCard(entry = entry)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Floating Action Button
        FloatingActionButton(
            onClick = { showAddDialog = true },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp),
            containerColor = VibrantBlue,
            contentColor = Color.White
        ) {
            Icon(Icons.Default.Add, contentDescription = "Add Entry")
        }

        if (showAddDialog) {
            AddHydrationDialog(
                onDismiss = { showAddDialog = false },
                onSave = { entry: HydrationEntry ->
                    viewModel.addHydrationEntry(entry)
                    showAddDialog = false
                }
            )
        }

        if (showGoalDialog) {
            HydrationGoalDialog(
                currentGoal = hydrationGoal ?: com.example.habittracker1.data.HydrationGoal(),
                onDismiss = { showGoalDialog = false },
                onSave = { goal: com.example.habittracker1.data.HydrationGoal ->
                    viewModel.updateHydrationGoal(goal)
                    showGoalDialog = false
                }
            )
        }
    }
}

@Composable
fun HydrationEntryCard(
    entry: HydrationEntry
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        colors = CardDefaults.cardColors(
            containerColor = VibrantBlue.copy(alpha = 0.1f)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Water drop icon
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(VibrantBlue.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "💧",
                    fontSize = 20.sp
                )
            }
            
            Spacer(modifier = Modifier.width(16.dp))
            
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${entry.amount} ml",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = VibrantBlue
                )
                Text(
                    text = entry.type.displayName,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            
            // Time badge
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(VibrantBlue.copy(alpha = 0.2f))
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Text(
                    text = entry.time.format(java.time.format.DateTimeFormatter.ofPattern("HH:mm")),
                    style = MaterialTheme.typography.bodySmall,
                    color = VibrantBlue,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun AddHydrationDialog(
    onDismiss: () -> Unit,
    onSave: (HydrationEntry) -> Unit
) {
    var amount by remember { mutableStateOf("") }
    var selectedType by remember { mutableStateOf(HydrationType.WATER) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Hydration Entry") },
        text = {
            Column {
                OutlinedTextField(
                    value = amount,
                    onValueChange = { amount = it },
                    label = { Text("Amount (ml)") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Type: ${selectedType.displayName}",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val amountInt = amount.toIntOrNull() ?: 0
                    if (amountInt > 0) {
                        val entry = HydrationEntry(
                            amount = amountInt,
                            type = selectedType
                        )
                        onSave(entry)
                    }
                },
                enabled = amount.isNotEmpty() && amount.toIntOrNull() != null
            ) {
                Text("Add")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
fun HydrationGoalDialog(
    currentGoal: com.example.habittracker1.data.HydrationGoal,
    onDismiss: () -> Unit,
    onSave: (com.example.habittracker1.data.HydrationGoal) -> Unit
) {
    var dailyGoal by remember { mutableStateOf(currentGoal.dailyGoal.toString()) }
    var reminderInterval by remember { mutableStateOf(currentGoal.reminderInterval.toString()) }
    var isEnabled by remember { mutableStateOf(currentGoal.isEnabled) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Hydration Settings") },
        text = {
            Column {
                OutlinedTextField(
                    value = dailyGoal,
                    onValueChange = { dailyGoal = it },
                    label = { Text("Daily Goal (ml)") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = reminderInterval,
                    onValueChange = { reminderInterval = it },
                    label = { Text("Reminder Interval (minutes)") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = isEnabled,
                        onCheckedChange = { isEnabled = it }
                    )
                    Text("Enable reminders")
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val goal = currentGoal.copy(
                        dailyGoal = dailyGoal.toIntOrNull() ?: 2000,
                        reminderInterval = reminderInterval.toIntOrNull() ?: 60,
                        isEnabled = isEnabled
                    )
                    onSave(goal)
                }
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
