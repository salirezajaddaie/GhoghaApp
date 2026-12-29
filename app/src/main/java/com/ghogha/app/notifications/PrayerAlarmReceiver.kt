package com.ghogha.app.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.ghogha.app.data.SpiritualRepository
import com.ghogha.app.data.StorageManager

class PrayerAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val prayerName = intent.getStringExtra("prayer_name") ?: "نماز"
        val cityName = intent.getStringExtra("city_name") ?: ""
        val dua = SpiritualRepository.quranicDuas.random()
        val state = StorageManager(context).loadState()

        NotificationHelper.showNotification(
            context = context,
            title = "🕌 وقت $prayerName به افق $cityName",
            body = "«${dua.arabic}» — ${dua.persian} (${dua.source})",
            id = 8000 + prayerName.hashCode()
        )
        if (state.prayerSettings.playAdhanAudio) {
            AdhanPlayer.play(context, state.prayerSettings.adhanUri)
        }
        PrayerScheduler.scheduleAll(context, state.prayerSettings)
    }
}
