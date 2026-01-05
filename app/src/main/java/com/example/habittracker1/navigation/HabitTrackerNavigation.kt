package com.example.habittracker1.navigation

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.habittracker1.ui.screens.*
import com.example.habittracker1.ui.theme.*

@Composable
fun HabitTrackerNavigation() {
    val navController = rememberNavController()
    var isLoggedIn by remember { mutableStateOf(true) } // Skip login for now
    var currentAuthScreen by remember { mutableStateOf("login") } // "login", "signup", "forgot"
    
    // Create shared ViewModels that all screens can access
    val habitViewModel = androidx.lifecycle.viewmodel.compose.viewModel<com.example.habittracker1.viewmodel.HabitViewModel>()
    val moodViewModel = androidx.lifecycle.viewmodel.compose.viewModel<com.example.habittracker1.viewmodel.MoodViewModel>()
    val hydrationViewModel = androidx.lifecycle.viewmodel.compose.viewModel<com.example.habittracker1.viewmodel.HydrationViewModel>()
    
    val items = listOf(
        Screen.Home,
        Screen.Habits,
        Screen.Mood,
        Screen.Hydration,
        Screen.Settings
    )
    
    if (isLoggedIn) {
        androidx.compose.material3.Scaffold(
            bottomBar = {
                ModernNavigationBar(
                    items = items,
                    navController = navController
                )
            }
        ) { innerPadding ->
            NavHost(
                navController = navController,
                startDestination = Screen.Home.route,
                modifier = Modifier.padding(innerPadding)
            ) {
                composable(Screen.Home.route) {
                    HomeScreen(
                        habitViewModel = habitViewModel,
                        moodViewModel = moodViewModel,
                        hydrationViewModel = hydrationViewModel
                    )
                }
                composable(Screen.Habits.route) {
                    HabitsScreen(habitViewModel = habitViewModel)
                }
                composable(Screen.Mood.route) {
                    MoodScreen(moodViewModel = moodViewModel)
                }
                composable(Screen.Hydration.route) {
                    HydrationScreen(viewModel = hydrationViewModel)
                }
                composable(Screen.Settings.route) {
                    SettingsScreen(
                        habitViewModel = habitViewModel,
                        moodViewModel = moodViewModel,
                        hydrationViewModel = hydrationViewModel
                    )
                }
            }
        }
    } else {
        when (currentAuthScreen) {
            "login" -> {
                LoginScreen(
                    onLoginSuccess = {
                        isLoggedIn = true
                    },
                    onSignUpClick = {
                        currentAuthScreen = "signup"
                    },
                    onForgotPasswordClick = {
                        currentAuthScreen = "forgot"
                    }
                )
            }
            "signup" -> {
                SignUpScreen(
                    onSignUpSuccess = {
                        isLoggedIn = true
                    },
                    onBackClick = {
                        currentAuthScreen = "login"
                    }
                )
            }
            "forgot" -> {
                ForgotPasswordScreen(
                    onBackClick = {
                        currentAuthScreen = "login"
                    },
                    onResetClick = { email ->
                        // Handle password reset
                        currentAuthScreen = "login"
                    }
                )
            }
        }
    }
}

sealed class Screen(val route: String, val title: String, val icon: ImageVector, val selectedIcon: ImageVector) {
    object Home : Screen("home", "Home", Icons.Default.Home, Icons.Default.Home)
    object Habits : Screen("habits", "Habits", Icons.Default.CheckCircle, Icons.Default.CheckCircle)
    object Mood : Screen("mood", "Mood", Icons.Default.Face, Icons.Default.Face)
    object Hydration : Screen("hydration", "Hydration", Icons.Default.Favorite, Icons.Default.Favorite)
    object Settings : Screen("settings", "Settings", Icons.Default.Settings, Icons.Default.Settings)
}

@Composable
fun ModernNavigationBar(
    items: List<Screen>,
    navController: androidx.navigation.NavController
) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        shape = RoundedCornerShape(24.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            items.forEach { screen ->
                val isSelected = currentDestination?.hierarchy?.any { it.route == screen.route } == true
                
                ModernNavigationItem(
                    screen = screen,
                    isSelected = isSelected,
                    onClick = {
                        navController.navigate(screen.route) {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )
            }
        }
    }
}

@Composable
fun ModernNavigationItem(
    screen: Screen,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    
    val backgroundColor = if (isSelected) {
        VibrantTeal.copy(alpha = 0.15f)
    } else {
        Color.Transparent
    }
    
    val iconColor = if (isSelected) {
        VibrantTeal
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }
    
    val textColor = if (isSelected) {
        VibrantTeal
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }
    
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .background(backgroundColor)
            .padding(horizontal = 12.dp, vertical = 8.dp)
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Icon with background circle when selected
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(
                        if (isSelected) VibrantTeal.copy(alpha = 0.2f) else Color.Transparent
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = screen.icon,
                    contentDescription = screen.title,
                    tint = iconColor,
                    modifier = Modifier.size(20.dp)
                )
            }
            
            Spacer(modifier = Modifier.height(2.dp))
            
            // Label
            Text(
                text = screen.title,
                color = textColor,
                fontSize = if (isSelected) 11.sp else 10.sp,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
            )
        }
    }
}
