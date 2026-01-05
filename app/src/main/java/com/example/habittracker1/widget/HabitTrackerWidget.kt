package com.example.habittracker1.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.example.habittracker1.MainActivity
import com.example.habittracker1.R
import com.example.habittracker1.data.PreferencesManager

class HabitTrackerWidget : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        for (appWidgetId in appWidgetIds) {
            updateAppWidget(context, appWidgetManager, appWidgetId)
        }
    }

    override fun onEnabled(context: Context) {
        // Enter relevant functionality for when the first widget is created
    }

    override fun onDisabled(context: Context) {
        // Enter relevant functionality for when the last widget is disabled
    }

    companion object {
        fun updateAppWidget(
            context: Context,
            appWidgetManager: AppWidgetManager,
            appWidgetId: Int
        ) {
            val preferencesManager = PreferencesManager(context)
            val habits = preferencesManager.getHabits()
            val completions = preferencesManager.getHabitCompletions()
            
            val today = java.time.LocalDate.now()
            val completedToday = habits.count { habit ->
                completions.any { completion ->
                    completion.habitId == habit.id && 
                    completion.date == today && 
                    completion.completed
                }
            }
            
            val views = RemoteViews(context.packageName, R.layout.widget_habit_tracker)
            views.setTextViewText(R.id.widget_title, "Habit Tracker")
            views.setTextViewText(
                R.id.widget_progress, 
                "$completedToday/${habits.size} habits completed today"
            )
            
            // Set up click intent to open the app
            val intent = Intent(context, MainActivity::class.java)
            val pendingIntent = PendingIntent.getActivity(
                context, 0, intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_container, pendingIntent)
            
            appWidgetManager.updateAppWidget(appWidgetId, views)
        }
    }
}
