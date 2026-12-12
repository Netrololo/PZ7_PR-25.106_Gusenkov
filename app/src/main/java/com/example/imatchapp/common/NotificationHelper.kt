package com.example.imatchapp.common

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import java.text.SimpleDateFormat
import java.util.Locale

/**
 * Краткое описание: Утилита и приемник для планирования локальных уведомлений за 1 час до начала игры.
 * Дата создания: 12-12-2026
 * Автор создания: Гусенков
 */
object NotificationHelper {
    private const val CHANNEL_ID = "game_reminders_channel"

    fun scheduleGameReminder(context: Context, gameTitle: String, dateStr: String, timeStr: String) {
        createNotificationChannel(context)
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, GameReminderReceiver::class.java).apply {
            putExtra("game_title", gameTitle)
            putExtra("game_time", timeStr)
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            gameTitle.hashCode(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val triggerTime = try {
            val format = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault())
            val gameMillis = format.parse("$dateStr $timeStr")?.time ?: (System.currentTimeMillis() + 3605_000L)
            val oneHourBefore = gameMillis - 3600_000L
            if (oneHourBefore > System.currentTimeMillis()) oneHourBefore else System.currentTimeMillis() + 5000L
        } catch (e: Exception) {
            System.currentTimeMillis() + 5000L
        }

        try {
            alarmManager.set(AlarmManager.RTC_WAKEUP, triggerTime, pendingIntent)
            Log.i("NotificationHelper", "[NotificationHelper]: Уведомление — Запланировано для игры '$gameTitle'")
        } catch (e: Exception) {
            Log.e("NotificationHelper", "[NotificationHelper]: Ошибка планирования уведомления — ${e.message}", e)
        }
    }

    private fun createNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Напоминания об играх",
                NotificationManager.IMPORTANCE_HIGH
            )
            val manager = context.getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(channel)
        }
    }
}

class GameReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val title = intent.getStringExtra("game_title") ?: "Матч"
        val time = intent.getStringExtra("game_time") ?: ""
        Log.i("GameReminderReceiver", "[GameReminderReceiver]: Показ уведомления для игры '$title'")

        val notification = NotificationCompat.Builder(context, "game_reminders_channel")
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("Скоро начало игры!")
            .setContentText("До матча «$title» ($time) остался 1 час.")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .build()

        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.notify(title.hashCode(), notification)
    }
}
