package com.ghogha.app.alarm

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.content.ContextCompat

class AlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val serviceIntent = Intent(context, AlarmForegroundService::class.java).apply {
            action = AlarmForegroundService.ACTION_START
            putExtra("alarm_id", intent.getIntExtra("alarm_id", 100))
            putExtra("alarm_label", intent.getStringExtra("alarm_label") ?: "بیدارباش مطالعه")
            putExtra("ringtone_uri", intent.getStringExtra("ringtone_uri") ?: "")
        }
        ContextCompat.startForegroundService(context, serviceIntent)
    }
}
