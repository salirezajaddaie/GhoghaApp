package com.ghogha.app.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.ghogha.app.data.StorageManager

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            val state = StorageManager(context).loadState()
            NotificationHelper.scheduleReminders(context, state.notificationPrefs)
        }
    }
}
