package com.example.habittracker1.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = DarkBlue80,
    secondary = DarkBlueGrey80,
    tertiary = DarkBlueAccent80,
    background = Color(0xFF0F172A),  // Very dark blue background
    surface = Color(0xFF1E293B),    // Dark blue surface
    onBackground = Color(0xFFF1F5F9),  // Light text on dark background
    onSurface = Color(0xFFF1F5F9),     // Light text on dark surface
    onPrimary = Color(0xFF0F172A),     // Dark text on light primary
    onSecondary = Color(0xFFF1F5F9),   // Light text on secondary
    onTertiary = Color(0xFF0F172A)     // Dark text on light tertiary
)

private val LightColorScheme = lightColorScheme(
    primary = DarkBlue40,
    secondary = DarkBlueGrey40,
    tertiary = DarkBlueAccent40,
    background = Color(0xFFF8FAFC),  // Very light background
    surface = Color(0xFFFFFFFF),     // White surface
    onBackground = Color(0xFF0F172A), // Dark text on light background
    onSurface = Color(0xFF0F172A),    // Dark text on light surface
    onPrimary = Color(0xFFFFFFFF),    // White text on dark primary
    onSecondary = Color(0xFFFFFFFF), // White text on dark secondary
    onTertiary = Color(0xFFFFFFFF)   // White text on dark tertiary
)

@Composable
fun HabitTracker1Theme(
    darkTheme: Boolean = true,  // Force dark theme by default
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}