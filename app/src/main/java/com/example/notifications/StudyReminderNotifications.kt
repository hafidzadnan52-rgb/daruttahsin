package com.example.notifications

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.model.StudyReminder
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId

object StudyReminderScheduler {
    const val CHANNEL_ID = "daruttahsin_study_reminders"

    fun ensureChannel(context: Context) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val channel = NotificationChannel(
            CHANNEL_ID,
            "Pengingat Mengaji",
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = "Pengingat harian untuk ziyadah, tilawah, dan murajaah di rumah"
        }
        manager.createNotificationChannel(channel)
    }

    fun hasNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun showNotification(context: Context, title: String, message: String, id: Int = 1001) {
        ensureChannel(context)
        if (!hasNotificationPermission(context)) return
        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message))
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()
        runCatching {
            NotificationManagerCompat.from(context).notify(id, notification)
        }
    }

    fun scheduleReminders(context: Context, reminders: List<StudyReminder>) {
        ensureChannel(context)
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        reminders.filter { it.enabled }.forEachIndexed { idx, r ->
            val parts = r.time.split(":")
            val hour = parts.getOrNull(0)?.toIntOrNull() ?: return@forEachIndexed
            val minute = parts.getOrNull(1)?.toIntOrNull() ?: return@forEachIndexed
            val nextTrigger = findNextTriggerMillis(hour, minute, r.daysOfWeekIso) ?: return@forEachIndexed
            val msg = r.msg.ifBlank {
                val typeLabels = r.types.joinToString(", ") {
                    when (it) {
                        "ziyadah" -> "Ziyadah"
                        "tilawah" -> "Tilawah"
                        "murajaah" -> "Murajaah"
                        else -> it
                    }
                }
                "Waktunya $typeLabels di rumah. Yuk mengaji!"
            }
            val intent = Intent(context, StudyReminderReceiver::class.java).apply {
                putExtra("title", "Pengingat Mengaji")
                putExtra("message", msg)
                putExtra("notif_id", 2000 + idx)
            }
            val pi = PendingIntent.getBroadcast(
                context,
                2000 + idx,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            runCatching {
                alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, nextTrigger, pi)
            }
        }
    }

    private fun findNextTriggerMillis(hour: Int, minute: Int, daysIso: List<Int>): Long? {
        if (daysIso.isEmpty()) return null
        val now = LocalDateTime.now()
        for (offset in 0L..7L) {
            val d: LocalDate = now.toLocalDate().plusDays(offset)
            if (d.dayOfWeek.value in daysIso) {
                val candidate = LocalDateTime.of(d, LocalTime.of(hour.coerceIn(0, 23), minute.coerceIn(0, 59)))
                if (candidate.isAfter(now)) {
                    return candidate.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
                }
            }
        }
        return null
    }
}

class StudyReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val title = intent.getStringExtra("title") ?: "Pengingat Mengaji"
        val message = intent.getStringExtra("message") ?: "Waktunya mengaji di rumah bersama ananda."
        val id = intent.getIntExtra("notif_id", 2001)
        StudyReminderScheduler.showNotification(context, title, message, id)
    }
}
