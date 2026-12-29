package com.ghogha.app.notifications

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import com.ghogha.app.data.PersonalReminder
import com.ghogha.app.data.PrayerSettings
import com.ghogha.app.data.PrayerTimesCalculator
import java.util.Calendar

object PrayerScheduler {

    fun scheduleAll(context: Context, settings: PrayerSettings) {
        val times = PrayerTimesCalculator.calculate(settings.city)
        scheduleSinglePrayer(context, 8101, "اذان صبح", settings.city.titleFa, times.fajr, settings.notifyFajr)
        scheduleSinglePrayer(context, 8102, "اذان ظهر", settings.city.titleFa, times.dhuhr, settings.notifyDhuhr)
        scheduleSinglePrayer(context, 8103, "اذان مغرب", settings.city.titleFa, times.maghrib, settings.notifyMaghrib)
    }

    private fun scheduleSinglePrayer(context: Context, reqCode: Int, prayerName: String, cityName: String, hm: Pair<Int, Int>, enabled: Boolean) {
        val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, PrayerAlarmReceiver::class.java).apply {
            putExtra("prayer_name", prayerName)
            putExtra("city_name", cityName)
        }
        val pi = PendingIntent.getBroadcast(context, reqCode, intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        if (!enabled) { am.cancel(pi); return }
        val cal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hm.first); set(Calendar.MINUTE, hm.second); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
            if (timeInMillis <= System.currentTimeMillis()) add(Calendar.DAY_OF_YEAR, 1)
        }
        try { am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, cal.timeInMillis, pi) } catch (_: SecurityException) {}
    }

    fun schedulePersonalReminder(context: Context, reminder: PersonalReminder) {
        val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, TaskReminderReceiver::class.java).apply {
            putExtra("reminder_id", reminder.id)
            putExtra("reminder_title", reminder.title)
        }
        val pi = PendingIntent.getBroadcast(context, 7000 + reminder.id, intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        if (reminder.done) { am.cancel(pi); return }
        val cal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, reminder.hour); set(Calendar.MINUTE, reminder.minute); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
            if (timeInMillis <= System.currentTimeMillis()) add(Calendar.DAY_OF_YEAR, 1)
        }
        try { am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, cal.timeInMillis, pi) } catch (_: SecurityException) {}
    }

    fun cancelPersonalReminder(context: Context, reminderId: Int) {
        val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val pi = PendingIntent.getBroadcast(context, 7000 + reminderId, Intent(context, TaskReminderReceiver::class.java), PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        am.cancel(pi)
    }
}
