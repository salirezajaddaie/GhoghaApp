package com.ghogha.app.alarm

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.ghogha.app.R

class AlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val alarmId = intent.getIntExtra("alarm_id", 100)
        val label = intent.getStringExtra("alarm_label") ?: "بیدارباش مطالعه"
        val ringtoneUri = intent.getStringExtra("ringtone_uri") ?: ""

        val activityIntent = Intent(context, AlarmRingingActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                Intent.FLAG_ACTIVITY_CLEAR_TOP or
                Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra("alarm_id", alarmId)
            putExtra("alarm_label", label)
            putExtra("ringtone_uri", ringtoneUri)
        }

        // Show full-screen intent notification for Android 10+ reliability
        val channelId = "ghogha_alarm_channel"
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val ch = NotificationChannel(
                channelId,
                "آلارم بیدارباش غوغا",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "آلارم هوشمند با چت ۴ پیامی"
                setSound(null, null) // Sound is played directly by AlarmRingingActivity
            }
            nm.createNotificationChannel(ch)
        }

        val fullScreenPi = PendingIntent.getActivity(
            context,
            alarmId,
            activityIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notif = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle("⏰ $label")
            .setContentText("برای خاموش کردن آلارم باید ۴ پیام با فرمانده چت کنی!")
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setFullScreenIntent(fullScreenPi, true)
            .setAutoCancel(true)
            .build()

        nm.notify(9000 + alarmId, notif)

        try {
            context.startActivity(activityIntent)
        } catch (_: Exception) {
        }
    }
}
