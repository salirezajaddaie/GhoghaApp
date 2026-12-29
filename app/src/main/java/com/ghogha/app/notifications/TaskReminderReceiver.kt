package com.ghogha.app.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class TaskReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val id = intent.getIntExtra("reminder_id", 7000)
        val title = intent.getStringExtra("reminder_title") ?: "یادآور کار شخصی"
        NotificationHelper.showNotification(
            context = context,
            title = "📌 یادآور کار: $title",
            body = "الان وقت انجام این کاره! انجامش بده و تیکش رو توی برنامه بزن.",
            id = 7000 + id
        )
    }
}
